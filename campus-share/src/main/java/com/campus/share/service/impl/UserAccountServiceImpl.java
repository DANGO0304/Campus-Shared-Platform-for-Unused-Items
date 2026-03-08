package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.TransactionStatus;
import com.campus.share.common.enums.TransactionType;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.common.util.TransactionNoGenerator;
import com.campus.share.dto.request.RechargeRequest;
import com.campus.share.dto.request.WithdrawRequest;
import com.campus.share.dto.response.AccountDetailResponse;
import com.campus.share.dto.response.TransactionResponse;
import com.campus.share.entity.AccountTransaction;
import com.campus.share.entity.User;
import com.campus.share.entity.UserAccount;
import com.campus.share.mapper.AccountTransactionMapper;
import com.campus.share.mapper.UserAccountMapper;
import com.campus.share.mapper.UserMapper;
import com.campus.share.service.UserAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserAccountServiceImpl implements UserAccountService {
    private final UserAccountMapper accountMapper;
    private final AccountTransactionMapper transactionMapper;
    private final UserMapper userMapper;
    private final TransactionNoGenerator transactionNoGenerator;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AccountDetailResponse getAccountDetail(Long userId) {
        try {
            log.info("获取账户详情，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            UserAccount account = getAccountByUserId(userId);
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            
            AccountDetailResponse response = AccountDetailResponse.builder()
                    .userId(userId)
                    .username(user.getUsername())
                    .hasPayPassword(account.getPayPassword()!=null)
                    .availableBalance(account.getAvailableBalance())
                    .frozenBalance(account.getFrozenBalance())
                    .totalRecharge(account.getTotalRecharge())
                    .totalWithdraw(account.getTotalWithdraw())
                    .build();
            log.info("获取账户详情成功，用户ID: {}", userId);
            return response;
        } catch (BusinessException e) {
            log.error("获取账户详情失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取账户详情时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("获取账户详情失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TransactionResponse recharge(Long userId, RechargeRequest request) {
        try {
            log.info("用户充值，用户ID: {}, 金额: {}", userId, request.getAmount());
            
            // 校验参数
            if (userId == null || request == null) {
                log.warn("用户ID或充值请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("充值金额无效，金额: {}", request.getAmount());
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 模拟充值：增加可用余额
            UserAccount account = getAccountByUserId(userId);
            BigDecimal amount = request.getAmount();
            log.info("充值前余额: {}, 冻结余额: {}", account.getAvailableBalance(), account.getFrozenBalance());

            // 乐观锁更新
            account.setAvailableBalance(account.getAvailableBalance().add(amount));
            account.setTotalRecharge(account.getTotalRecharge().add(amount));
            int updated = accountMapper.updateById(account);
            if (updated == 0) {
                log.error("账户更新失败，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.ACCOUNT_UPDATE_FAILED);
            }
            log.info("充值后余额: {}, 冻结余额: {}", account.getAvailableBalance(), account.getFrozenBalance());

            // 记录流水
            AccountTransaction transaction = createTransaction(userId, TransactionType.RECHARGE,
                    amount, account.getAvailableBalance(), account.getFrozenBalance(),
                    null, null, null, "充值");
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setCompleteTime(LocalDateTime.now());
            transactionMapper.insert(transaction);
            log.info("充值流水记录成功，交易号: {}", transaction.getTransactionNo());

            return convertToTransactionResponse(transaction);
        } catch (BusinessException e) {
            log.error("充值失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("充值时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("充值失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TransactionResponse withdraw(Long userId, WithdrawRequest request) {
        try {
            log.info("用户提现，用户ID: {}, 金额: {}", userId, request.getAmount());
            
            // 校验参数
            if (userId == null || request == null) {
                log.warn("用户ID或提现请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("提现金额无效，金额: {}", request.getAmount());
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            UserAccount account = getAccountByUserId(userId);
            BigDecimal amount = request.getAmount();
            log.info("提现前余额: {}, 冻结余额: {}", account.getAvailableBalance(), account.getFrozenBalance());

            // 验证支付密码
            if (!passwordEncoder.matches(request.getPayPassword(), account.getPayPassword())) {
                log.warn("支付密码错误，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.PAY_PASSWORD_ERROR);
            }
            // 检查可用余额
            if (account.getAvailableBalance().compareTo(amount) < 0) {
                log.warn("可用余额不足，用户ID: {}, 可用余额: {}, 提现金额: {}", userId, account.getAvailableBalance(), amount);
                throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE);
            }

            // 扣减可用余额
            account.setAvailableBalance(account.getAvailableBalance().subtract(amount));
            account.setTotalWithdraw(account.getTotalWithdraw().add(amount));
            int updated = accountMapper.updateById(account);
            if (updated == 0) {
                log.error("账户更新失败，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.ACCOUNT_UPDATE_FAILED);
            }
            log.info("提现后余额: {}, 冻结余额: {}", account.getAvailableBalance(), account.getFrozenBalance());

            // 记录流水
            AccountTransaction transaction = createTransaction(userId, TransactionType.WITHDRAW,
                    amount, account.getAvailableBalance(), account.getFrozenBalance(),
                    null, null, null, request.getNotes() != null ? request.getNotes() : "提现");
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setCompleteTime(LocalDateTime.now());
            transactionMapper.insert(transaction);
            log.info("提现流水记录成功，交易号: {}", transaction.getTransactionNo());

            return convertToTransactionResponse(transaction);
        } catch (BusinessException e) {
            log.error("提现失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("提现时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("提现失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String freezeDeposit(Long userId, BigDecimal amount, Long orderId) {
        try {
            log.info("冻结押金，用户ID: {}, 金额: {}, 订单ID: {}", userId, amount, orderId);
            
            // 校验参数
            if (userId == null || amount == null) {
                log.warn("用户ID或冻结金额为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("冻结金额无效，金额: {}", amount);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            UserAccount account = getAccountByUserId(userId);
            log.info("冻结前余额: {}, 冻结余额: {}", account.getAvailableBalance(), account.getFrozenBalance());

            // 检查可用余额是否足够
            if (account.getAvailableBalance().compareTo(amount) < 0) {
                log.warn("可用余额不足，用户ID: {}, 可用余额: {}, 冻结金额: {}", userId, account.getAvailableBalance(), amount);
                throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE);
            }

            // 从可用余额转移到冻结余额

            account.setAvailableBalance(account.getAvailableBalance().subtract(amount));
            account.setFrozenBalance(account.getFrozenBalance().add(amount));

            int updated = accountMapper.updateById(account);
            if (updated == 0) {
                log.error("账户更新失败，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.ACCOUNT_UPDATE_FAILED);
            }
            log.info("冻结后余额: {}, 冻结余额: {}", account.getAvailableBalance(), account.getFrozenBalance());

            // 生成流水号
            String transactionNo = transactionNoGenerator.generate();

            // 记录流水
            AccountTransaction transaction = createTransaction(userId, TransactionType.DEPOSIT_FREEZE,
                    amount, account.getAvailableBalance(), account.getFrozenBalance(),
                    orderId, null, transactionNo, "押金冻结");
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setCompleteTime(LocalDateTime.now());
            transactionMapper.insert(transaction);
            log.info("押金冻结流水记录成功，交易号: {}", transactionNo);

            return transactionNo;
        } catch (BusinessException e) {
            log.error("冻结押金失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("冻结押金时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("冻结押金失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfreezeDeposit(Long userId, BigDecimal amount, Long orderId) {
        try {
            log.info("解冻押金，用户ID: {}, 金额: {}, 订单ID: {}", userId, amount, orderId);
            
            // 校验参数
            if (userId == null || amount == null) {
                log.warn("用户ID或解冻金额为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("解冻金额无效，金额: {}", amount);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            UserAccount account = getAccountByUserId(userId);
            log.info("解冻前余额: {}, 冻结余额: {}", account.getAvailableBalance(), account.getFrozenBalance());

            // 检查冻结余额是否足够
            if (account.getFrozenBalance().compareTo(amount) < 0) {
                log.warn("冻结余额不足，用户ID: {}, 冻结余额: {}, 解冻金额: {}", userId, account.getFrozenBalance(), amount);
                throw new BusinessException(ErrorCode.INSUFFICIENT_FROZEN_BALANCE);
            }

            // 从冻结余额转回可用余额
            account.setFrozenBalance(account.getFrozenBalance().subtract(amount));
            account.setAvailableBalance(account.getAvailableBalance().add(amount));

            int updated = accountMapper.updateById(account);
            if (updated == 0) {
                log.error("账户更新失败，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.ACCOUNT_UPDATE_FAILED);
            }
            log.info("解冻后余额: {}, 冻结余额: {}", account.getAvailableBalance(), account.getFrozenBalance());

            // 记录流水
            AccountTransaction transaction = createTransaction(userId, TransactionType.DEPOSIT_UNFREEZE,
                    amount, account.getAvailableBalance(), account.getFrozenBalance(),
                    orderId, null, null, "押金解冻");
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setCompleteTime(LocalDateTime.now());
            transactionMapper.insert(transaction);
            log.info("押金解冻流水记录成功，交易号: {}", transaction.getTransactionNo());
        } catch (BusinessException e) {
            log.error("解冻押金失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("解冻押金时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("解冻押金失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferRental(Long fromUserId, Long toUserId, BigDecimal amount, Long orderId) {
        try {
            log.info("转账租金，付款方ID: {}, 收款方ID: {}, 金额: {}, 订单ID: {}", fromUserId, toUserId, amount, orderId);
            
            // 校验参数
            if (fromUserId == null || toUserId == null || amount == null) {
                log.warn("付款方ID、收款方ID或转账金额为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (fromUserId.equals(toUserId)) {
                log.warn("付款方和收款方不能是同一人");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("转账金额无效，金额: {}", amount);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 扣除付款方可用余额
            UserAccount fromAccount = getAccountByUserId(fromUserId);
            log.info("付款方转账前余额: {}, 冻结余额: {}", fromAccount.getAvailableBalance(), fromAccount.getFrozenBalance());
            if (fromAccount.getAvailableBalance().compareTo(amount) < 0) {
                log.warn("付款方可用余额不足，用户ID: {}, 可用余额: {}, 转账金额: {}", fromUserId, fromAccount.getAvailableBalance(), amount);
                throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE);
            }

            fromAccount.setAvailableBalance(fromAccount.getAvailableBalance().subtract(amount));
            int updatedFrom = accountMapper.updateById(fromAccount);
            if (updatedFrom == 0) {
                log.error("付款方账户更新失败，用户ID: {}", fromUserId);
                throw new BusinessException(ErrorCode.ACCOUNT_UPDATE_FAILED);
            }
            log.info("付款方转账后余额: {}, 冻结余额: {}", fromAccount.getAvailableBalance(), fromAccount.getFrozenBalance());

            // 增加收款方可用余额
            UserAccount toAccount = getAccountByUserId(toUserId);
            log.info("收款方转账前余额: {}, 冻结余额: {}", toAccount.getAvailableBalance(), toAccount.getFrozenBalance());
            toAccount.setAvailableBalance(toAccount.getAvailableBalance().add(amount));
            int updatedTo = accountMapper.updateById(toAccount);
            if (updatedTo == 0) {
                log.error("收款方账户更新失败，用户ID: {}", toUserId);
                throw new BusinessException(ErrorCode.ACCOUNT_UPDATE_FAILED);
            }
            log.info("收款方转账后余额: {}, 冻结余额: {}", toAccount.getAvailableBalance(), toAccount.getFrozenBalance());

            // 记录付款方流水
            AccountTransaction fromTrans = createTransaction(fromUserId, TransactionType.RENTAL_PAYMENT,
                    amount, fromAccount.getAvailableBalance(), fromAccount.getFrozenBalance(),
                    orderId, toUserId, null, "租金支付");
            fromTrans.setStatus(TransactionStatus.SUCCESS);
            fromTrans.setCompleteTime(LocalDateTime.now());
            transactionMapper.insert(fromTrans);
            log.info("付款方流水记录成功，交易号: {}", fromTrans.getTransactionNo());

            // 记录收款方流水（可选）
            AccountTransaction toTrans = createTransaction(toUserId, TransactionType.RENTAL_PAYMENT,
                    amount, toAccount.getAvailableBalance(), toAccount.getFrozenBalance(),
                    orderId, fromUserId, null, "租金收入");
            toTrans.setStatus(TransactionStatus.SUCCESS);
            toTrans.setCompleteTime(LocalDateTime.now());
            transactionMapper.insert(toTrans);
            log.info("收款方流水记录成功，交易号: {}", toTrans.getTransactionNo());
        } catch (BusinessException e) {
            log.error("转账租金失败，付款方ID: {}, 收款方ID: {}", fromUserId, toUserId, e);
            throw e;
        } catch (Exception e) {
            log.error("转账租金时发生系统错误，付款方ID: {}, 收款方ID: {}", fromUserId, toUserId, e);
            throw new RuntimeException("转账租金失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductCompensation(Long fromUserId, Long toUserId, BigDecimal amount, Long orderId, String reason) {
        try {
            log.info("扣除赔偿，付款方ID: {}, 收款方ID: {}, 金额: {}, 订单ID: {}, 原因: {}", fromUserId, toUserId, amount, orderId, reason);
            
            // 校验参数
            if (fromUserId == null || toUserId == null || amount == null) {
                log.warn("付款方ID、收款方ID或赔偿金额为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (fromUserId.equals(toUserId)) {
                log.warn("付款方和收款方不能是同一人");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("赔偿金额无效，金额: {}", amount);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 从付款方扣除，转入收款方（类似租金支付）
            transferRental(fromUserId, toUserId, amount, orderId);
            // 可以额外记录赔偿备注，但transferRental已记录流水，如果需要区分类型，可单独实现
            // 这里简单复用，但可以在备注中注明
            // 也可以单独实现一个补偿逻辑，此处略
            log.info("扣除赔偿成功，付款方ID: {}, 收款方ID: {}", fromUserId, toUserId);
        } catch (BusinessException e) {
            log.error("扣除赔偿失败，付款方ID: {}, 收款方ID: {}", fromUserId, toUserId, e);
            throw e;
        } catch (Exception e) {
            log.error("扣除赔偿时发生系统错误，付款方ID: {}, 收款方ID: {}", fromUserId, toUserId, e);
            throw new RuntimeException("扣除赔偿失败", e);
        }
    }

    @Override
    public Page<TransactionResponse> getTransactions(Long userId, Integer page, Integer size) {
        try {
            log.info("获取交易记录，用户ID: {}, 页码: {}, 每页大小: {}", userId, page, size);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (page == null || page < 1) {
                page = 1;
            }
            if (size == null || size < 1 || size > 100) {
                size = 20;
            }
            
            Page<AccountTransaction> transPage = transactionMapper.selectPage(new Page<>(page, size),
                    new LambdaQueryWrapper<AccountTransaction>()
                            .eq(AccountTransaction::getUserId, userId)
                            .orderByDesc(AccountTransaction::getCreateTime));

            List<TransactionResponse> records = transPage.getRecords().stream()
                    .map(this::convertToTransactionResponse)
                    .collect(Collectors.toList());

            Page<TransactionResponse> result = new Page<>(transPage.getCurrent(), transPage.getSize(), transPage.getTotal());
            result.setRecords(records);
            log.info("获取交易记录成功，用户ID: {}, 总数: {}", userId, result.getTotal());
            return result;
        } catch (BusinessException e) {
            log.error("获取交易记录失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取交易记录时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("获取交易记录失败", e);
        }
    }

    // 辅助方法

    private UserAccount getAccountByUserId(Long userId) {
        try {
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            UserAccount account = accountMapper.selectOne(new LambdaQueryWrapper<UserAccount>()
                    .eq(UserAccount::getUserId, userId));
            if (account == null) {
                log.warn("账户不存在，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
            }
            return account;
        } catch (BusinessException e) {
            log.error("获取账户失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取账户时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("获取账户失败", e);
        }
    }

    private AccountTransaction createTransaction(Long userId, TransactionType type, BigDecimal amount,
                                                 BigDecimal afterAvailable, BigDecimal afterFrozen,
                                                 Long orderId, Long relatedUserId, String transactionNo, String notes) {
        try {
            AccountTransaction trans = new AccountTransaction();
            trans.setTransactionNo(transactionNo != null ? transactionNo : transactionNoGenerator.generate());
            trans.setUserId(userId);
            trans.setType(type);
            trans.setAmount(amount);
            trans.setBeforeBalance(null); // 可以查询前值，但简单起见不记录
            trans.setAfterBalance(afterAvailable);
            trans.setBeforeFrozen(null);
            trans.setAfterFrozen(afterFrozen);
            trans.setRelatedOrderId(orderId);
            trans.setRelatedUserId(relatedUserId);
            trans.setStatus(TransactionStatus.PENDING); // 初始为处理中
            trans.setNotes(notes);
            trans.setCreateTime(LocalDateTime.now());
            return trans;
        } catch (Exception e) {
            log.error("创建交易记录失败", e);
            throw new RuntimeException("创建交易记录失败", e);
        }
    }

    private TransactionResponse convertToTransactionResponse(AccountTransaction trans) {
        try {
            return TransactionResponse.builder()
                    .id(trans.getId())
                    .transactionNo(trans.getTransactionNo())
                    .type(trans.getType())
                    .amount(trans.getAmount())
                    .afterBalance(trans.getAfterBalance())
                    .afterFrozen(trans.getAfterFrozen())
                    .relatedOrderId(trans.getRelatedOrderId())
                    .relatedUserId(trans.getRelatedUserId())
                    .status(trans.getStatus())
                    .notes(trans.getNotes())
                    .createTime(trans.getCreateTime())
                    .completeTime(trans.getCompleteTime())
                    .build();
        } catch (Exception e) {
            log.error("转换交易记录失败，交易ID: {}", trans.getId(), e);
            throw new RuntimeException("转换交易记录失败", e);
        }
    }

    @Override
    public void setPayPassword(Long userId, String payPassword) {
        try {
            log.info("设置支付密码，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (payPassword == null || payPassword.trim().isEmpty()) {
                log.warn("支付密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (payPassword.length() < 6) {
                log.warn("支付密码长度不足");
                throw new BusinessException(ErrorCode.BAD_REQUEST, "支付密码长度至少6位");
            }
            
            UserAccount account = getAccountByUserId(userId);
            if (account.getPayPassword() != null) {
                log.warn("支付密码已设置，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.PAY_PASSWORD_ALREADY_SET);
            }
            
            account.setPayPassword(passwordEncoder.encode(payPassword));
            account.setUpdateTime(LocalDateTime.now());
            int updated = accountMapper.updateById(account);
            if (updated == 0) {
                log.error("设置支付密码失败，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.ACCOUNT_UPDATE_FAILED);
            }
            log.info("设置支付密码成功，用户ID: {}", userId);
        } catch (BusinessException e) {
            log.error("设置支付密码失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("设置支付密码时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("设置支付密码失败", e);
        }
    }

    @Override
    public void changePayPassword(Long userId, String oldPassword, String newPassword) {
        try {
            log.info("修改支付密码，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (oldPassword == null || oldPassword.trim().isEmpty()) {
                log.warn("旧支付密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (newPassword == null || newPassword.trim().isEmpty()) {
                log.warn("新支付密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (newPassword.length() < 6) {
                log.warn("新支付密码长度不足");
                throw new BusinessException(ErrorCode.BAD_REQUEST, "支付密码长度至少6位");
            }
            
            UserAccount account = getAccountByUserId(userId);
            if (account.getPayPassword() == null) {
                log.warn("支付密码未设置，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.PAY_PASSWORD_NOT_SET);
            }
            
            if (!passwordEncoder.matches(oldPassword, account.getPayPassword())) {
                log.warn("旧支付密码错误，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.PAY_PASSWORD_ERROR);
            }
            
            account.setPayPassword(passwordEncoder.encode(newPassword));
            account.setUpdateTime(LocalDateTime.now());
            int updated = accountMapper.updateById(account);
            if (updated == 0) {
                log.error("修改支付密码失败，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.ACCOUNT_UPDATE_FAILED);
            }
            log.info("修改支付密码成功，用户ID: {}", userId);
        } catch (BusinessException e) {
            log.error("修改支付密码失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("修改支付密码时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("修改支付密码失败", e);
        }
    }

    @Override
    public boolean verifyPayPassword(Long userId, String payPassword) {
        try {
            log.info("验证支付密码，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (payPassword == null || payPassword.trim().isEmpty()) {
                log.warn("支付密码为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            UserAccount account = getAccountByUserId(userId);
            if (account.getPayPassword() == null) {
                log.warn("支付密码未设置，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.PAY_PASSWORD_NOT_SET);
            }
            
            boolean result = passwordEncoder.matches(payPassword, account.getPayPassword());
            log.info("验证支付密码结果: {}, 用户ID: {}", result, userId);
            return result;
        } catch (BusinessException e) {
            log.error("验证支付密码失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("验证支付密码时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("验证支付密码失败", e);
        }
    }

    @Override
    public boolean hasPayPassword(Long userId) {
        try {
            log.info("检查是否设置支付密码，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            UserAccount account = getAccountByUserId(userId);
            boolean result = account.getPayPassword() != null;
            log.info("检查支付密码设置结果: {}, 用户ID: {}", result, userId);
            return result;
        } catch (BusinessException e) {
            log.error("检查支付密码设置失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("检查支付密码设置时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("检查支付密码设置失败", e);
        }
    }
}
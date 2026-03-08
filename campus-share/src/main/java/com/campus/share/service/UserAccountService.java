package com.campus.share.service;

import com.campus.share.dto.request.RechargeRequest;
import com.campus.share.dto.request.WithdrawRequest;
import com.campus.share.dto.response.AccountDetailResponse;
import com.campus.share.dto.response.TransactionResponse;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.math.BigDecimal;

public interface UserAccountService {
    // 账户查询
    AccountDetailResponse getAccountDetail(Long userId);

    // 充值
    TransactionResponse recharge(Long userId, RechargeRequest request);

    // 提现
    TransactionResponse withdraw(Long userId, WithdrawRequest request);

    // 押金冻结（由订单模块调用）
    String freezeDeposit(Long userId, BigDecimal amount, Long orderId);

    // 押金解冻（由订单模块调用）
    void unfreezeDeposit(Long userId, BigDecimal amount, Long orderId);

    // 租金支付（转账）
    void transferRental(Long fromUserId, Long toUserId, BigDecimal amount, Long orderId);

    // 赔偿扣除
    void deductCompensation(Long fromUserId, Long toUserId, BigDecimal amount, Long orderId, String reason);

    // 查询交易流水
    Page<TransactionResponse> getTransactions(Long userId, Integer page, Integer size);
    
    // 支付密码相关
    void setPayPassword(Long userId, String payPassword);
    void changePayPassword(Long userId, String oldPassword, String newPassword);
    boolean verifyPayPassword(Long userId, String payPassword);
    boolean hasPayPassword(Long userId);
}
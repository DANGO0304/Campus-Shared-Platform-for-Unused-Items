package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.dto.request.RealNameAuthRequest;
import com.campus.share.dto.response.RealNameAuthResponse;
import com.campus.share.dto.response.UserSimpleResponse;
import com.campus.share.entity.RealNameAuth;
import com.campus.share.entity.User;
import com.campus.share.mapper.RealNameAuthMapper;
import com.campus.share.mapper.UserMapper;
import com.campus.share.service.AuthService;
import com.campus.share.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final RealNameAuthMapper authMapper;
    private final UserMapper userMapper;
    private final UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAuth(Long userId, RealNameAuthRequest request) {
        try {
            log.info("开始提交实名认证，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request == null) {
                log.warn("请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getRealName() == null || request.getRealName().trim().isEmpty()) {
                log.warn("真实姓名为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getIdCardNumber() == null || request.getIdCardNumber().trim().isEmpty()) {
                log.warn("身份证号为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 检查用户是否已实名
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            if (user.getIsRealNameVerified()) {
                log.warn("用户已实名认证，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.ALREADY_REAL_NAME_VERIFIED);
            }
            
            // 检查是否有待审核的记录
            Long pendingCount = authMapper.selectCount(new LambdaQueryWrapper<RealNameAuth>()
                    .eq(RealNameAuth::getUserId, userId)
                    .eq(RealNameAuth::getStatus, 0));
            if (pendingCount > 0) {
                log.warn("用户已提交实名认证申请，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.AUTH_ALREADY_SUBMITTED);
            }

            RealNameAuth auth = new RealNameAuth();
            auth.setUserId(userId);
            auth.setRealName(request.getRealName());
            auth.setIdCardNumber(request.getIdCardNumber());
            auth.setStatus(0);
            auth.setCreateTime(LocalDateTime.now());
            authMapper.insert(auth);
            log.info("实名认证申请提交成功，申请ID: {}, 用户ID: {}", auth.getId(), userId);
        } catch (BusinessException e) {
            log.error("提交实名认证失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("提交实名认证时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "提交实名认证失败");
        }
    }

    @Override
    public Page<RealNameAuthResponse> getAuthList(Integer status, Integer page, Integer size) {
        try {
            log.debug("获取实名认证列表，状态: {}, 页码: {}, 每页大小: {}", status, page, size);
            
            // 校验参数
            if (page == null || page < 1) {
                page = 1;
            }
            if (size == null || size < 1 || size > 100) {
                size = 20;
            }
            
            LambdaQueryWrapper<RealNameAuth> wrapper = new LambdaQueryWrapper<>();
            if (status != null) {
                wrapper.eq(RealNameAuth::getStatus, status);
            }
            wrapper.orderByDesc(RealNameAuth::getCreateTime);

            Page<RealNameAuth> authPage = authMapper.selectPage(new Page<>(page, size), wrapper);
            List<RealNameAuthResponse> records = authPage.getRecords().stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());

            Page<RealNameAuthResponse> result = new Page<>(authPage.getCurrent(), authPage.getSize(), authPage.getTotal());
            result.setRecords(records);
            log.debug("获取实名认证列表成功，总数: {}", result.getTotal());
            return result;
        } catch (BusinessException e) {
            log.error("获取实名认证列表失败", e);
            throw e;
        } catch (Exception e) {
            log.error("获取实名认证列表时发生系统错误", e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取实名认证列表失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewAuth(Long adminId, Long authId, Boolean pass, String rejectReason) {
        try {
            log.info("管理员审核实名认证，管理员ID: {}, 认证ID: {}, 是否通过: {}", adminId, authId, pass);
            
            // 校验参数
            if (adminId == null) {
                log.warn("管理员ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (authId == null) {
                log.warn("认证ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (pass == null) {
                log.warn("审核结果为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            RealNameAuth auth = authMapper.selectById(authId);
            if (auth == null) {
                log.warn("实名认证记录不存在，认证ID: {}", authId);
                throw new BusinessException(ErrorCode.AUTH_NOT_FOUND);
            }
            if (auth.getStatus() != 0) {
                log.warn("实名认证已处理，认证ID: {}, 当前状态: {}", authId, auth.getStatus());
                throw new BusinessException(ErrorCode.AUTH_ALREADY_HANDLED);
            }

            if (pass) {
                auth.setStatus(1);
                // 更新用户表的实名状态和真实姓名
                User user = userMapper.selectById(auth.getUserId());
                if (user == null) {
                    log.warn("用户不存在，用户ID: {}", auth.getUserId());
                    throw new BusinessException(ErrorCode.USER_NOT_FOUND);
                }
                user.setRealName(auth.getRealName());
                user.setIsRealNameVerified(true);
                user.setUpdateTime(LocalDateTime.now());
                userMapper.updateById(user);
                log.info("实名认证通过，认证ID: {}, 用户ID: {}", authId, auth.getUserId());
            } else {
                if (rejectReason == null || rejectReason.trim().isEmpty()) {
                    log.warn("拒绝原因不能为空，认证ID: {}", authId);
                    throw new BusinessException(ErrorCode.REJECT_REASON_REQUIRED);
                }
                auth.setStatus(2);
                auth.setRejectReason(rejectReason);
                log.info("实名认证拒绝，认证ID: {}, 用户ID: {}", authId, auth.getUserId());
            }
            auth.setHandledBy(adminId);
            auth.setUpdateTime(LocalDateTime.now());
            authMapper.updateById(auth);
            log.info("实名认证审核完成，认证ID: {}", authId);
        } catch (BusinessException e) {
            log.error("审核实名认证失败，管理员ID: {}, 认证ID: {}", adminId, authId, e);
            throw e;
        } catch (Exception e) {
            log.error("审核实名认证时发生系统错误，管理员ID: {}, 认证ID: {}", adminId, authId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "审核实名认证失败");
        }
    }

    private RealNameAuthResponse convertToResponse(RealNameAuth auth) {
        UserSimpleResponse user = userService.getUserSimple(auth.getUserId());
        UserSimpleResponse handler = auth.getHandledBy() != null ? userService.getUserSimple(auth.getHandledBy()) : null;

        return RealNameAuthResponse.builder()
                .id(auth.getId())
                .user(user)
                .realName(auth.getRealName())
                .idCardNumber(auth.getIdCardNumber())
                .idCardFrontUrl(auth.getIdCardFrontUrl())
                .idCardBackUrl(auth.getIdCardBackUrl())
                .studentCardUrl(auth.getStudentCardUrl())
                .status(auth.getStatus())
                .rejectReason(auth.getRejectReason())
                .handler(handler)
                .createTime(auth.getCreateTime())
                .updateTime(auth.getUpdateTime())
                .build();
    }
}
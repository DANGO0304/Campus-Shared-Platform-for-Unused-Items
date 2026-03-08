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
import com.campus.share.service.RealNameAuthService;
import com.campus.share.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RealNameAuthServiceImpl implements RealNameAuthService {
    private final RealNameAuthMapper authMapper;
    private final UserMapper userMapper;
    private final UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAuth(Long userId, RealNameAuthRequest request) {
        try {
            log.info("用户提交实名认证，用户ID: {}", userId);
            
            // 校验参数
            if (request == null) {
                log.warn("实名认证请求参数为空，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getRealName() == null || request.getRealName().trim().isEmpty()) {
                log.warn("真实姓名为空，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getIdCardNumber() == null || request.getIdCardNumber().trim().isEmpty()) {
                log.warn("身份证号为空，用户ID: {}", userId);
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
                log.warn("用户已有待审核的实名认证记录，用户ID: {}", userId);
                throw new BusinessException(ErrorCode.AUTH_ALREADY_SUBMITTED);
            }

            RealNameAuth auth = new RealNameAuth();
            auth.setUserId(userId);
            auth.setRealName(request.getRealName());
            auth.setIdCardNumber(request.getIdCardNumber());
            auth.setIdCardFrontUrl("");
            auth.setIdCardBackUrl("");
            auth.setStudentCardUrl("");
            auth.setStatus(0);
            auth.setRejectReason(null);
            auth.setHandledBy(null);
            auth.setCreateTime(LocalDateTime.now());
            auth.setUpdateTime(LocalDateTime.now());
            authMapper.insert(auth);
            log.info("实名认证提交成功，认证ID: {}, 用户ID: {}", auth.getId(), userId);
        } catch (BusinessException e) {
            log.error("提交实名认证失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("提交实名认证时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("提交实名认证失败", e);
        }
    }

    @Override
    public Page<RealNameAuthResponse> getAuthList(Integer status, Integer page, Integer size) {
        try {
            log.info("获取实名认证列表，状态: {}, 页码: {}, 每页大小: {}", status, page, size);
            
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
            log.info("查询到 {} 条实名认证记录", authPage.getTotal());
            
            // 批量转换实名认证记录为响应DTO，减少数据库查询次数
            List<RealNameAuthResponse> records = batchConvertToResponse(authPage.getRecords());

            Page<RealNameAuthResponse> result = new Page<>(authPage.getCurrent(), authPage.getSize(), authPage.getTotal());
            result.setRecords(records);
            log.info("实名认证列表构建完成，返回 {} 条记录", records.size());
            return result;
        } catch (Exception e) {
            log.error("获取实名认证列表失败", e);
            throw new RuntimeException("获取实名认证列表失败", e);
        }
    }

    // 批量转换实名认证记录为RealNameAuthResponse，减少数据库查询次数
    private List<RealNameAuthResponse> batchConvertToResponse(List<RealNameAuth> auths) {
        try {
            if (auths == null || auths.isEmpty()) {
                return java.util.Collections.emptyList();
            }
            
            // 批量获取用户ID
            java.util.Set<Long> userIds = new java.util.HashSet<>();
            for (RealNameAuth auth : auths) {
                userIds.add(auth.getUserId());
                if (auth.getHandledBy() != null) {
                    userIds.add(auth.getHandledBy());
                }
            }
            
            // 批量查询用户信息
            Map<Long, UserSimpleResponse> userMap = new java.util.HashMap<>();
            for (Long userId : userIds) {
                try {
                    UserSimpleResponse user = userService.getUserSimple(userId);
                    userMap.put(userId, user);
                } catch (Exception e) {
                    log.error("获取用户信息失败，用户ID: {}", userId, e);
                }
            }
            
            // 构建响应
            return auths.stream().map(auth -> {
                UserSimpleResponse user = userMap.get(auth.getUserId());
                UserSimpleResponse handler = auth.getHandledBy() != null ? userMap.get(auth.getHandledBy()) : null;
                
                if (user == null) {
                    log.warn("实名认证记录转换失败，缺少用户信息，认证ID: {}", auth.getId());
                    return null;
                }
                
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
            }).filter(java.util.Objects::nonNull).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("批量转换实名认证记录失败", e);
            throw new RuntimeException("批量转换实名认证记录失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reviewAuth(Long adminId, Long authId, Boolean pass, String rejectReason) {
        try {
            log.info("管理员审核实名认证，管理员ID: {}, 认证ID: {}, 是否通过: {}", adminId, authId, pass);
            
            // 校验参数
            if (adminId == null || authId == null || pass == null) {
                log.warn("审核参数为空，管理员ID: {}, 认证ID: {}", adminId, authId);
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (!pass && (rejectReason == null || rejectReason.trim().isEmpty())) {
                log.warn("拒绝原因为空，认证ID: {}", authId);
                throw new BusinessException(ErrorCode.REJECT_REASON_REQUIRED);
            }
            
            RealNameAuth auth = authMapper.selectById(authId);
            if (auth == null) {
                log.warn("实名认证记录不存在，认证ID: {}", authId);
                throw new BusinessException(ErrorCode.AUTH_NOT_FOUND);
            }
            if (auth.getStatus() != 0) {
                log.warn("实名认证记录已处理，认证ID: {}, 当前状态: {}", authId, auth.getStatus());
                throw new BusinessException(ErrorCode.AUTH_ALREADY_HANDLED);
            }

//        if (pass) {
//            messageService.sendSystemMessage(auth.getUserId(), "您的实名认证已通过", null);
//        } else {
//            messageService.sendSystemMessage(auth.getUserId(), "您的实名认证被拒绝：" + rejectReason, null);
//        }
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
                userMapper.updateById(user);
                log.info("实名认证通过，认证ID: {}, 用户ID: {}", authId, auth.getUserId());
            } else {
                auth.setStatus(2);
                auth.setRejectReason(rejectReason);
                log.info("实名认证拒绝，认证ID: {}, 用户ID: {}, 拒绝原因: {}", authId, auth.getUserId(), rejectReason);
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
            throw new RuntimeException("审核实名认证失败", e);
        }
    }

    @Override
    public RealNameAuthResponse getUserAuthStatus(Long userId) {
        try {
            log.info("获取用户实名认证状态，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            RealNameAuth auth = authMapper.selectOne(new LambdaQueryWrapper<RealNameAuth>()
                    .eq(RealNameAuth::getUserId, userId)
                    .orderByDesc(RealNameAuth::getCreateTime)
                    .last("LIMIT 1"));
            if (auth == null) {
                log.info("用户未提交实名认证，用户ID: {}", userId);
                return RealNameAuthResponse.builder()
                        .userId(userId)
                        .status(-1)
                        .build();
            }
            RealNameAuthResponse response = convertToResponse(auth);
            log.info("获取用户实名认证状态成功，用户ID: {}, 状态: {}", userId, response.getStatus());
            return response;
        } catch (BusinessException e) {
            log.error("获取用户实名认证状态失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取用户实名认证状态时发生系统错误，用户ID: {}", userId, e);
            throw new RuntimeException("获取用户实名认证状态失败", e);
        }
    }

    private RealNameAuthResponse convertToResponse(RealNameAuth auth) {
        try {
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
        } catch (Exception e) {
            log.error("转换实名认证记录失败，认证ID: {}", auth.getId(), e);
            throw new RuntimeException("转换实名认证记录失败", e);
        }
    }
}
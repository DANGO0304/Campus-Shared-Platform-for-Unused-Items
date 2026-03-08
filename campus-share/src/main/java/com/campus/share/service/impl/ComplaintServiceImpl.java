package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.ComplaintStatus;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.common.util.FileStorageService;
import com.campus.share.dto.admin.request.AdminComplaintHandleRequest;
import com.campus.share.dto.admin.request.AdminComplaintQueryRequest;
import com.campus.share.dto.request.ComplaintCreateRequest;
import com.campus.share.dto.response.ComplaintResponse;
import com.campus.share.dto.response.OrderSimpleResponse;
import com.campus.share.dto.response.UserSimpleResponse;
import com.campus.share.entity.Complaint;
import com.campus.share.entity.Order;
import com.campus.share.entity.User;
import com.campus.share.mapper.ComplaintMapper;
import com.campus.share.mapper.OrderMapper;
import com.campus.share.mapper.UserMapper;
import com.campus.share.service.ComplaintService;
import com.campus.share.service.CreditService;
import com.campus.share.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {
    private final ComplaintMapper complaintMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final UserService userService;
    private final CreditService creditService;
    private final FileStorageService fileStorageService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createComplaint(Long reporterId, ComplaintCreateRequest request) {
        try {
            log.info("开始创建投诉，举报人ID: {}", reporterId);
            
            // 校验被举报人存在
            User reportedUser = userMapper.selectById(request.getReportedUserId());
            if (reportedUser == null) {
                log.warn("被举报人不存在，被举报人ID: {}", request.getReportedUserId());
                throw new BusinessException(ErrorCode.USER_NOT_FOUND);
            }
            
            // 不能举报自己
            if (reporterId.equals(request.getReportedUserId())) {
                log.warn("不能举报自己，用户ID: {}", reporterId);
                throw new BusinessException(ErrorCode.CANNOT_REPORT_SELF);
            }
            
            // 如果有订单关联，校验订单存在且举报人是参与者
            if (request.getRelatedOrderId() != null) {
                Order order = orderMapper.selectById(request.getRelatedOrderId());
                if (order == null) {
                    log.warn("关联订单不存在，订单ID: {}", request.getRelatedOrderId());
                    throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
                }
                if (!order.getRenterId().equals(reporterId) && !order.getOwnerId().equals(reporterId)) {
                    log.warn("举报人不是订单参与者，用户ID: {}, 订单ID: {}", reporterId, request.getRelatedOrderId());
                    throw new BusinessException(ErrorCode.FORBIDDEN);
                }
            }
            
            // 检查是否已存在待处理的举报（防止重复）
            Long pendingCount = complaintMapper.selectCount(new LambdaQueryWrapper<Complaint>()
                    .eq(Complaint::getReporterId, reporterId)
                    .eq(Complaint::getReportedUserId, request.getReportedUserId())
                    .eq(Complaint::getRelatedOrderId, request.getRelatedOrderId())
                    .eq(Complaint::getStatus, ComplaintStatus.PENDING));
            if (pendingCount > 0) {
                log.warn("已存在待处理的投诉，举报人ID: {}, 被举报人ID: {}", reporterId, request.getReportedUserId());
                throw new BusinessException(ErrorCode.COMPLAINT_ALREADY_EXISTS);
            }

            // 保存证据图片
            List<String> evidenceUrls = null;
            if (request.getEvidences() != null && !request.getEvidences().isEmpty()) {
                evidenceUrls = request.getEvidences().stream()
                        .map(file -> fileStorageService.storeFile(file))
                        .collect(Collectors.toList());
                log.debug("保存证据图片成功，数量: {}", evidenceUrls.size());
            }

            Complaint complaint = new Complaint();
            complaint.setReporterId(reporterId);
            complaint.setReportedUserId(request.getReportedUserId());
            complaint.setRelatedOrderId(request.getRelatedOrderId());
            complaint.setComplaintType(request.getComplaintType());
            complaint.setDescription(request.getDescription());
            
            try {
                if (evidenceUrls != null) {
                    complaint.setEvidenceUrls(objectMapper.writeValueAsString(evidenceUrls));
                }
            } catch (JsonProcessingException e) {
                log.error("证据图片URL序列化失败", e);
                throw new RuntimeException("证据图片URL序列化失败", e);
            }
            
            complaint.setStatus(ComplaintStatus.PENDING);
            complaint.setCreateTime(LocalDateTime.now());
            complaintMapper.insert(complaint);
            log.info("投诉创建成功，投诉ID: {}", complaint.getId());
        } catch (BusinessException e) {
            log.error("创建投诉失败，举报人ID: {}", reporterId, e);
            throw e;
        } catch (Exception e) {
            log.error("创建投诉时发生系统错误，举报人ID: {}", reporterId, e);
            throw new RuntimeException("创建投诉失败", e);
        }
    }

    @Override
    public Page<ComplaintResponse> getMyComplaints(AdminComplaintQueryRequest request) {
        try {
            log.debug("获取我的投诉列表，请求参数: {}", request);
            
            LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();
            if (request.getStatus() != null) {
                wrapper.eq(Complaint::getStatus, request.getStatus());
            }
            if (request.getComplaintType() != null) {
                wrapper.eq(Complaint::getComplaintType, request.getComplaintType());
            }
            if (request.getReporterId() != null) {
                wrapper.eq(Complaint::getReporterId, request.getReporterId());
            }
            if (request.getReportedUserId() != null) {
                wrapper.eq(Complaint::getReportedUserId, request.getReportedUserId());
            }
            wrapper.orderByDesc(Complaint::getCreateTime);

            Page<Complaint> complaintPage = complaintMapper.selectPage(new Page<>(request.getPage(), request.getSize()), wrapper);
            Page<ComplaintResponse> responsePage = convertPage(complaintPage);
            log.debug("获取我的投诉列表成功，总数: {}", responsePage.getTotal());
            return responsePage;
        } catch (Exception e) {
            log.error("获取我的投诉列表失败", e);
            throw new RuntimeException("获取投诉列表失败", e);
        }
    }

    @Override
    public Page<ComplaintResponse> getMyComplaints(Long userId, Integer page, Integer size) {
        return getUserComplaints(userId, page, size);
    }

    public Page<ComplaintResponse> getUserComplaints(Long userId, Integer page, Integer size) {
        try {
            log.debug("获取用户投诉列表，用户ID: {}, 页码: {}, 每页大小: {}", userId, page, size);
            
            Page<Complaint> complaintPage = complaintMapper.selectPage(new Page<>(page, size),
                    new LambdaQueryWrapper<Complaint>()
                            .eq(Complaint::getReporterId, userId)
                            .orderByDesc(Complaint::getCreateTime));
            Page<ComplaintResponse> responsePage = convertPage(complaintPage);
            log.debug("获取用户投诉列表成功，总数: {}", responsePage.getTotal());
            return responsePage;
        } catch (Exception e) {
            log.error("获取用户投诉列表失败，用户ID: {}", userId, e);
            throw new RuntimeException("获取投诉列表失败", e);
        }
    }

    @Override
    public Page<ComplaintResponse> adminGetComplaints(AdminComplaintQueryRequest request) {
        try {
            log.debug("管理员获取投诉列表，请求参数: {}", request);
            
            LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();
            if (request.getStatus() != null) {
                wrapper.eq(Complaint::getStatus, request.getStatus());
            }
            if (request.getComplaintType() != null) {
                wrapper.eq(Complaint::getComplaintType, request.getComplaintType());
            }
            if (request.getReporterId() != null) {
                wrapper.eq(Complaint::getReporterId, request.getReporterId());
            }
            if (request.getReportedUserId() != null) {
                wrapper.eq(Complaint::getReportedUserId, request.getReportedUserId());
            }
            wrapper.orderByDesc(Complaint::getCreateTime);

            Page<Complaint> complaintPage = complaintMapper.selectPage(new Page<>(request.getPage(), request.getSize()), wrapper);
            Page<ComplaintResponse> responsePage = convertPage(complaintPage);
            log.debug("管理员获取投诉列表成功，总数: {}", responsePage.getTotal());
            return responsePage;
        } catch (Exception e) {
            log.error("管理员获取投诉列表失败", e);
            throw new RuntimeException("获取投诉列表失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminHandleComplaint(Long adminId, AdminComplaintHandleRequest request) {
        try {
            log.info("管理员处理投诉，管理员ID: {}, 投诉ID: {}", adminId, request.getComplaintId());
            
            Complaint complaint = complaintMapper.selectById(request.getComplaintId());
            if (complaint == null) {
                log.warn("投诉不存在，投诉ID: {}", request.getComplaintId());
                throw new BusinessException(ErrorCode.COMPLAINT_NOT_FOUND);
            }
            if (complaint.getStatus() != ComplaintStatus.PENDING) {
                log.warn("投诉已处理，投诉ID: {}, 当前状态: {}", request.getComplaintId(), complaint.getStatus());
                throw new BusinessException(ErrorCode.COMPLAINT_ALREADY_HANDLED);
            }

            complaint.setStatus(ComplaintStatus.HANDLED);
            complaint.setHandledBy(adminId);
            complaint.setHandlingResult(request.getHandlingResult());
            complaint.setPunishmentType(request.getPunishmentType());

            // 处理处罚
            if (request.getPunishmentType() != null) {
                User reportedUser = userMapper.selectById(complaint.getReportedUserId());
                if (reportedUser == null) {
                    log.warn("被举报人不存在，被举报人ID: {}", complaint.getReportedUserId());
                    throw new BusinessException(ErrorCode.USER_NOT_FOUND);
                }

                Map<String, Object> details = new HashMap<>();
                switch (request.getPunishmentType()) {
                    case DEDUCTION:
                        if (request.getDeductionPoints() == null) {
                            log.warn("处罚详情缺失，需要扣分点数");
                            throw new BusinessException(ErrorCode.PUNISHMENT_DETAILS_REQUIRED);
                        }
                        details.put("points", request.getDeductionPoints());
                        // 使用CreditService扣除信用分
                        log.info("扣除被举报人信用分，用户ID: {}, 扣除点数: {}", reportedUser.getId(), request.getDeductionPoints());
                        creditService.updateUserCredit(reportedUser.getId(), -request.getDeductionPoints());
                        break;
                    case FREEZE:
                        if (request.getFreezeDays() == null) {
                            log.warn("处罚详情缺失，需要冻结天数");
                            throw new BusinessException(ErrorCode.PUNISHMENT_DETAILS_REQUIRED);
                        }
                        details.put("days", request.getFreezeDays());
                        reportedUser.setStatus(2); // 冻结
                        userMapper.updateById(reportedUser);
                        log.info("冻结用户账号，用户ID: {}, 冻结天数: {}", reportedUser.getId(), request.getFreezeDays());
                        break;
                    case BAN:
                        reportedUser.setStatus(3); // 注销/封禁
                        userMapper.updateById(reportedUser);
                        log.info("封禁用户账号，用户ID: {}", reportedUser.getId());
                        break;
                    case WARNING:
                        // 无需额外操作
                        log.info("警告用户，用户ID: {}", reportedUser.getId());
                        break;
                }
                
                try {
                    if (!details.isEmpty()) {
                        complaint.setPunishmentDetails(objectMapper.writeValueAsString(details));
                    }
                } catch (JsonProcessingException e) {
                    log.error("处罚详情序列化失败", e);
                    throw new RuntimeException("处罚详情序列化失败", e);
                }
            }

            complaint.setUpdateTime(LocalDateTime.now());
            complaintMapper.updateById(complaint);
            log.info("投诉处理成功，投诉ID: {}", complaint.getId());
        } catch (BusinessException e) {
            log.error("处理投诉失败，管理员ID: {}, 投诉ID: {}", adminId, request.getComplaintId(), e);
            throw e;
        } catch (Exception e) {
            log.error("处理投诉时发生系统错误，管理员ID: {}, 投诉ID: {}", adminId, request.getComplaintId(), e);
            throw new RuntimeException("处理投诉失败", e);
        }
    }

    @Override
    public ComplaintResponse getComplaintDetail(Long complaintId, Long userId) {
        try {
            log.debug("获取投诉详情，投诉ID: {}, 用户ID: {}", complaintId, userId);
            
            Complaint complaint = complaintMapper.selectById(complaintId);
            if (complaint == null) {
                log.warn("投诉不存在，投诉ID: {}", complaintId);
                throw new BusinessException(ErrorCode.COMPLAINT_NOT_FOUND);
            }
            
            // 权限校验：只有举报人、被举报人或管理员可查看
            boolean isAdmin = userService.isAdmin(userId);
            if (!complaint.getReporterId().equals(userId) && !complaint.getReportedUserId().equals(userId) && !isAdmin) {
                log.warn("无权限查看投诉，用户ID: {}, 投诉ID: {}", userId, complaintId);
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
            
            ComplaintResponse response = convertToResponse(complaint);
            log.debug("获取投诉详情成功，投诉ID: {}", complaintId);
            return response;
        } catch (BusinessException e) {
            log.error("获取投诉详情失败，投诉ID: {}, 用户ID: {}", complaintId, userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取投诉详情时发生系统错误，投诉ID: {}, 用户ID: {}", complaintId, userId, e);
            throw new RuntimeException("获取投诉详情失败", e);
        }
    }

    /**
     * 将 Page<Complaint> 转换为 Page<ComplaintResponse>
     */
    private Page<ComplaintResponse> convertPage(Page<Complaint> complaintPage) {
        List<ComplaintResponse> records = complaintPage.getRecords().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        Page<ComplaintResponse> result = new Page<>(complaintPage.getCurrent(), complaintPage.getSize(), complaintPage.getTotal());
        result.setRecords(records);
        return result;
    }

    /**
     * 将 Complaint 实体转换为 ComplaintResponse DTO
     */
    private ComplaintResponse convertToResponse(Complaint complaint) {
        UserSimpleResponse reporter = userService.getUserSimple(complaint.getReporterId());
        UserSimpleResponse reported = userService.getUserSimple(complaint.getReportedUserId());
        UserSimpleResponse handler = complaint.getHandledBy() != null ? userService.getUserSimple(complaint.getHandledBy()) : null;
        OrderSimpleResponse order = null;
        if (complaint.getRelatedOrderId() != null) {
            Order orderEntity = orderMapper.selectById(complaint.getRelatedOrderId());
            if (orderEntity != null) {
                order = OrderSimpleResponse.builder()
                        .id(orderEntity.getId())
                        .orderNo(orderEntity.getOrderNo())
                        .status(orderEntity.getStatus())
                        .rentalType(orderEntity.getRentalType())
                        .totalAmount(orderEntity.getTotalAmount())
                        .depositAmount(orderEntity.getDepositAmount())
                        .startDate(orderEntity.getStartDate())
                        .endDate(orderEntity.getEndDate())
                        .createTime(orderEntity.getCreateTime())
                        .build();
            }
        }

        List<String> evidenceUrls = null;
        if (StringUtils.hasText(complaint.getEvidenceUrls())) {
            try {
                evidenceUrls = objectMapper.readValue(complaint.getEvidenceUrls(), new TypeReference<List<String>>() {});
            } catch (JsonProcessingException e) {
                log.error("证据图片URL反序列化失败，投诉ID: {}", complaint.getId(), e);
            }
        }

        return ComplaintResponse.builder()
                .id(complaint.getId())
                .reporter(reporter)
                .reportedUser(reported)
                .relatedOrder(order)
                .complaintType(complaint.getComplaintType())
                .description(complaint.getDescription())
                .evidenceUrls(evidenceUrls)
                .status(complaint.getStatus())
                .handler(handler)
                .handlingResult(complaint.getHandlingResult())
                .punishmentType(complaint.getPunishmentType())
                .punishmentDetails(complaint.getPunishmentDetails())
                .createTime(complaint.getCreateTime())
                .updateTime(complaint.getUpdateTime())
                .build();
    }
}
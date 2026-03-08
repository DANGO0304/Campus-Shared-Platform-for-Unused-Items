package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.*;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.common.util.OrderNoGenerator;
import com.campus.share.dto.admin.request.AdminOrderQueryRequest;
import com.campus.share.dto.request.OrderCancelRequest;
import com.campus.share.dto.request.OrderCreateRequest;
import com.campus.share.dto.response.*;
import com.campus.share.entity.Item;
import com.campus.share.entity.Order;
import com.campus.share.entity.OrderPayment;
import com.campus.share.mapper.ItemMapper;
import com.campus.share.mapper.OrderMapper;
import com.campus.share.mapper.OrderPaymentMapper;
import com.campus.share.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderMapper orderMapper;
    private final OrderPaymentMapper orderPaymentMapper;
    private final ItemMapper itemMapper;
    private final UserService userService;
    private final ItemService itemService;
    private final UserAccountService userAccountService;
    private final CreditService creditService;
    private final MessageService messageService;
    private final OrderNoGenerator orderNoGenerator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponse createOrder(Long userId, OrderCreateRequest request) {
        log.info("用户创建订单，用户ID: {}, 物品ID: {}", userId, request.getItemId());
        // 1. 校验物品
        Item item = itemMapper.selectById(request.getItemId());
        if (item == null) {
            log.warn("物品不存在，物品ID: {}", request.getItemId());
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
        }
        if (item.getStatus() != ItemStatus.AVAILABLE) {
            log.warn("物品不可租，物品ID: {}, 状态: {}", request.getItemId(), item.getStatus());
            throw new BusinessException(ErrorCode.ITEM_NOT_AVAILABLE);
        }
        if (item.getOwnerId().equals(userId)) {
            log.warn("用户不能租借自己的物品，用户ID: {}, 物品ID: {}", userId, request.getItemId());
            throw new BusinessException(ErrorCode.CANNOT_RENT_OWN_ITEM);
        }

        // 2. 校验租借天数
        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());
        if (days < 1) {
            log.warn("租借天数无效，开始日期: {}, 结束日期: {}", request.getStartDate(), request.getEndDate());
            throw new BusinessException(ErrorCode.INVALID_RENTAL_DAYS);
        }
        if (item.getMinRentalDays() != null && days < item.getMinRentalDays()) {
            log.warn("租借天数少于最短要求，实际: {}, 要求: {}", days, item.getMinRentalDays());
            throw new BusinessException(ErrorCode.RENTAL_DAYS_TOO_SHORT);
        }
        if (item.getMaxRentalDays() != null && days > item.getMaxRentalDays()) {
            log.warn("租借天数超过最长限制，实际: {}, 限制: {}", days, item.getMaxRentalDays());
            throw new BusinessException(ErrorCode.RENTAL_DAYS_TOO_LONG);
        }

        // 3. 创建订单
        Order order = new Order();
        String orderNo = orderNoGenerator.generate();
        order.setOrderNo(orderNo);
        order.setItemId(item.getId());
        order.setRenterId(userId);
        order.setOwnerId(item.getOwnerId());
        order.setStatus(OrderStatus.PENDING_CONFIRMATION);
        order.setRentalType(item.getRentalType());
        order.setUnitPrice(item.getPricePerUnit());
        order.setDepositAmount(item.getDeposit());
        order.setRentalDays((int) days);
        BigDecimal totalAmount = calculateRentalAmount(item.getRentalType(), item.getPricePerUnit(), (int) days);
        order.setTotalAmount(totalAmount);
        order.setStartDate(request.getStartDate());
        order.setEndDate(request.getEndDate());
        order.setUpdateTime(LocalDateTime.now());
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);
        log.info("订单创建成功，订单号: {}, 订单ID: {}", orderNo, order.getId());

        // 4. 发送通知给物主（可选）
        messageService.sendSystemMessage(order.getOwnerId(),
                "您有新的租借订单，请及时确认", order.getId());
        log.info("发送通知给物主，物主ID: {}", order.getOwnerId());

        return getOrderDetail(order.getId(), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponse confirmOrder(Long userId, Long orderId) {
        log.info("物主确认订单，用户ID: {}, 订单ID: {}", userId, orderId);
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            log.warn("订单不存在，订单ID: {}", orderId);
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        // 只有物主可以确认
        if (!order.getOwnerId().equals(userId)) {
            log.warn("非物主尝试确认订单，用户ID: {}, 物主ID: {}", userId, order.getOwnerId());
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.PENDING_CONFIRMATION) {
            log.warn("订单状态无效，订单ID: {}, 当前状态: {}", orderId, order.getStatus());
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        // 检查物品是否仍可租
        Item item = itemMapper.selectById(order.getItemId());
        if (item == null || item.getStatus() != ItemStatus.AVAILABLE) {
            // 物品已被租走，订单自动取消
            order.setStatus(OrderStatus.CANCELLED);
            order.setCancelReason("物品已不可租");
            order.setCancelTime(LocalDateTime.now());
            orderMapper.updateById(order);
            log.warn("物品不可租，订单自动取消，订单ID: {}, 物品ID: {}", orderId, order.getItemId());
            throw new BusinessException(ErrorCode.ITEM_NOT_AVAILABLE);
        }

        // 冻结租借方押金
        try {
            log.info("冻结租借方押金，租借方ID: {}, 金额: {}", order.getRenterId(), order.getDepositAmount());
            String transactionNo = userAccountService.freezeDeposit(order.getRenterId(), order.getDepositAmount(), orderId);
            // 记录支付记录
            OrderPayment payment = new OrderPayment();
            payment.setOrderId(orderId);
            payment.setPaymentType(PaymentType.DEPOSIT_FREEZE);
            payment.setAmount(order.getDepositAmount());
            payment.setPayerId(order.getRenterId());
            payment.setPayeeId(null);
            payment.setTransactionNo(transactionNo);
            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            payment.setNotes("押金冻结");
            orderPaymentMapper.insert(payment);
            log.info("押金冻结成功，交易号: {}", transactionNo);
        } catch (Exception e) {
            log.error("押金冻结失败，订单ID: {}", orderId, e);
            throw new BusinessException(ErrorCode.DEPOSIT_FREEZE_FAILED);
        }

        // 更新订单状态
        order.setStatus(OrderStatus.CONFIRMED);
        orderMapper.updateById(order);
        log.info("订单状态更新为已确认，订单ID: {}", orderId);

        // 更新物品状态为租借中
        item.setStatus(ItemStatus.RENTING);
        itemMapper.updateById(item);
        log.info("物品状态更新为租借中，物品ID: {}", item.getId());

        // 发送通知
        messageService.sendSystemMessage(order.getRenterId(),
                "物主已确认订单，押金已冻结，请按时取货", orderId);
        log.info("发送通知给租借方，租借方ID: {}", order.getRenterId());

        return getOrderDetail(orderId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponse renterConfirmPickup(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getRenterId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        order.setStatus(OrderStatus.IN_PROGRESS);
        order.setRenterConfirmTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 发送通知
        messageService.sendSystemMessage(order.getOwnerId(),
                "租借方已确认取货，租借开始", orderId);

        return getOrderDetail(orderId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponse ownerConfirmReturn(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getOwnerId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (order.getStatus() != OrderStatus.IN_PROGRESS && order.getStatus() != OrderStatus.AWAITING_RETURN) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        // 计算实际租借天数
        LocalDate now = LocalDate.now();
        LocalDate actualEnd = now;
        long actualDays = ChronoUnit.DAYS.between(order.getStartDate(), actualEnd);
        if (actualDays < 1) {
            actualDays = 1;
        }

        BigDecimal actualTotalAmount = calculateRentalAmount(order.getRentalType(), order.getUnitPrice(), (int) actualDays);
        boolean isLate = actualDays > order.getRentalDays();

        // 更新订单
        order.setActualReturnDate(actualEnd);
        order.setOwnerConfirmTime(LocalDateTime.now());

        // 1. 解冻押金
        userAccountService.unfreezeDeposit(order.getRenterId(), order.getDepositAmount(), orderId);
        OrderPayment unfreezePayment = new OrderPayment();
        unfreezePayment.setOrderId(orderId);
        unfreezePayment.setPaymentType(PaymentType.DEPOSIT_RELEASE);
        unfreezePayment.setAmount(order.getDepositAmount());
        unfreezePayment.setPayerId(order.getRenterId());
        unfreezePayment.setPayeeId(order.getRenterId());
        unfreezePayment.setPaymentStatus(PaymentStatus.SUCCESS);
        unfreezePayment.setNotes("押金解冻");
        orderPaymentMapper.insert(unfreezePayment);

        // 2. 支付租金
        userAccountService.transferRental(order.getRenterId(), order.getOwnerId(), actualTotalAmount, orderId);
        OrderPayment rentalPayment = new OrderPayment();
        rentalPayment.setOrderId(orderId);
        rentalPayment.setPaymentType(PaymentType.RENTAL_PAYMENT);
        rentalPayment.setAmount(actualTotalAmount);
        rentalPayment.setPayerId(order.getRenterId());
        rentalPayment.setPayeeId(order.getOwnerId());
        rentalPayment.setPaymentStatus(PaymentStatus.SUCCESS);
        rentalPayment.setNotes("租金支付");
        orderPaymentMapper.insert(rentalPayment);

        order.setStatus(OrderStatus.COMPLETED);
        orderMapper.updateById(order);

        // 更新物品状态为可租
        Item item = itemMapper.selectById(order.getItemId());
        if (item != null) {
            item.setStatus(ItemStatus.AVAILABLE);
            itemMapper.updateById(item);
        }

        // 更新信用分
        creditService.updateCreditAfterOrder(order, isLate);

        // 发送通知
        messageService.sendSystemMessage(order.getRenterId(),
                "订单已完成，感谢您的使用", orderId);

        return getOrderDetail(orderId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResponse cancelOrder(Long userId, Long orderId, OrderCancelRequest request) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        boolean isRenter = order.getRenterId().equals(userId);
        boolean isOwner = order.getOwnerId().equals(userId);
        if (!isRenter && !isOwner) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        OrderStatus status = order.getStatus();
        if (status == OrderStatus.PENDING_CONFIRMATION) {
            // 直接取消，无需处理押金
            order.setStatus(OrderStatus.CANCELLED);
            order.setCancelReason(request.getReason());
            order.setCancelTime(LocalDateTime.now());
            orderMapper.updateById(order);
        } else if (status == OrderStatus.CONFIRMED) {
            // 已确认，需要解冻押金
            userAccountService.unfreezeDeposit(order.getRenterId(), order.getDepositAmount(), orderId);
            OrderPayment unfreezePayment = new OrderPayment();
            unfreezePayment.setOrderId(orderId);
            unfreezePayment.setPaymentType(PaymentType.DEPOSIT_RELEASE);
            unfreezePayment.setAmount(order.getDepositAmount());
            unfreezePayment.setPayerId(order.getRenterId());
            unfreezePayment.setPayeeId(order.getRenterId());
            unfreezePayment.setPaymentStatus(PaymentStatus.SUCCESS);
            unfreezePayment.setNotes("订单取消，押金解冻");
            orderPaymentMapper.insert(unfreezePayment);

            // 更新物品状态为可租
            Item item = itemMapper.selectById(order.getItemId());
            if (item != null && item.getStatus() == ItemStatus.RENTING) {
                item.setStatus(ItemStatus.AVAILABLE);
                itemMapper.updateById(item);
            }

            order.setStatus(OrderStatus.CANCELLED);
            order.setCancelReason(request.getReason());
            order.setCancelTime(LocalDateTime.now());
            orderMapper.updateById(order);
        } else {
            throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
        }

        // 发送通知给另一方
        Long notifyUserId = isRenter ? order.getOwnerId() : order.getRenterId();
        messageService.sendSystemMessage(notifyUserId,
                "订单已取消，原因：" + request.getReason(), orderId);

        return getOrderDetail(orderId, userId);
    }

    @Override
    public OrderDetailResponse getOrderDetail(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        // 权限：只有参与方和管理员可查看
        boolean isAdmin = userService.isAdmin(userId);
        if (!order.getRenterId().equals(userId) && !order.getOwnerId().equals(userId) && !isAdmin) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 获取物品详情
        ItemDetailResponse itemDetail = itemService.getItemDetail(order.getItemId(), userId);

        // 获取用户信息
        UserSimpleResponse renter = userService.getUserSimple(order.getRenterId());
        UserSimpleResponse owner = userService.getUserSimple(order.getOwnerId());

        // 获取支付记录
        List<OrderPayment> payments = orderPaymentMapper.selectList(
                new LambdaQueryWrapper<OrderPayment>().eq(OrderPayment::getOrderId, orderId));
        List<OrderPaymentResponse> paymentResponses = payments.stream()
                .map(this::convertToPaymentResponse)
                .collect(Collectors.toList());

        return OrderDetailResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .item(itemDetail)
                .renter(renter)
                .owner(owner)
                .status(order.getStatus())
                .rentalType(order.getRentalType())
                .unitPrice(order.getUnitPrice())
                .depositAmount(order.getDepositAmount())
                .rentalDays(order.getRentalDays())
                .totalAmount(order.getTotalAmount())
                .startDate(order.getStartDate())
                .endDate(order.getEndDate())
                .actualReturnDate(order.getActualReturnDate())
                .renterConfirmTime(order.getRenterConfirmTime())
                .ownerConfirmTime(order.getOwnerConfirmTime())
                .cancelReason(order.getCancelReason())
                .cancelTime(order.getCancelTime())
                .createTime(order.getCreateTime())
                .updateTime(order.getUpdateTime())
                .payments(paymentResponses)
                .build();
    }

    @Override
    public Page<OrderSimpleResponse> getUserOrders(Long userId, String role, OrderStatus status, Integer page, Integer size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if ("RENTER".equalsIgnoreCase(role)) {
            wrapper.eq(Order::getRenterId, userId);
        } else if ("OWNER".equalsIgnoreCase(role)) {
            wrapper.eq(Order::getOwnerId, userId);
        } else {
            wrapper.and(w -> w.eq(Order::getRenterId, userId).or().eq(Order::getOwnerId, userId));
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(new Page<>(page, size), wrapper);
        return convertPageToSimple(orderPage);
    }

    @Override
    public Page<OrderSimpleResponse> adminGetOrders(AdminOrderQueryRequest request) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getOrderNo())) {
            wrapper.like(Order::getOrderNo, request.getOrderNo());
        }
        if (request.getItemId() != null) {
            wrapper.eq(Order::getItemId, request.getItemId());
        }
        if (request.getRenterId() != null) {
            wrapper.eq(Order::getRenterId, request.getRenterId());
        }
        if (request.getOwnerId() != null) {
            wrapper.eq(Order::getOwnerId, request.getOwnerId());
        }
        if (request.getStatus() != null) {
            wrapper.eq(Order::getStatus, request.getStatus());
        }
        // 日期范围可扩展
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(new Page<>(request.getPage(), request.getSize()), wrapper);
        return convertPageToSimple(orderPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminResolveDispute(Long adminId, Long orderId, String resolution, Integer compensationToRenter, Integer compensationToOwner) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        // 可以将纠纷中的订单手动完成或做特殊处理
        order.setStatus(OrderStatus.COMPLETED);
        orderMapper.updateById(order);

        // 如有赔偿，需调用账户服务处理（此处简化）
        // 可记录处理日志
        log.info("管理员 {} 处理纠纷订单 {}，结果：{}", adminId, orderId, resolution);
    }

    @Override
    public OrderSimpleResponse getOrderSimple(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return null;
        }
        return convertToSimple(order);
    }

    // ========== 辅助私有方法 ==========

    private BigDecimal calculateRentalAmount(RentalType type, BigDecimal unitPrice, int days) {
        switch (type) {
            case DAILY:
                return unitPrice.multiply(BigDecimal.valueOf(days));
            case WEEKLY:
                int weeks = (int) Math.ceil(days / 7.0);
                return unitPrice.multiply(BigDecimal.valueOf(weeks));
            case MONTHLY:
                int months = (int) Math.ceil(days / 30.0);
                return unitPrice.multiply(BigDecimal.valueOf(months));
            case LONG_TERM:
                return unitPrice.multiply(BigDecimal.valueOf(days));
            default:
                return unitPrice.multiply(BigDecimal.valueOf(days));
        }
    }

    private Page<OrderSimpleResponse> convertPageToSimple(Page<Order> orderPage) {
        log.info("转换订单页面，总数: {}", orderPage.getTotal());
        List<OrderSimpleResponse> records = batchConvertToSimple(orderPage.getRecords());
        Page<OrderSimpleResponse> result = new Page<>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        result.setRecords(records);
        log.info("转换完成，返回 {} 条记录", records.size());
        return result;
    }

    @Override
    public OrderSimpleResponse convertToSimple(Order order) {
        if (order == null) {
            return null;
        }
        ItemSimpleResponse item = itemService.convertToSimple(itemMapper.selectById(order.getItemId()));
        UserSimpleResponse renter = userService.getUserSimple(order.getRenterId());
        UserSimpleResponse owner = userService.getUserSimple(order.getOwnerId());

        return OrderSimpleResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .item(item)
                .renter(renter)
                .owner(owner)
                .status(order.getStatus())
                .rentalType(order.getRentalType())
                .totalAmount(order.getTotalAmount())
                .depositAmount(order.getDepositAmount())
                .startDate(order.getStartDate())
                .endDate(order.getEndDate())
                .createTime(order.getCreateTime())
                .build();
    }

    // 批量转换订单为OrderSimpleResponse，减少数据库查询次数
    private List<OrderSimpleResponse> batchConvertToSimple(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        // 批量获取物品ID和用户ID
        List<Long> itemIds = orders.stream().map(Order::getItemId).distinct().collect(Collectors.toList());
        List<Long> userIds = orders.stream()
                .flatMap(order -> java.util.stream.Stream.of(order.getRenterId(), order.getOwnerId()))
                .distinct()
                .collect(Collectors.toList());
        
        // 批量查询物品信息
        Map<Long, ItemSimpleResponse> itemMap = new java.util.HashMap<>();
        for (Long itemId : itemIds) {
            try {
                ItemSimpleResponse item = itemService.convertToSimple(itemMapper.selectById(itemId));
                if (item != null) {
                    itemMap.put(itemId, item);
                }
            } catch (Exception e) {
                log.error("获取物品信息失败，物品ID: {}", itemId, e);
            }
        }
        
        // 批量查询用户信息
        Map<Long, UserSimpleResponse> userMap = new java.util.HashMap<>();
        for (Long userId : userIds) {
            try {
                UserSimpleResponse user = userService.getUserSimple(userId);
                if (user != null) {
                    userMap.put(userId, user);
                }
            } catch (Exception e) {
                log.error("获取用户信息失败，用户ID: {}", userId, e);
            }
        }
        
        // 构建响应
        return orders.stream().map(order -> {
            ItemSimpleResponse item = itemMap.get(order.getItemId());
            UserSimpleResponse renter = userMap.get(order.getRenterId());
            UserSimpleResponse owner = userMap.get(order.getOwnerId());
            
            return OrderSimpleResponse.builder()
                    .id(order.getId())
                    .orderNo(order.getOrderNo())
                    .item(item)
                    .renter(renter)
                    .owner(owner)
                    .status(order.getStatus())
                    .rentalType(order.getRentalType())
                    .totalAmount(order.getTotalAmount())
                    .depositAmount(order.getDepositAmount())
                    .startDate(order.getStartDate())
                    .endDate(order.getEndDate())
                    .createTime(order.getCreateTime())
                    .build();
        }).collect(Collectors.toList());
    }

    private OrderPaymentResponse convertToPaymentResponse(OrderPayment payment) {
        return OrderPaymentResponse.builder()
                .id(payment.getId())
                .paymentType(payment.getPaymentType())
                .amount(payment.getAmount())
                .payerId(payment.getPayerId())
                .payeeId(payment.getPayeeId())
                .paymentStatus(payment.getPaymentStatus())
                .notes(payment.getNotes())
                .createTime(payment.getCreateTime())
                .completeTime(payment.getCompleteTime())
                .build();
    }
}
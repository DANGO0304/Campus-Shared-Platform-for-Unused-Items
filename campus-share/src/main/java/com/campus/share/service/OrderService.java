package com.campus.share.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.OrderStatus;
import com.campus.share.dto.admin.request.AdminOrderQueryRequest;
import com.campus.share.dto.request.OrderCancelRequest;
import com.campus.share.dto.request.OrderCreateRequest;
import com.campus.share.dto.response.OrderDetailResponse;
import com.campus.share.dto.response.OrderSimpleResponse;
import com.campus.share.entity.Order;

public interface OrderService {
    OrderDetailResponse createOrder(Long userId, OrderCreateRequest request);
    OrderDetailResponse confirmOrder(Long userId, Long orderId);
    OrderDetailResponse renterConfirmPickup(Long userId, Long orderId);  // 租借方确认取货
    OrderDetailResponse ownerConfirmReturn(Long userId, Long orderId);   // 物主确认归还
    OrderDetailResponse cancelOrder(Long userId, Long orderId, OrderCancelRequest request);
    OrderDetailResponse getOrderDetail(Long orderId, Long userId);
    Page<OrderSimpleResponse> getUserOrders(Long userId, String role, OrderStatus status, Integer page, Integer size);
    // 管理员获取订单列表
    Page<OrderSimpleResponse> adminGetOrders(AdminOrderQueryRequest request);
    // 管理员介入纠纷订单
    void adminResolveDispute(Long adminId, Long orderId, String resolution, Integer compensationToRenter, Integer compensationToOwner);
    OrderSimpleResponse getOrderSimple(Long orderId);

    OrderSimpleResponse convertToSimple(Order order);
}
package com.campus.share.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.OrderStatus;
import com.campus.share.dto.request.OrderCancelRequest;
import com.campus.share.dto.request.OrderCreateRequest;
import com.campus.share.dto.response.OrderDetailResponse;
import com.campus.share.dto.response.OrderSimpleResponse;
import com.campus.share.service.OrderService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "租借订单相关接口")
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "创建订单（发起租借）")
    public OrderDetailResponse createOrder(@Valid @RequestBody OrderCreateRequest request) {
        Long userId = userService.getCurrentUser().getId();
        return orderService.createOrder(userId, request);
    }

    @PutMapping("/{orderId}/confirm")
    @Operation(summary = "物主确认订单（同时冻结押金）")
    public OrderDetailResponse confirmOrder(@PathVariable Long orderId) {
        Long userId = userService.getCurrentUser().getId();
        return orderService.confirmOrder(userId, orderId);
    }

    @PutMapping("/{orderId}/pickup")
    @Operation(summary = "租借方确认取货（开始租借）")
    public OrderDetailResponse renterConfirmPickup(@PathVariable Long orderId) {
        Long userId = userService.getCurrentUser().getId();
        return orderService.renterConfirmPickup(userId, orderId);
    }

    @PutMapping("/{orderId}/return")
    @Operation(summary = "物主确认归还（结束租借，处理押金和租金）")
    public OrderDetailResponse ownerConfirmReturn(@PathVariable Long orderId) {
        Long userId = userService.getCurrentUser().getId();
        return orderService.ownerConfirmReturn(userId, orderId);
    }

    @PutMapping("/{orderId}/cancel")
    @Operation(summary = "取消订单")
    public OrderDetailResponse cancelOrder(@PathVariable Long orderId,
                                           @Valid @RequestBody OrderCancelRequest request) {
        Long userId = userService.getCurrentUser().getId();
        return orderService.cancelOrder(userId, orderId, request);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "获取订单详情")
    public OrderDetailResponse getOrderDetail(@PathVariable Long orderId) {
        Long userId = userService.getCurrentUser().getId();
        return orderService.getOrderDetail(orderId, userId);
    }

    @GetMapping
    @Operation(summary = "获取当前用户的订单列表")
    public Page<OrderSimpleResponse> getUserOrders(
            @RequestParam(required = false) String role, // RENTER, OWNER, 默认全部
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUser().getId();
        return orderService.getUserOrders(userId, role, status, page, size);
    }
}
package com.campus.share.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.admin.request.AdminOrderQueryRequest;
import com.campus.share.dto.response.OrderSimpleResponse;
import com.campus.share.service.OrderService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/orders")
@RequiredArgsConstructor
@Tag(name = "管理员订单管理", description = "管理员订单管理接口")
public class AdminOrderController {
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "获取订单列表")
    public Page<OrderSimpleResponse> listOrders(@Valid AdminOrderQueryRequest request) {
        return orderService.adminGetOrders(request);
    }

    @PutMapping("/{orderId}/resolve-dispute")
    @Operation(summary = "处理纠纷订单")
    public void resolveDispute(@PathVariable Long orderId,
                               @RequestParam String resolution,
                               @RequestParam(required = false) Integer compensationToRenter,
                               @RequestParam(required = false) Integer compensationToOwner) {
        Long adminId = userService.getCurrentUser().getId();
        orderService.adminResolveDispute(adminId, orderId, resolution, compensationToRenter, compensationToOwner);
    }
}
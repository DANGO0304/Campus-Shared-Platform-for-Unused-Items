package com.campus.share.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.admin.request.AdminUserQueryRequest;
import com.campus.share.dto.admin.request.AdminUserStatusRequest;
import com.campus.share.dto.request.RealNameAuthRequest;
import com.campus.share.dto.response.RealNameAuthResponse;
import com.campus.share.dto.response.UserDetailResponse;
import com.campus.share.service.AuthService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Tag(name = "管理员用户管理", description = "管理员用户管理接口")
public class AdminUserController {
    private final UserService userService;
    private final AuthService authService;

    @GetMapping
    @Operation(summary = "获取用户列表")
    public Page<UserDetailResponse> listUsers(@Valid AdminUserQueryRequest request) {
        return userService.adminGetUsers(request);
    }

    @PutMapping("/status")
    @Operation(summary = "更新用户状态（冻结/解冻）")
    public void updateUserStatus(@RequestBody @Valid AdminUserStatusRequest request) {
        Long adminId = userService.getCurrentUser().getId();
        userService.adminUpdateUserStatus(adminId, request);
    }

    @PutMapping("/{userId}/reset-password")
    @Operation(summary = "重置用户密码")
    public void resetPassword(@PathVariable Long userId, @RequestParam String newPassword) {
        userService.adminResetPassword(userId, newPassword);
    }

    // 用户端
    @PostMapping("/auth/real-name")
    public void submitAuth(@ModelAttribute RealNameAuthRequest request) {
        Long userId = userService.getCurrentUser().getId();
        authService.submitAuth(userId, request);
    }
    // 管理员端（在 admin 包下）
    @GetMapping("/admin/real-name-auth")
    public Page<RealNameAuthResponse> listAuth(@RequestParam(required = false) Integer status,
                                               @RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "10") Integer size) {
        return authService.getAuthList(status, page, size);
    }

    @PutMapping("/admin/real-name-auth/{authId}/review")
    public void reviewAuth(@PathVariable Long authId,
                           @RequestParam Boolean pass,
                           @RequestParam(required = false) String rejectReason) {
        Long adminId = userService.getCurrentUser().getId();
        authService.reviewAuth(adminId, authId, pass, rejectReason);
    }
}
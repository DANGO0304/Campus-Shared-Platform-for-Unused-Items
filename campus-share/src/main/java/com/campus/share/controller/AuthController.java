package com.campus.share.controller;

import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.dto.request.ForgotPasswordRequest;
import com.campus.share.dto.request.LoginRequest;
import com.campus.share.dto.request.RealNameAuthRequest;
import com.campus.share.dto.request.RegisterRequest;
import com.campus.share.dto.response.AuthResponse;
import com.campus.share.dto.response.RealNameAuthResponse;
import com.campus.share.dto.response.UserDetailResponse;
import com.campus.share.entity.User;
import com.campus.share.service.RealNameAuthService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "认证授权", description = "用户注册、登录等认证接口")
public class AuthController {
    private final UserService userService;
    private final RealNameAuthService realNameAuthService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "用户注册")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息")
    public UserDetailResponse getCurrentUser() {
        Long currentUserId = userService.getCurrentUser().getId();
        return userService.getUserDetail(currentUserId);
    }

    @PostMapping("/forgot-password")
    public void forgotPassword(@RequestBody ForgotPasswordRequest request) {
        // 验证手机号/邮箱验证码（需集成短信服务，这里简化）
        User user = userService.getUserByStudentId(request.getStudentId());
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        userService.updateUser(user);
        // 发送短信通知新密码（略）
    }

    @PostMapping("/real-name")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "提交实名认证")
    public void submitRealNameAuth(@Valid @ModelAttribute RealNameAuthRequest request) {
        Long currentUserId = userService.getCurrentUser().getId();
        realNameAuthService.submitAuth(currentUserId, request);
    }

    @GetMapping("/real-name/status")
    @Operation(summary = "获取当前认证信息")
    public RealNameAuthResponse getRealNameStatus() {
        Long currentUserId = userService.getCurrentUser().getId();
        return realNameAuthService.getUserAuthStatus(currentUserId);
    }
}
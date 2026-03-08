package com.campus.share.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.dto.request.ChangePasswordRequest;
import com.campus.share.dto.request.ForgotPasswordRequest;
import com.campus.share.dto.request.UpdateProfileRequest;
import com.campus.share.dto.response.UserDetailResponse;
import com.campus.share.entity.User;
import com.campus.share.mapper.UserMapper;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户信息管理接口")
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/{userId}")
    @Operation(summary = "获取用户详情")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public UserDetailResponse getUserDetail(@PathVariable Long userId) {
        return userService.getUserDetail(userId);
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户详情")
    public UserDetailResponse getCurrentUserDetail() {
        Long userId = userService.getCurrentUser().getId();
        return userService.getUserDetail(userId);
    }

//    @PutMapping("/me")
//    public UserDetailResponse updateProfile(@RequestBody UpdateProfileRequest request) {
//        Long userId = userService.getCurrentUser().getId();
//        return userService.updateProfile(userId, request);
//    }

//    @PutMapping("/me", consumes = "multipart/form-data")
    @PutMapping("/me")
    public UserDetailResponse updateProfile(
            @RequestPart("nickname") String nickname,
            @RequestPart("phone") String phone,
            @RequestPart("email") String email,
            @RequestPart(value = "avatar", required = false) org.springframework.web.multipart.MultipartFile avatar) {
        Long userId = userService.getCurrentUser().getId();
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setNickname(nickname);
        request.setPhone(phone);
        request.setEmail(email);
        request.setAvatar(avatar);
        return userService.updateProfile(userId, request);
    }

    @PutMapping("/me/password")
    public void changePassword(@RequestBody ChangePasswordRequest request) {
        Long userId = userService.getCurrentUser().getId();
        userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
    }

    @PostMapping("/forgot-password")
    public void forgotPassword(@RequestBody ForgotPasswordRequest request) {
        // 验证手机号/邮箱验证码（需集成短信服务，这里简化）
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getStudentId, request.getStudentId()));
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        // 重置密码为随机密码或直接设置
        String newPassword = generateRandomPassword();
        user.setPasswordHash(newPassword);
        userMapper.updateById(user);
        // 发送短信通知新密码（略）
    }

    @GetMapping("/{userId}/credit")
    @Operation(summary = "获取用户信用分信息")
    public com.campus.share.entity.UserCredit getUserCredit(@PathVariable Long userId) {
        com.campus.share.entity.UserCredit credit = userService.getUserDetail(userId).getCreditScore();
        if (credit == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return credit;
    }

    private String generateRandomPassword() {
        return "000000";
    }
}
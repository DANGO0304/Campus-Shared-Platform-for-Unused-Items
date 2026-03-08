package com.campus.share.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.admin.request.AdminUserQueryRequest;
import com.campus.share.dto.admin.request.AdminUserStatusRequest;
import com.campus.share.dto.request.LoginRequest;
import com.campus.share.dto.request.RegisterRequest;
import com.campus.share.dto.request.UpdateProfileRequest;
import com.campus.share.dto.response.AuthResponse;
import com.campus.share.dto.response.UserDetailResponse;
import com.campus.share.dto.response.UserSimpleResponse;
import com.campus.share.entity.User;

public interface UserService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    UserDetailResponse getUserDetail(Long userId);
    User getCurrentUser();
    User getUserByStudentId(String studentId);
    void updateUser(User user);

    Page<UserDetailResponse> adminGetUsers(AdminUserQueryRequest request);
    void adminUpdateUserStatus(Long adminId, AdminUserStatusRequest request);
    void adminResetPassword(Long userId, String newPassword); // 重置密码

    UserSimpleResponse getUserSimple(Long userId);
    boolean isAdmin(Long userId);

    UserDetailResponse updateProfile(Long userId, UpdateProfileRequest request);
    void changePassword(Long userId, String oldPassword, String newPassword);
}
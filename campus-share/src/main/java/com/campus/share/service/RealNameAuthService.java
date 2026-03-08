package com.campus.share.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.request.RealNameAuthRequest;
import com.campus.share.dto.response.RealNameAuthResponse;

public interface RealNameAuthService {
    /**
     * 用户提交实名认证
     */
    void submitAuth(Long userId, RealNameAuthRequest request);

    /**
     * 管理员获取认证列表
     */
    Page<RealNameAuthResponse> getAuthList(Integer status, Integer page, Integer size);

    /**
     * 管理员审核认证
     */
    void reviewAuth(Long adminId, Long authId, Boolean pass, String rejectReason);

    /**
     * 获取用户的认证状态
     */
    RealNameAuthResponse getUserAuthStatus(Long userId);
}
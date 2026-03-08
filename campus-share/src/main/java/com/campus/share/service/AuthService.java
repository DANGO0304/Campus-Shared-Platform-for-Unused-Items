package com.campus.share.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.request.RealNameAuthRequest;
import com.campus.share.dto.response.RealNameAuthResponse;

public interface AuthService {
    void submitAuth(Long userId, RealNameAuthRequest request);

    Page<RealNameAuthResponse> getAuthList(Integer status, Integer page, Integer size);

    void reviewAuth(Long adminId, Long authId, Boolean pass, String rejectReason);
}

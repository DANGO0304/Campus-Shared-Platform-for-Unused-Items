package com.campus.share.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.request.ComplaintCreateRequest;
import com.campus.share.dto.response.ComplaintResponse;
import com.campus.share.service.ComplaintService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
@Tag(name = "投诉管理", description = "用户投诉相关接口")
public class ComplaintController {
    private final ComplaintService complaintService;
    private final UserService userService;

    @PostMapping
    @Operation(summary = "创建投诉")
    public void createComplaint(@Valid @RequestBody ComplaintCreateRequest request) {
        Long userId = userService.getCurrentUser().getId();
        complaintService.createComplaint(userId, request);
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的投诉列表")
    public Page<ComplaintResponse> getMyComplaints(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUser().getId();
        return complaintService.getMyComplaints(userId, page, size);
    }

    @GetMapping("/{complaintId}")
    @Operation(summary = "获取投诉详情")
    public ComplaintResponse getComplaintDetail(@PathVariable Long complaintId) {
        Long userId = userService.getCurrentUser().getId();
        return complaintService.getComplaintDetail(complaintId, userId);
    }
}

package com.campus.share.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.admin.request.AdminComplaintHandleRequest;
import com.campus.share.dto.admin.request.AdminComplaintQueryRequest;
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
@RequestMapping("/api/v1/admin/complaints")
@RequiredArgsConstructor
@Tag(name = "管理员举报管理", description = "管理员处理举报的接口")
public class AdminComplaintController {
    private final ComplaintService complaintService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "获取举报列表")
    public Page<ComplaintResponse> listComplaints(@Valid AdminComplaintQueryRequest request) {
        return complaintService.adminGetComplaints(request);
    }

    @PutMapping("/handle")
    @Operation(summary = "处理举报")
    public void handleComplaint(@RequestBody @Valid AdminComplaintHandleRequest request) {
        Long adminId = userService.getCurrentUser().getId();
        complaintService.adminHandleComplaint(adminId, request);
    }

    @PostMapping("/complaints")
    public void createComplaint(@ModelAttribute ComplaintCreateRequest request) {
        Long userId = userService.getCurrentUser().getId();
        complaintService.createComplaint(userId, request);
    }

    @GetMapping("/complaints/my")
    public Page<ComplaintResponse> getMyComplaints(@ModelAttribute AdminComplaintQueryRequest request) {
        return complaintService.getMyComplaints(request);
    }
}
package com.campus.share.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.admin.request.AdminComplaintHandleRequest;
import com.campus.share.dto.admin.request.AdminComplaintQueryRequest;
import com.campus.share.dto.request.ComplaintCreateRequest;
import com.campus.share.dto.response.ComplaintResponse;

public interface ComplaintService {
    Page<ComplaintResponse> adminGetComplaints(AdminComplaintQueryRequest request);
    void adminHandleComplaint(Long adminId, AdminComplaintHandleRequest request);
    void createComplaint(Long userId, ComplaintCreateRequest request);

    Page<ComplaintResponse> getMyComplaints(AdminComplaintQueryRequest request);
    Page<ComplaintResponse> getMyComplaints(Long userId, Integer page, Integer size);
    ComplaintResponse getComplaintDetail(Long complaintId, Long userId);
}
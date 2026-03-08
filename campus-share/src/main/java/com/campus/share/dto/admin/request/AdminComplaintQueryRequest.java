package com.campus.share.dto.admin.request;

import com.campus.share.common.enums.ComplaintStatus;
import com.campus.share.common.enums.ComplaintType;
import lombok.Data;

@Data
public class AdminComplaintQueryRequest {
    private ComplaintStatus status;
    private ComplaintType complaintType;
    private Long reporterId;
    private Long reportedUserId;
    private Integer page = 1;
    private Integer size = 10;
}
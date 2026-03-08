package com.campus.share.dto.admin.request;

import com.campus.share.common.enums.ItemStatus;
import lombok.Data;

@Data
public class AdminItemQueryRequest {
    private String keyword;
    private Long categoryId;
    private ItemStatus status;
    private Boolean isVerified;
    private Long ownerId;
    private Integer page = 1;
    private Integer size = 10;
}
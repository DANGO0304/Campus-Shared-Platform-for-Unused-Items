package com.campus.share.dto.response;

import com.campus.share.common.enums.ComplaintStatus;
import com.campus.share.common.enums.ComplaintType;
import com.campus.share.common.enums.PunishmentType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ComplaintResponse {
    private Long id;
    private UserSimpleResponse reporter;
    private UserSimpleResponse reportedUser;
    private OrderSimpleResponse relatedOrder;
    private ComplaintType complaintType;
    private String description;
    private List<String> evidenceUrls;  // 图片URL列表
    private ComplaintStatus status;
    private UserSimpleResponse handler;
    private String handlingResult;
    private PunishmentType punishmentType;
    private String punishmentDetails;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
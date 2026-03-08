package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.campus.share.common.enums.ComplaintStatus;
import com.campus.share.common.enums.ComplaintType;
import com.campus.share.common.enums.PunishmentType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("complaint")
public class Complaint {
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 举报人ID
     */
    private Long reporterId;

    /**
     * 被举报人ID
     */
    private Long reportedUserId;

    /**
     * 关联订单ID（可选）
     */
    private Long relatedOrderId;

    /**
     * 举报类型
     */
    private ComplaintType complaintType;

    /**
     * 举报描述
     */
    private String description;

    /**
     * 证据图片URL（JSON数组存储）
     */
    private String evidenceUrls;

    /**
     * 处理状态
     */
    private ComplaintStatus status;

    /**
     * 处理人ID（管理员）
     */
    private Long handledBy;

    /**
     * 处理结果描述
     */
    private String handlingResult;

    /**
     * 处罚类型
     */
    private PunishmentType punishmentType;

    /**
     * 处罚详情（如扣除分数、冻结天数等，JSON存储）
     */
    private String punishmentDetails;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
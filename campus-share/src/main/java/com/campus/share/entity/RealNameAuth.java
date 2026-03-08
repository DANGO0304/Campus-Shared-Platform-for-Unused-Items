package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("real_name_auth")
public class RealNameAuth {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String realName;
    private String idCardNumber;          // 身份证号
    private String idCardFrontUrl;         // 身份证正面
    private String idCardBackUrl;          // 身份证反面
    private String studentCardUrl;         // 学生证
    private Integer status;                // 0-待审核 1-通过 2-拒绝
    private String rejectReason;
    private Long handledBy;                 // 审核管理员ID
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
package com.campus.share.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实名认证响应DTO
 */
@Data
@Builder
public class RealNameAuthResponse {
    /**
     * 认证记录ID
     */
    private Long id;

    /**
     * 用户信息
     */
    private UserSimpleResponse user;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 身份证号
     */
    private String idCardNumber;

    /**
     * 身份证正面图片URL
     */
    private String idCardFrontUrl;

    /**
     * 身份证反面图片URL
     */
    private String idCardBackUrl;

    /**
     * 学生证图片URL
     */
    private String studentCardUrl;

    /**
     * 状态：0-待审核，1-通过，2-拒绝
     */
    private Integer status;

    /**
     * 拒绝原因（仅当status=2时有效）
     */
    private String rejectReason;

    /**
     * 处理人信息（仅当已处理时）
     */
    private UserSimpleResponse handler;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
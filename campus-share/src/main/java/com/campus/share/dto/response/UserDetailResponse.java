package com.campus.share.dto.response;

import com.campus.share.entity.UserCredit;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "用户详情响应")
public class UserDetailResponse {
    private Long id;
    private String username;
    private String studentId;
    private String nickname;
    private String realName;
    private String avatarUrl;
    private String phone;
    private String email;
    private String college;
    private String major;
    private String grade;
    private UserCredit creditScore;
    private BigDecimal accountBalance;
    private Boolean isRealNameVerified;
    private String status;
    private LocalDateTime createTime;
}
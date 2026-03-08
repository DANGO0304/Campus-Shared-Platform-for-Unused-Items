package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    @JsonIgnore
    private String passwordHash;

    private String studentId;

    private String realName;

    private String nickname;

    private String avatarUrl;

    private String phone;

    private String email;

    private String college;

    private String major;

    private String grade;

    private Integer role; // 1-普通用户，2-管理员

    private Integer status; // 1-正常，2-冻结，3-注销

    private Boolean isRealNameVerified;

    private LocalDateTime lastLoginTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @JsonIgnore
    private Integer deleted;
}
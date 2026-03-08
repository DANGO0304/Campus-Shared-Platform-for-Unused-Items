package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("category")
public class Category {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Long parentId;

    private String iconUrl;

    private Integer sortOrder;

    private String description;

    private Integer status; // 1-启用，0-停用

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
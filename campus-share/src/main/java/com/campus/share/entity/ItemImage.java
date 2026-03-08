package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("item_image")
public class ItemImage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long itemId;

    private String imageUrl;

    private String thumbnailUrl;

    private Boolean isMain;

    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime uploadTime;
}
package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.campus.share.common.enums.CampusArea;
import com.campus.share.common.enums.ConditionLevel;
import com.campus.share.common.enums.ItemStatus;
import com.campus.share.common.enums.RentalType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("item")
public class Item {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long ownerId;

    private Long categoryId;

    private String title;

    private String description;

    private RentalType rentalType;

    private BigDecimal pricePerUnit;

    private BigDecimal deposit;

    private Integer minRentalDays;

    private Integer maxRentalDays;

    private String location;

    private CampusArea campusArea;

    private ItemStatus status;

    private Integer viewCount;

    private Integer favoriteCount;

    private ConditionLevel conditionLevel;

    private Boolean isVerified;

    private String verificationNotes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
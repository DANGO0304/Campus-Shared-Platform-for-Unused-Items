package com.campus.share.dto.response;

import com.campus.share.common.enums.CampusArea;
import com.campus.share.common.enums.ConditionLevel;
import com.campus.share.common.enums.ItemStatus;
import com.campus.share.common.enums.RentalType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "物品详细信息")
public class ItemDetailResponse {
    private Long id;
    private String title;
    private String description;
    private CategoryResponse category;
    private RentalType rentalType;
    private BigDecimal pricePerUnit;
    private BigDecimal deposit;
    private Integer minRentalDays;
    private Integer maxRentalDays;
    private String location;
    private CampusArea campusArea;
    private ConditionLevel conditionLevel;
    private ItemStatus status;
    private Integer viewCount;
    private Integer favoriteCount;
    private Boolean isVerified;
    private List<String> images; // 图片URL列表
    private UserSimpleResponse owner;
    private Boolean isFavorited; // 当前用户是否已收藏
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
package com.campus.share.dto.response;

import com.campus.share.common.enums.CampusArea;
import com.campus.share.common.enums.ItemStatus;
import com.campus.share.common.enums.RentalType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "物品简要信息")
public class ItemSimpleResponse {
    private Long id;
    private String title;
    private String mainImage; // 主图URL
    private BigDecimal pricePerUnit;
    private BigDecimal deposit;
    private RentalType rentalType;
    private String location;
    private CampusArea campusArea;
    private Integer viewCount;
    private Integer favoriteCount;
    private UserSimpleResponse owner;
    private ItemStatus status;
    private LocalDateTime createTime;
}
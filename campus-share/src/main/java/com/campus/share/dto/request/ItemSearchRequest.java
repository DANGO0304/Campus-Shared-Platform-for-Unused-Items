package com.campus.share.dto.request;

import com.campus.share.common.enums.CampusArea;
import com.campus.share.common.enums.RentalType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物品搜索参数")
public class ItemSearchRequest {
    @Schema(description = "关键词")
    private String keyword;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "校区")
    private CampusArea campusArea;

    @Schema(description = "租借类型")
    private RentalType rentalType;

    @Schema(description = "最低价格")
    private BigDecimal minPrice;

    @Schema(description = "最高价格")
    private BigDecimal maxPrice;

    @Schema(description = "排序方式：PRICE_ASC, PRICE_DESC, CREATED_DESC, VIEWS_DESC", example = "CREATED_DESC")
    private String sortBy;

    @Schema(description = "页码", defaultValue = "1")
    private Integer page = 1;

    @Schema(description = "每页数量", defaultValue = "10")
    private Integer size = 10;
}
package com.campus.share.dto.request;

import com.campus.share.common.enums.CampusArea;
import com.campus.share.common.enums.ConditionLevel;
import com.campus.share.common.enums.RentalType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "更新物品请求")
public class ItemUpdateRequest {
    @Schema(description = "物品标题")
    private String title;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "详细描述")
    private String description;

    @Schema(description = "租借类型")
    private RentalType rentalType;

    @Schema(description = "单位价格")
    private BigDecimal pricePerUnit;

    @Schema(description = "押金")
    private BigDecimal deposit;

    @Schema(description = "最短租借天数")
    private Integer minRentalDays;

    @Schema(description = "最长租借天数")
    private Integer maxRentalDays;

    @Schema(description = "取货地点")
    private String location;

    @Schema(description = "校区")
    private CampusArea campusArea;

    @Schema(description = "成色")
    private ConditionLevel conditionLevel;

    @Schema(description = "新增的图片（可选）")
    private List<MultipartFile> newImages;

    @Schema(description = "要删除的图片ID列表")
    private List<Long> deleteImageIds;
}
package com.campus.share.dto.request;

import com.campus.share.common.enums.CampusArea;
import com.campus.share.common.enums.ConditionLevel;
import com.campus.share.common.enums.RentalType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "发布物品请求")
public class ItemCreateRequest {
    @NotBlank(message = "标题不能为空")
    @Schema(description = "物品标题", example = "九成新iPad Air 4")
    private String title;

    @NotNull(message = "分类不能为空")
    @Schema(description = "分类ID", example = "5")
    private Long categoryId;

    @Schema(description = "详细描述", example = "2022年购买，保护完好，配件齐全")
    private String description;

    @NotNull(message = "租借类型不能为空")
    @Schema(description = "租借类型", example = "DAILY")
    private RentalType rentalType;

    @NotNull(message = "单价不能为空")
    @Positive(message = "单价必须为正数")
    @Schema(description = "单位价格（元）", example = "15.00")
    private BigDecimal pricePerUnit;

    @NotNull(message = "押金不能为空")
    @Positive(message = "押金必须为正数")
    @Schema(description = "押金（元）", example = "500.00")
    private BigDecimal deposit;

    @Schema(description = "最短租借天数", example = "1")
    private Integer minRentalDays;

    @Schema(description = "最长租借天数", example = "30")
    private Integer maxRentalDays;

    @NotBlank(message = "取货地点不能为空")
    @Schema(description = "取货地点", example = "广东理工学院高要校区3号宿舍楼")
    private String location;

    @NotNull(message = "校区不能为空")
    @Schema(description = "校区", example = "HIGHER")
    private CampusArea campusArea;

    @NotNull(message = "成色不能为空")
    @Schema(description = "成色", example = "GOOD")
    private ConditionLevel conditionLevel;

    @Schema(description = "物品图片（最多9张）")
    private List<MultipartFile> images;
}
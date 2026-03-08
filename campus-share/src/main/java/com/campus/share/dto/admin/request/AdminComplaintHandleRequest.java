package com.campus.share.dto.admin.request;

import com.campus.share.common.enums.PunishmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "管理员处理举报请求")
public class AdminComplaintHandleRequest {
    @NotNull(message = "举报ID不能为空")
    private Long complaintId;

    @Schema(description = "处理结果描述")
    private String handlingResult;

    @Schema(description = "处罚类型")
    private PunishmentType punishmentType;

    @Schema(description = "扣除信用分（当处罚类型为DEDUCTION时）")
    private Integer deductionPoints;

    @Schema(description = "冻结天数（当处罚类型为FREEZE时）")
    private Integer freezeDays;
}
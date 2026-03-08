package com.campus.share.dto.request;

import com.campus.share.common.enums.ComplaintType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@Schema(description = "创建举报请求")
public class ComplaintCreateRequest {
    @NotNull(message = "被举报用户ID不能为空")
    @Schema(description = "被举报用户ID", example = "2")
    private Long reportedUserId;

    @Schema(description = "关联订单ID", example = "1")
    private Long relatedOrderId;

    @NotNull(message = "举报类型不能为空")
    @Schema(description = "举报类型", example = "FRAUD")
    private ComplaintType complaintType;

    @NotBlank(message = "举报描述不能为空")
    @Schema(description = "举报描述", example = "该用户收到押金后失联")
    private String description;

    @Schema(description = "证据图片（最多9张）")
    private List<MultipartFile> evidences;
}
package com.campus.share.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "实名认证提交请求")
public class RealNameAuthRequest {
    @NotBlank(message = "真实姓名不能为空")
    @Size(min = 2, max = 50, message = "真实姓名长度2-50")
    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$",
            message = "身份证号格式不正确")
    @Schema(description = "身份证号", example = "440301199001011234")
    private String idCardNumber;

    @Schema(description = "身份证正面照片")
    private MultipartFile idCardFront;

    @Schema(description = "身份证反面照片")
    private MultipartFile idCardBack;

    @Schema(description = "学生证照片")
    private MultipartFile studentCard;
}
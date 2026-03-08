package com.campus.share.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@Schema(description = "分类信息")
public class CategoryResponse {
    private Long id;
    private String name;
    private Long parentId;
    private String iconUrl;
    private Integer sortOrder;
    private String description;
    private List<CategoryResponse> children; // 子分类
}
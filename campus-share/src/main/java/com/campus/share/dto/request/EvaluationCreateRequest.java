package com.campus.share.dto.request;

import lombok.Data;

@Data
public class EvaluationCreateRequest {
    private Long orderId;
    private Integer rating;
    private String content;
}
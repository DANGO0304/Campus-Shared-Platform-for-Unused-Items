package com.campus.share.common.exception;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ErrorResponse {
    private int code;
    private String message;
    private Map<String, String> details;
    private long timestamp;
}
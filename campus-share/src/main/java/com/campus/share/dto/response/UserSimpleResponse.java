package com.campus.share.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserSimpleResponse {
    private Long id;
    private String nickname;
    private String avatarUrl;
    private String creditLevel; // 信用等级
}
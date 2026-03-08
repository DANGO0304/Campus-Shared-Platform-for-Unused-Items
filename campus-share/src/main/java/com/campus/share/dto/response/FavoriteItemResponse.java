package com.campus.share.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FavoriteItemResponse {
    private Long itemId;
    private ItemSimpleResponse item;
    private LocalDateTime favoriteTime;
}
package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("favorite")
public class Favorite {
    private Long userId;
    private Long itemId;
    private LocalDateTime createTime;
}
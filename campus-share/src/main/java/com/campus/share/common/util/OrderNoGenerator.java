package com.campus.share.common.util;

import com.campus.share.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class OrderNoGenerator {
    private final OrderMapper orderMapper;

    public String generate() {
        // 格式：YYYYMMDD + 6位序列号（基于数据库max id简单实现）
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long maxId = orderMapper.getMaxId();
        if (maxId == null) {
            maxId = 0L;
        }
        long seq = (maxId + 1) % 1000000; // 6位
        return dateStr + String.format("%06d", seq);
    }
}
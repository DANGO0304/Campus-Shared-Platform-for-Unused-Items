package com.campus.share.common.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class TransactionNoGenerator {
    private static final AtomicLong sequence = new AtomicLong(1);

    public String generate() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        long seq = sequence.getAndIncrement() % 10000;
        return "T" + dateStr + String.format("%04d", seq);
    }
}
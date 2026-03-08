package com.campus.share.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AccountDetailResponse {
    private Long userId;
    private String username;
    private boolean hasPayPassword;
    private BigDecimal availableBalance;
    private BigDecimal frozenBalance;
    private BigDecimal totalRecharge;
    private BigDecimal totalWithdraw;
}
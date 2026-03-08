package com.campus.share.dto.response;

import com.campus.share.common.enums.TransactionStatus;
import com.campus.share.common.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponse {
    private Long id;
    private String transactionNo;
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal afterBalance;
    private BigDecimal afterFrozen;
    private Long relatedOrderId;
    private Long relatedUserId;
    private TransactionStatus status;
    private String notes;
    private LocalDateTime createTime;
    private LocalDateTime completeTime;
}
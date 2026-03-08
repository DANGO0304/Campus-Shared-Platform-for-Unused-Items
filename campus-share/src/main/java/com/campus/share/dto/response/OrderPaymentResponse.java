package com.campus.share.dto.response;

import com.campus.share.common.enums.PaymentStatus;
import com.campus.share.common.enums.PaymentType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class OrderPaymentResponse {
    private Long id;
    private PaymentType paymentType;
    private BigDecimal amount;
    private Long payerId;
    private Long payeeId;
    private PaymentStatus paymentStatus;
    private String notes;
    private LocalDateTime createTime;
    private LocalDateTime completeTime;
}
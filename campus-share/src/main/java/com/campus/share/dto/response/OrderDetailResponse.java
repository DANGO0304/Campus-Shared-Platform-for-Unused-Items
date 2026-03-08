package com.campus.share.dto.response;

import com.campus.share.common.enums.OrderStatus;
import com.campus.share.common.enums.RentalType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "订单详细信息")
public class OrderDetailResponse {
    private Long id;
    private String orderNo;
    private ItemDetailResponse item;          // 物品详情（含图片等）
    private UserSimpleResponse renter;
    private UserSimpleResponse owner;
    private OrderStatus status;
    private RentalType rentalType;
    private BigDecimal unitPrice;
    private BigDecimal depositAmount;
    private Integer rentalDays;
    private BigDecimal totalAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualReturnDate;
    private LocalDateTime renterConfirmTime;
    private LocalDateTime ownerConfirmTime;
    private String cancelReason;
    private LocalDateTime cancelTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<OrderPaymentResponse> payments; // 支付记录
}
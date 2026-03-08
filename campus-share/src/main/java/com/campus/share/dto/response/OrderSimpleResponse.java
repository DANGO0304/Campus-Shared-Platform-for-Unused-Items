package com.campus.share.dto.response;

import com.campus.share.common.enums.OrderStatus;
import com.campus.share.common.enums.RentalType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "订单简要信息")
public class OrderSimpleResponse {
    private Long id;
    private String orderNo;
    private ItemSimpleResponse item;      // 物品简要信息
    private UserSimpleResponse renter;     // 租借方
    private UserSimpleResponse owner;      // 物主
    private OrderStatus status;
    private RentalType rentalType;
    private BigDecimal totalAmount;
    private BigDecimal depositAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createTime;
}
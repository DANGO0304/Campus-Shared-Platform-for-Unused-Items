package com.campus.share.dto.admin.request;

import com.campus.share.common.enums.OrderStatus;
import lombok.Data;

@Data
public class AdminOrderQueryRequest {
    private String orderNo;
    private Long itemId;
    private Long renterId;
    private Long ownerId;
    private OrderStatus status;
    private String startDate;  // 下单开始日期
    private String endDate;    // 下单结束日期
    private Integer page = 1;
    private Integer size = 10;
}
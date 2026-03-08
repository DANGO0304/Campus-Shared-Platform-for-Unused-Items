package com.campus.share.dto.admin.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class DashboardStatsResponse {
    private Long userCount;           // 用户总数
    private Long itemCount;           // 物品总数
    private Long availableItemCount;   // 可租物品数
    private Long orderCount;          // 订单总数
    private Long completedOrderCount; // 已完成订单数
    private BigDecimal totalTransactionAmount; // 总交易金额
    private Map<String, Long> orderStatusStats; // 订单状态统计
    private Map<String, Long> itemCategoryStats; // 物品分类统计
    private Map<String, Long> dailyNewUsers; // 每日新增用户
    private Map<String, Long> dailyNewItems; // 每日新增物品
    private Map<String, Long> dailyNewOrders; // 每日新增订单
    private Map<String, Long> campusAreaStats; // 校园区域物品分布
    private Map<String, Long> rentalTypeStats; // 物品租借类型分布
}
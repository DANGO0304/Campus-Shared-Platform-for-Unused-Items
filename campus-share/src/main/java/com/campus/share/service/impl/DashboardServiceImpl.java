package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.share.common.enums.ItemStatus;
import com.campus.share.common.enums.OrderStatus;
import com.campus.share.dto.admin.response.DashboardStatsResponse;
import com.campus.share.entity.Item;
import com.campus.share.entity.Order;
import com.campus.share.mapper.ItemMapper;
import com.campus.share.mapper.OrderMapper;
import com.campus.share.mapper.UserMapper;
import com.campus.share.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    private final UserMapper userMapper;
    private final ItemMapper itemMapper;
    private final OrderMapper orderMapper;

    @Override
    public DashboardStatsResponse getStats() {
        try {
            log.info("开始获取仪表盘统计数据");
            
            // 用户总数
            Long userCount = userMapper.selectCount(null);
            log.debug("用户总数: {}", userCount);

            // 物品总数
            Long itemCount = itemMapper.selectCount(null);
            Long availableItemCount = itemMapper.selectCount(new LambdaQueryWrapper<Item>()
                    .eq(Item::getStatus, ItemStatus.AVAILABLE));
            log.debug("物品总数: {}, 可借物品数: {}", itemCount, availableItemCount);

            // 订单总数
            Long orderCount = orderMapper.selectCount(null);
            Long completedOrderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .eq(Order::getStatus, OrderStatus.COMPLETED));
            log.debug("订单总数: {}, 已完成订单数: {}", orderCount, completedOrderCount);

            // 总交易金额（已完成订单的租金总额）
            // 优化：使用聚合查询减少数据库负载
            Map<String, Object> resultMap = orderMapper.selectMaps(new QueryWrapper<Order>()
                    .select("COALESCE(SUM(total_amount), 0) as total_amount")
                    .eq("status", OrderStatus.COMPLETED))
                    .stream()
                    .findFirst()
                    .orElse(new HashMap<>());
            BigDecimal totalAmount = new BigDecimal(resultMap.get("total_amount") != null ? resultMap.get("total_amount").toString() : "0");
            log.debug("总交易金额: {}", totalAmount);

            // 订单状态统计
            Map<String, Long> orderStatusStats = new HashMap<>();
            for (OrderStatus status : OrderStatus.values()) {
                Long count = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, status));
                orderStatusStats.put(status.name(), count);
            }
            log.debug("订单状态统计: {}", orderStatusStats);

            // 物品分类统计（按category_id分组）
            List<Map<String, Object>> categoryStats = itemMapper.selectMaps(new QueryWrapper<Item>()
                    .select("category_id, count(*) as count")
                    .groupBy("category_id")
                    .eq("status", ItemStatus.AVAILABLE));
            Map<String, Long> itemCategoryStats = categoryStats.stream()
                    .collect(Collectors.toMap(
                            m -> String.valueOf(m.get("category_id")),
                            m -> ((Number) m.get("count")).longValue()
                    ));
            log.debug("物品分类统计: {}", itemCategoryStats);

            // 每日新增用户（最近7天）
            Map<String, Long> dailyNewUsers = getDailyStats(userMapper, "create_time", 7);
            log.debug("每日新增用户: {}", dailyNewUsers);

            // 每日新增物品（最近7天）
            Map<String, Long> dailyNewItems = getDailyStats(itemMapper, "create_time", 7);
            log.debug("每日新增物品: {}", dailyNewItems);

            // 每日新增订单（最近7天）
            Map<String, Long> dailyNewOrders = getDailyStats(orderMapper, "create_time", 7);
            log.debug("每日新增订单: {}", dailyNewOrders);

            // 校园区域物品分布
            Map<String, Long> campusAreaStats = itemMapper.selectMaps(new QueryWrapper<Item>()
                    .select("campus_area, count(*) as count")
                    .groupBy("campus_area")
                    .eq("status", ItemStatus.AVAILABLE))
                    .stream()
                    .collect(Collectors.toMap(
                            m -> m.get("campus_area") != null ? m.get("campus_area").toString() : "未知",
                            m -> ((Number) m.get("count")).longValue()
                    ));
            log.debug("校园区域物品分布: {}", campusAreaStats);

            // 物品租借类型分布
            Map<String, Long> rentalTypeStats = itemMapper.selectMaps(new QueryWrapper<Item>()
                    .select("rental_type, count(*) as count")
                    .groupBy("rental_type")
                    .eq("status", ItemStatus.AVAILABLE))
                    .stream()
                    .collect(Collectors.toMap(
                            m -> m.get("rental_type") != null ? m.get("rental_type").toString() : "未知",
                            m -> ((Number) m.get("count")).longValue()
                    ));
            log.debug("物品租借类型分布: {}", rentalTypeStats);

            DashboardStatsResponse response = DashboardStatsResponse.builder()
                    .userCount(userCount)
                    .itemCount(itemCount)
                    .availableItemCount(availableItemCount)
                    .orderCount(orderCount)
                    .completedOrderCount(completedOrderCount)
                    .totalTransactionAmount(totalAmount)
                    .orderStatusStats(orderStatusStats)
                    .itemCategoryStats(itemCategoryStats)
                    .dailyNewUsers(dailyNewUsers)
                    .dailyNewItems(dailyNewItems)
                    .dailyNewOrders(dailyNewOrders)
                    .campusAreaStats(campusAreaStats)
                    .rentalTypeStats(rentalTypeStats)
                    .build();
            
            log.info("仪表盘统计数据获取完成");
            return response;
        } catch (Exception e) {
            log.error("获取仪表盘统计数据失败", e);
            throw new RuntimeException("获取仪表盘统计数据失败", e);
        }
    }

    // 通用方法：获取每日统计数据
    private <T> Map<String, Long> getDailyStats(com.baomidou.mybatisplus.core.mapper.BaseMapper<T> mapper, String timeField, int days) {
        try {
            Map<String, Long> result = new HashMap<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            // 生成最近n天的日期
            for (int i = days - 1; i >= 0; i--) {
                LocalDate date = LocalDate.now().minusDays(i);
                String dateStr = date.format(formatter);
                result.put(dateStr, 0L);
            }
            
            // 查询实际数据
            List<Map<String, Object>> stats = mapper.selectMaps(new QueryWrapper<T>()
                    .select("DATE(" + timeField + ") as date, count(*) as count")
                    .groupBy("DATE(" + timeField + ")")
                    .last("LIMIT " + days));
            
            // 填充实际数据
            for (Map<String, Object> stat : stats) {
                String date = stat.get("date") != null ? stat.get("date").toString() : "";
                if (!date.isEmpty() && result.containsKey(date)) {
                    result.put(date, ((Number) stat.get("count")).longValue());
                }
            }
            
            return result;
        } catch (Exception e) {
            log.error("获取每日统计数据失败", e);
            return new HashMap<>();
        }
    }
}
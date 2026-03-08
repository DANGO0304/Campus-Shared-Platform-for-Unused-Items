package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.share.common.enums.OrderStatus;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.entity.Order;
import com.campus.share.entity.OrderEvaluation;
import com.campus.share.mapper.OrderEvaluationMapper;
import com.campus.share.mapper.OrderMapper;
import com.campus.share.service.CreditService;
import com.campus.share.service.OrderEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEvaluationServiceImpl implements OrderEvaluationService {
    private final OrderEvaluationMapper evaluationMapper;
    private final OrderMapper orderMapper;
    private final CreditService creditService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createEvaluation(Long userId, Long orderId, Integer rating, String content) {
        try {
            log.info("开始创建订单评价，用户ID: {}, 订单ID: {}", userId, orderId);
            
            // 校验订单是否存在且已完成
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                log.warn("订单不存在，订单ID: {}", orderId);
                throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
            }
            if (order.getStatus() != OrderStatus.COMPLETED) {
                log.warn("订单未完成，订单ID: {}, 状态: {}", orderId, order.getStatus());
                throw new BusinessException(ErrorCode.ORDER_NOT_COMPLETED);
            }
            
            // 校验评价人必须是租借方或物主
            if (!userId.equals(order.getRenterId()) && !userId.equals(order.getOwnerId())) {
                log.warn("评价人不是订单参与者，用户ID: {}, 订单ID: {}", userId, orderId);
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
            
            // 防止重复评价
            Long count = evaluationMapper.selectCount(new LambdaQueryWrapper<OrderEvaluation>()
                    .eq(OrderEvaluation::getOrderId, orderId)
                    .eq(OrderEvaluation::getEvaluatorId, userId));
            if (count > 0) {
                log.warn("用户已评价过该订单，用户ID: {}, 订单ID: {}", userId, orderId);
                throw new BusinessException(ErrorCode.ALREADY_EVALUATED);
            }

            // 确定被评价人
            Long evaluatedId = userId.equals(order.getRenterId()) ? order.getOwnerId() : order.getRenterId();
            log.debug("被评价人ID: {}", evaluatedId);

            OrderEvaluation evaluation = new OrderEvaluation();
            evaluation.setOrderId(orderId);
            evaluation.setEvaluatorId(userId);
            evaluation.setEvaluatedId(evaluatedId);
            evaluation.setRating(rating);
            evaluation.setContent(content);
            evaluation.setCreateTime(LocalDateTime.now());
            evaluationMapper.insert(evaluation);
            log.info("订单评价创建成功，评价ID: {}", evaluation.getId());

            // 更新信用分（好评+1，中评0，差评-2）
            int delta = rating >= 4 ? 1 : (rating <= 2 ? -2 : 0);
            if (delta != 0) {
                log.info("更新被评价人信用分，用户ID: {}, 变化值: {}", evaluatedId, delta);
                creditService.updateUserCredit(evaluatedId, delta);
            }
        } catch (BusinessException e) {
            log.error("创建订单评价失败，用户ID: {}, 订单ID: {}", userId, orderId, e);
            throw e;
        } catch (Exception e) {
            log.error("创建订单评价时发生系统错误，用户ID: {}, 订单ID: {}", userId, orderId, e);
            throw new RuntimeException("创建订单评价失败", e);
        }
    }

    @Override
    public OrderEvaluation getEvaluationByOrderAndEvaluator(Long orderId, Long evaluatorId) {
        try {
            log.debug("获取订单评价，订单ID: {}, 评价人ID: {}", orderId, evaluatorId);
            return evaluationMapper.selectOne(new LambdaQueryWrapper<OrderEvaluation>()
                    .eq(OrderEvaluation::getOrderId, orderId)
                    .eq(OrderEvaluation::getEvaluatorId, evaluatorId));
        } catch (Exception e) {
            log.error("获取订单评价失败，订单ID: {}, 评价人ID: {}", orderId, evaluatorId, e);
            throw new RuntimeException("获取订单评价失败", e);
        }
    }
}

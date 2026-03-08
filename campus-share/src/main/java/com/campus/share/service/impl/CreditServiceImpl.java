package com.campus.share.service.impl;

import com.campus.share.entity.Order;
import com.campus.share.entity.UserCredit;
import com.campus.share.mapper.UserCreditMapper;
import com.campus.share.service.CreditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreditServiceImpl implements CreditService {
    private final UserCreditMapper creditMapper;

    @Override
    @Transactional
    public void updateCreditAfterOrder(Order order, boolean isLate) {
        log.info("更新订单完成后的信用分，订单ID: {}, 租借方ID: {}, 物主ID: {}, 是否逾期: {}", 
                order.getId(), order.getRenterId(), order.getOwnerId(), isLate);
        // 租借方信用分更新
        int renterDelta = isLate ? -2 : 1;
        updateUserCredit(order.getRenterId(), renterDelta);
        log.info("租借方信用分更新完成，用户ID: {}, 变化值: {}", order.getRenterId(), renterDelta);
        // 物主信用分更新（物主无逾期概念，完成订单+1）
        updateUserCredit(order.getOwnerId(), 1);
        log.info("物主信用分更新完成，用户ID: {}, 变化值: 1", order.getOwnerId());
    }

    @Override
    @Transactional
    public void handleComplaint(Long userId, boolean isValid) {
        log.info("处理投诉对信用分的影响，用户ID: {}, 投诉是否有效: {}", userId, isValid);
        // 有效投诉扣信用分
        if (isValid) {
            updateUserCredit(userId, -5);
            log.info("有效投诉处理完成，用户ID: {}, 信用分扣减: 5", userId);
        } else {
            log.info("无效投诉，不影响信用分，用户ID: {}", userId);
        }
    }

    @Override
    @Transactional
    public void updateUserCredit(Long userId, int delta) {
        log.info("更新用户信用分，用户ID: {}, 变化值: {}", userId, delta);
        UserCredit credit = creditMapper.selectById(userId);
        if (credit == null) {
            // 初始化（理论上应该存在）
            log.warn("用户信用分记录不存在，初始化信用分，用户ID: {}", userId);
            credit = new UserCredit();
            credit.setUserId(userId);
            credit.setCurrentScore(100);
            credit.setCreditLevel(calculateLevel(100));
            credit.setTotalCompletedOrders(0);
            credit.setPositiveReviews(0);
            credit.setNeutralReviews(0);
            credit.setNegativeReviews(0);
            credit.setComplaintsReceived(0);
            credit.setLateReturns(0);
            credit.setLastCalculationTime(java.time.LocalDateTime.now());
            creditMapper.insert(credit);
            log.info("用户信用分初始化完成，用户ID: {}", userId);
        } else {
            int oldScore = credit.getCurrentScore();
            int newScore = oldScore + delta;
            int finalScore = Math.max(0, Math.min(newScore, 100));
            credit.setCurrentScore(finalScore);
            credit.setCreditLevel(calculateLevel(finalScore));
            credit.setLastCalculationTime(java.time.LocalDateTime.now());
            creditMapper.updateById(credit);
            log.info("用户信用分更新完成，用户ID: {}, 旧分数: {}, 变化值: {}, 新分数: {}", 
                    userId, oldScore, delta, finalScore);
        }
    }

    private String calculateLevel(int score) {
        if (score >= 90) {
            return "EXCELLENT";
        }
        if (score >= 70) {
            return "GOOD";
        }
        if (score >= 60) {
            return "FAIR";
        }
        return "POOR";
    }
}

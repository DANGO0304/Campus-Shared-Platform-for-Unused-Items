package com.campus.share.service;

import com.campus.share.entity.OrderEvaluation;

public interface OrderEvaluationService {
    void createEvaluation(Long userId, Long orderId, Integer rating, String content);
    OrderEvaluation getEvaluationByOrderAndEvaluator(Long orderId, Long evaluatorId);
}

package com.campus.share.controller;

import com.campus.share.dto.request.EvaluationCreateRequest;
import com.campus.share.entity.OrderEvaluation;
import com.campus.share.service.OrderEvaluationService;
import com.campus.share.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/evaluations")
public class EvaluationController {
    @Autowired
    private OrderEvaluationService evaluationService;
    @Autowired
    private UserService userService;

    @PostMapping
    public void createEvaluation(@RequestBody EvaluationCreateRequest request) {
        Long userId = userService.getCurrentUser().getId();
        evaluationService.createEvaluation(userId, request.getOrderId(), request.getRating(), request.getContent());
    }

    @GetMapping("/order/{orderId}/self")
    public OrderEvaluation getMyEvaluation(@PathVariable Long orderId) {
        Long userId = userService.getCurrentUser().getId();
        return evaluationService.getEvaluationByOrderAndEvaluator(orderId, userId);
    }
}
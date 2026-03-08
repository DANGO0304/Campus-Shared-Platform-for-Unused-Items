package com.campus.share.service;

import com.campus.share.entity.Order;

public interface CreditService {
    void updateCreditAfterOrder(Order order, boolean isLate);
    void handleComplaint(Long userId, boolean isValid);

    void updateUserCredit(Long evaluatedId, int delta);
}

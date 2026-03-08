package com.campus.share.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.request.ChangePayPasswordRequest;
import com.campus.share.dto.request.RechargeRequest;
import com.campus.share.dto.request.SetPayPasswordRequest;
import com.campus.share.dto.request.WithdrawRequest;
import com.campus.share.dto.response.AccountDetailResponse;
import com.campus.share.dto.response.TransactionResponse;
import com.campus.share.service.UserAccountService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
@Tag(name = "账户管理", description = "用户虚拟账户相关接口")
public class AccountController {
    private final UserAccountService accountService;
    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "获取当前用户账户详情")
    public AccountDetailResponse getMyAccount() {
        Long userId = userService.getCurrentUser().getId();
        return accountService.getAccountDetail(userId);
    }

    @PostMapping("/recharge")
    @Operation(summary = "充值（模拟）")
    public TransactionResponse recharge(@Valid @RequestBody RechargeRequest request) {
        Long userId = userService.getCurrentUser().getId();
        return accountService.recharge(userId, request);
    }

    @PostMapping("/withdraw")
    @Operation(summary = "提现（模拟）")
    public TransactionResponse withdraw(@Valid @RequestBody WithdrawRequest request) {
        Long userId = userService.getCurrentUser().getId();
        return accountService.withdraw(userId, request);
    }

    @GetMapping("/transactions")
    @Operation(summary = "获取交易流水")
    public Page<TransactionResponse> getTransactions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = userService.getCurrentUser().getId();
        return accountService.getTransactions(userId, page, size);
    }
    
    @PostMapping("/pay-password")
    @Operation(summary = "设置支付密码")
    public void setPayPassword(@Valid @RequestBody SetPayPasswordRequest request) {
        Long userId = userService.getCurrentUser().getId();
        accountService.setPayPassword(userId, request.getPayPassword());
    }
    
    @PutMapping("/pay-password/change")
    @Operation(summary = "修改支付密码")
    public void changePayPassword(@Valid @RequestBody ChangePayPasswordRequest request) {
        Long userId = userService.getCurrentUser().getId();
        accountService.changePayPassword(userId, request.getOldPassword(), request.getNewPassword());
    }
    
    @PostMapping("/pay-password/verify")
    @Operation(summary = "验证支付密码")
    public boolean verifyPayPassword(@RequestParam String payPassword) {
        Long userId = userService.getCurrentUser().getId();
        return accountService.verifyPayPassword(userId, payPassword);
    }
    
    @GetMapping("/pay-password/status")
    @Operation(summary = "检查支付密码设置状态")
    public boolean hasPayPassword() {
        Long userId = userService.getCurrentUser().getId();
        return accountService.hasPayPassword(userId);
    }
}
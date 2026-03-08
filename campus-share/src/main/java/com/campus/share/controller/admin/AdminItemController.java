package com.campus.share.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.admin.request.AdminItemQueryRequest;
import com.campus.share.dto.admin.request.AdminItemVerifyRequest;
import com.campus.share.dto.response.ItemSimpleResponse;
import com.campus.share.service.ItemService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/items")
@RequiredArgsConstructor
@Tag(name = "管理员物品管理", description = "管理员物品管理接口")
public class AdminItemController {
    private final ItemService itemService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "获取物品列表")
    public Page<ItemSimpleResponse> listItems(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean verified,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        AdminItemQueryRequest request = new AdminItemQueryRequest();
        request.setKeyword(keyword);
        request.setIsVerified(verified);
        request.setPage(pageNum);
        request.setSize(pageSize);
        return itemService.adminGetItems(request);
    }

    @PutMapping("/verify")
    @Operation(summary = "审核物品")
    public void verifyItem(@RequestBody @Valid AdminItemVerifyRequest request) {
        Long adminId = userService.getCurrentUser().getId();
        itemService.adminVerifyItem(adminId, request);
    }

    @PutMapping("/{itemId}/off-shelf")
    @Operation(summary = "下架物品")
    public void offShelfItem(@PathVariable Long itemId, @RequestParam String reason) {
        Long adminId = userService.getCurrentUser().getId();
        itemService.adminOffShelfItem(adminId, itemId, reason);
    }
}
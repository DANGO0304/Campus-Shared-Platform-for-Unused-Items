package com.campus.share.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.request.ItemCreateRequest;
import com.campus.share.dto.request.ItemSearchRequest;
import com.campus.share.dto.request.ItemUpdateRequest;
import com.campus.share.dto.response.ItemDetailResponse;
import com.campus.share.dto.response.ItemSimpleResponse;
import com.campus.share.service.ItemService;
import com.campus.share.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/items")
@RequiredArgsConstructor
@Tag(name = "物品管理", description = "物品发布、搜索、详情等接口")
public class ItemController {
    private final ItemService itemService;
    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    
    @Operation(summary = "发布物品")
    public ItemDetailResponse createItem(@Valid @ModelAttribute ItemCreateRequest request) {
        Long userId = userService.getCurrentUser().getId();
        return itemService.createItem(userId, request);
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "更新物品")
    public ItemDetailResponse updateItem(@PathVariable Long itemId, @Valid @ModelAttribute ItemUpdateRequest request) {
        Long userId = userService.getCurrentUser().getId();
        return itemService.updateItem(userId, itemId, request);
    }
    
    @PostMapping("/{itemId}")
    @Operation(summary = "更新物品（兼容POST请求）")
    public ItemDetailResponse updateItemPost(@PathVariable Long itemId, @Valid @ModelAttribute ItemUpdateRequest request) {
        // 处理前端可能使用POST方法的情况，重定向到PUT方法
        return updateItem(itemId, request);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "删除/下架物品")
    public void deleteItem(@PathVariable Long itemId) {
        Long userId = userService.getCurrentUser().getId();
        itemService.deleteItem(userId, itemId);
    }

    @GetMapping("/{itemId}")
    @Operation(summary = "获取物品详情")
    public ItemDetailResponse getItemDetail(@PathVariable Long itemId) {
        Long currentUserId = null;
        try {
            currentUserId = userService.getCurrentUser().getId();
        } catch (Exception e) {
            // 未登录用户也可以查看
        }
        return itemService.getItemDetail(itemId, currentUserId);
    }

    @GetMapping("/search")
    @Operation(summary = "搜索物品")
    public Page<ItemSimpleResponse> searchItems(@Valid ItemSearchRequest request) {
        return itemService.searchItems(request);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户发布的物品列表")
    public Page<ItemSimpleResponse> getUserItems(@PathVariable Long userId,
                                                 @RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer size) {
        return itemService.getUserItems(userId, page, size);
    }

    @PostMapping("/{itemId}/favorite")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "收藏物品")
    public void favoriteItem(@PathVariable Long itemId) {
        Long userId = userService.getCurrentUser().getId();
        itemService.favoriteItem(userId, itemId);
    }

    @DeleteMapping("/{itemId}/favorite")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "取消收藏")
    public void unfavoriteItem(@PathVariable Long itemId) {
        Long userId = userService.getCurrentUser().getId();
        itemService.unfavoriteItem(userId, itemId);
    }

    @GetMapping("/favorites/me")
    @Operation(summary = "获取当前用户的收藏列表")
    public Page<ItemSimpleResponse> getMyFavorites(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer size) {
        Long userId = userService.getCurrentUser().getId();
        return itemService.getUserFavorites(userId, page, size);
    }

    @PutMapping("/{itemId}/off-shelf")
    public void offShelfItem(@PathVariable Long itemId) {
        Long userId = userService.getCurrentUser().getId();
        itemService.offShelfItem(userId, itemId);
    }
    
    @PostMapping("/{itemId}/share")
    @Operation(summary = "生成物品分享链接")
    public String generateShareLink(@PathVariable Long itemId) {
        return itemService.generateShareLink(itemId);
    }
    
    @GetMapping("/shared/{itemId}")
    @Operation(summary = "获取分享物品详情")
    public ItemDetailResponse getSharedItem(@PathVariable Long itemId) {
        return itemService.getSharedItem(itemId);
    }
}
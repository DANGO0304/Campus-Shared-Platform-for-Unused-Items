package com.campus.share.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.dto.admin.request.AdminItemQueryRequest;
import com.campus.share.dto.admin.request.AdminItemVerifyRequest;
import com.campus.share.dto.request.ItemCreateRequest;
import com.campus.share.dto.request.ItemSearchRequest;
import com.campus.share.dto.request.ItemUpdateRequest;
import com.campus.share.dto.response.ItemDetailResponse;
import com.campus.share.dto.response.ItemSimpleResponse;
import com.campus.share.entity.Item;

public interface ItemService {
    ItemDetailResponse createItem(Long userId, ItemCreateRequest request);
    ItemDetailResponse updateItem(Long userId, Long itemId, ItemUpdateRequest request);
    void deleteItem(Long userId, Long itemId);
    ItemDetailResponse getItemDetail(Long itemId, Long currentUserId);
    Page<ItemSimpleResponse> searchItems(ItemSearchRequest request);
    Page<ItemSimpleResponse> getUserItems(Long userId, Integer page, Integer size);
    void favoriteItem(Long userId, Long itemId);
    void unfavoriteItem(Long userId, Long itemId);
    Page<ItemSimpleResponse> getUserFavorites(Long userId, Integer page, Integer size);
    ItemSimpleResponse convertToSimple(Item item);
    // 管理员获取物品列表（可查看所有物品，包括已下架）
    Page<ItemSimpleResponse> adminGetItems(AdminItemQueryRequest request);
    // 管理员审核物品
    void adminVerifyItem(Long adminId, AdminItemVerifyRequest request);
    // 管理员下架物品
    void adminOffShelfItem(Long adminId, Long itemId, String reason);
    void offShelfItem(Long userId, Long itemId);
    // 分享物品
    String generateShareLink(Long itemId);
    ItemDetailResponse getSharedItem(Long itemId);
}
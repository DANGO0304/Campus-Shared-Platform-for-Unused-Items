package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.share.common.enums.ItemStatus;
import com.campus.share.common.enums.OrderStatus;
import com.campus.share.common.exception.BusinessException;
import com.campus.share.common.exception.ErrorCode;
import com.campus.share.common.util.FileStorageService;
import com.campus.share.dto.admin.request.AdminItemQueryRequest;
import com.campus.share.dto.admin.request.AdminItemVerifyRequest;
import com.campus.share.dto.request.ItemCreateRequest;
import com.campus.share.dto.request.ItemSearchRequest;
import com.campus.share.dto.request.ItemUpdateRequest;
import com.campus.share.dto.response.*;
import com.campus.share.entity.*;
import com.campus.share.mapper.*;
import com.campus.share.service.CategoryService;
import com.campus.share.service.ItemService;
import com.campus.share.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemMapper itemMapper;
    private final ItemImageMapper itemImageMapper;
    private final FavoriteMapper favoriteMapper;
    private final OrderMapper orderMapper;
    private final UserService userService;
    private final CategoryService categoryService;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItemDetailResponse createItem(Long userId, ItemCreateRequest request) {
        try {
            log.info("创建物品，用户ID: {}", userId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request == null) {
                log.warn("请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
                log.warn("物品标题为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getCategoryId() == null) {
                log.warn("分类ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getPricePerUnit() == null || request.getPricePerUnit().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                log.warn("价格无效");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getDeposit() == null) {
                log.warn("押金为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getLocation() == null || request.getLocation().trim().isEmpty()) {
                log.warn("位置为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 1. 保存物品基本信息
            Item item = new Item();
            item.setOwnerId(userId);
            item.setCategoryId(request.getCategoryId());
            item.setTitle(request.getTitle());
            item.setDescription(request.getDescription());
            item.setRentalType(request.getRentalType());
            item.setPricePerUnit(request.getPricePerUnit());
            item.setDeposit(request.getDeposit());
            item.setMinRentalDays(request.getMinRentalDays());
            item.setMaxRentalDays(request.getMaxRentalDays());
            item.setLocation(request.getLocation());
            item.setCampusArea(request.getCampusArea());
            item.setConditionLevel(request.getConditionLevel());
            item.setStatus(ItemStatus.AVAILABLE);
            item.setViewCount(0);
            item.setFavoriteCount(0);
            item.setIsVerified(false);
            item.setCreateTime(java.time.LocalDateTime.now());
            item.setUpdateTime(java.time.LocalDateTime.now());
            itemMapper.insert(item);
            log.info("物品基本信息保存成功，物品ID: {}", item.getId());

            // 2. 处理图片上传
            if (request.getImages() != null && !request.getImages().isEmpty()) {
                for (int i = 0; i < request.getImages().size(); i++) {
                    var file = request.getImages().get(i);
                    String imageUrl = fileStorageService.storeFile(file);
                    ItemImage itemImage = new ItemImage();
                    itemImage.setItemId(item.getId());
                    itemImage.setImageUrl(imageUrl);
                    itemImage.setIsMain(i == 0); // 第一张作为主图
                    itemImage.setSortOrder(i);
                    itemImage.setUploadTime(LocalDateTime.now());
                    itemImageMapper.insert(itemImage);
                }
                log.info("物品图片上传成功，物品ID: {}", item.getId());
            }

            ItemDetailResponse response = getItemDetail(item.getId(), userId);
            log.info("创建物品成功，物品ID: {}", item.getId());
            return response;
        } catch (BusinessException e) {
            log.error("创建物品失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("创建物品时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "创建物品失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItemDetailResponse updateItem(Long userId, Long itemId, ItemUpdateRequest request) {
        try {
            log.info("更新物品，用户ID: {}, 物品ID: {}", userId, itemId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request == null) {
                log.warn("请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            Item item = itemMapper.selectById(itemId);
            if (item == null) {
                log.warn("物品不存在，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            // 权限校验：只有物主可修改
            if (!item.getOwnerId().equals(userId)) {
                log.warn("无权限修改物品，用户ID: {}, 物品ID: {}", userId, itemId);
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
            // 只能修改可租状态的物品
            if (item.getStatus() != ItemStatus.AVAILABLE) {
                log.warn("物品不可编辑，物品ID: {}, 状态: {}", itemId, item.getStatus());
                throw new BusinessException(ErrorCode.ITEM_NOT_EDITABLE);
            }

            // 更新基本信息（仅当请求中有值）
            if (request.getTitle() != null) {
                item.setTitle(request.getTitle());
            }
            if (request.getCategoryId() != null) {
                item.setCategoryId(request.getCategoryId());
            }
            if (request.getDescription() != null) {
                item.setDescription(request.getDescription());
            }
            if (request.getRentalType() != null) {
                item.setRentalType(request.getRentalType());
            }
            if (request.getPricePerUnit() != null) {
                item.setPricePerUnit(request.getPricePerUnit());
            }
            if (request.getDeposit() != null) {
                item.setDeposit(request.getDeposit());
            }
            if (request.getMinRentalDays() != null) {
                item.setMinRentalDays(request.getMinRentalDays());
            }
            if (request.getMaxRentalDays() != null) {
                item.setMaxRentalDays(request.getMaxRentalDays());
            }
            if (request.getLocation() != null) {
                item.setLocation(request.getLocation());
            }
            if (request.getCampusArea() != null) {
                item.setCampusArea(request.getCampusArea());
            }
            if (request.getConditionLevel() != null) {
                item.setConditionLevel(request.getConditionLevel());
            }
            item.setUpdateTime(java.time.LocalDateTime.now());
            itemMapper.updateById(item);
            log.info("物品基本信息更新成功，物品ID: {}", itemId);

            // 处理图片删除
            if (request.getDeleteImageIds() != null && !request.getDeleteImageIds().isEmpty()) {
                List<ItemImage> imagesToDelete = itemImageMapper.selectBatchIds(request.getDeleteImageIds());
                for (ItemImage img : imagesToDelete) {
                    if (img.getItemId().equals(itemId)) {
                        fileStorageService.deleteFile(img.getImageUrl());
                        itemImageMapper.deleteById(img.getId());
                    }
                }
                log.info("物品图片删除成功，物品ID: {}", itemId);
            }

            // 处理新增图片
            if (request.getNewImages() != null && !request.getNewImages().isEmpty()) {
                // 获取当前最大排序值
                int maxSort = itemImageMapper.selectList(new LambdaQueryWrapper<ItemImage>()
                                .eq(ItemImage::getItemId, itemId))
                        .stream()
                        .mapToInt(ItemImage::getSortOrder)
                        .max()
                        .orElse(-1) + 1;
                for (int i = 0; i < request.getNewImages().size(); i++) {
                    var file = request.getNewImages().get(i);
                    String imageUrl = fileStorageService.storeFile(file);
                    ItemImage itemImage = new ItemImage();
                    itemImage.setItemId(itemId);
                    itemImage.setImageUrl(imageUrl);
                    itemImage.setIsMain(false);
                    itemImage.setSortOrder(maxSort + i);
                    itemImage.setUploadTime(LocalDateTime.now());
                    itemImageMapper.insert(itemImage);
                }
                log.info("物品图片新增成功，物品ID: {}", itemId);
            }

            ItemDetailResponse response = getItemDetail(itemId, userId);
            log.info("更新物品成功，物品ID: {}", itemId);
            return response;
        } catch (BusinessException e) {
            log.error("更新物品失败，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("更新物品时发生系统错误，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "更新物品失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteItem(Long userId, Long itemId) {
        try {
            log.info("删除物品，用户ID: {}, 物品ID: {}", userId, itemId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            Item item = itemMapper.selectById(itemId);
            if (item == null) {
                log.warn("物品不存在，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            if (!item.getOwnerId().equals(userId)) {
                log.warn("无权限删除物品，用户ID: {}, 物品ID: {}", userId, itemId);
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
            
            // 检查是否有进行中的订单
            Long ongoingCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .eq(Order::getItemId, itemId)
                    .in(Order::getStatus, OrderStatus.CONFIRMED, OrderStatus.IN_PROGRESS, OrderStatus.AWAITING_RETURN));
            if (ongoingCount > 0) {
                log.warn("物品有进行中的订单，无法删除，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_HAS_ONGOING_ORDER);
            }
            
            // 物理删除：
            // 1. 删除图片文件
            List<ItemImage> images = itemImageMapper.selectList(new LambdaQueryWrapper<ItemImage>()
                    .eq(ItemImage::getItemId, itemId));
            for (ItemImage img : images) {
                fileStorageService.deleteFile(img.getImageUrl());
            }
            // 2. 删除图片记录
            itemImageMapper.delete(new LambdaQueryWrapper<ItemImage>().eq(ItemImage::getItemId, itemId));
            // 3. 删除收藏记录
            favoriteMapper.delete(new LambdaQueryWrapper<Favorite>().eq(Favorite::getItemId, itemId));
            // 4. 删除物品
            itemMapper.deleteById(itemId);
            log.info("删除物品成功，物品ID: {}", itemId);
        } catch (BusinessException e) {
            log.error("删除物品失败，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("删除物品时发生系统错误，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "删除物品失败");
        }
    }

    @Override
    public ItemDetailResponse getItemDetail(Long itemId, Long currentUserId) {
        try {
            log.info("获取物品详情，物品ID: {}, 当前用户ID: {}", itemId, currentUserId);
            
            // 校验参数
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            Item item = itemMapper.selectById(itemId);
            if (item == null) {
                log.warn("物品不存在，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            // 增加浏览量
            itemMapper.incrementViewCount(itemId);

            // 查询分类
            Category category = categoryService.getById(item.getCategoryId());
            CategoryResponse categoryResponse = category != null ? convertCategory(category) : null;

            // 查询图片
            List<ItemImage> images = itemImageMapper.selectList(new LambdaQueryWrapper<ItemImage>()
                    .eq(ItemImage::getItemId, itemId)
                    .orderByAsc(ItemImage::getSortOrder));
            List<String> imageUrls = images.stream().map(ItemImage::getImageUrl).collect(Collectors.toList());

            // 查询发布者信息
            UserSimpleResponse owner = getUserSimple(item.getOwnerId());

            // 判断当前用户是否收藏
            boolean isFavorited = false;
            if (currentUserId != null) {
                Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, currentUserId)
                        .eq(Favorite::getItemId, itemId));
                isFavorited = count > 0;
            }

            ItemDetailResponse response = ItemDetailResponse.builder()
                    .id(item.getId())
                    .title(item.getTitle())
                    .description(item.getDescription())
                    .category(categoryResponse)
                    .rentalType(item.getRentalType())
                    .pricePerUnit(item.getPricePerUnit())
                    .deposit(item.getDeposit())
                    .minRentalDays(item.getMinRentalDays())
                    .maxRentalDays(item.getMaxRentalDays())
                    .location(item.getLocation())
                    .campusArea(item.getCampusArea())
                    .conditionLevel(item.getConditionLevel())
                    .status(item.getStatus())
                    .viewCount(item.getViewCount() + 1) // 已增加，但返回时+1
                    .favoriteCount(item.getFavoriteCount())
                    .isVerified(item.getIsVerified())
                    .images(imageUrls)
                    .owner(owner)
                    .isFavorited(isFavorited)
                    .createTime(item.getCreateTime())
                    .updateTime(item.getUpdateTime())
                    .build();
            log.info("获取物品详情成功，物品ID: {}", itemId);
            return response;
        } catch (BusinessException e) {
            log.error("获取物品详情失败，物品ID: {}", itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取物品详情时发生系统错误，物品ID: {}", itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取物品详情失败");
        }
    }

    @Override
    public Page<ItemSimpleResponse> searchItems(ItemSearchRequest request) {
        try {
            log.info("搜索物品，参数: {}", request);
            
            // 校验参数
            if (request == null) {
                log.warn("请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getPage() == null || request.getPage() < 1) {
                request.setPage(1);
            }
            if (request.getSize() == null || request.getSize() < 1 || request.getSize() > 100) {
                request.setSize(20);
            }
            
            Page<Item> page = new Page<>(request.getPage(), request.getSize());
            LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();

            // 只查询可租状态的物品
            wrapper.eq(Item::getStatus, ItemStatus.AVAILABLE);

            // 关键词搜索（标题或描述）
            if (StringUtils.hasText(request.getKeyword())) {
                wrapper.and(w -> w.like(Item::getTitle, request.getKeyword())
                        .or().like(Item::getDescription, request.getKeyword()));
            }
            // 分类
            if (request.getCategoryId() != null) {
                wrapper.eq(Item::getCategoryId, request.getCategoryId());
            }
            // 校区
            if (request.getCampusArea() != null) {
                wrapper.eq(Item::getCampusArea, request.getCampusArea());
            }
            // 租借类型
            if (request.getRentalType() != null) {
                wrapper.eq(Item::getRentalType, request.getRentalType());
            }
            // 价格范围
            if (request.getMinPrice() != null) {
                wrapper.ge(Item::getPricePerUnit, request.getMinPrice());
            }
            if (request.getMaxPrice() != null) {
                wrapper.le(Item::getPricePerUnit, request.getMaxPrice());
            }

            // 排序
            if (StringUtils.hasText(request.getSortBy())) {
                switch (request.getSortBy()) {
                    case "PRICE_ASC":
                        wrapper.orderByAsc(Item::getPricePerUnit);
                        break;
                    case "PRICE_DESC":
                        wrapper.orderByDesc(Item::getPricePerUnit);
                        break;
                    case "VIEWS_DESC":
                        wrapper.orderByDesc(Item::getViewCount);
                        break;
                    case "CREATED_DESC":
                    default:
                        wrapper.orderByDesc(Item::getCreateTime);
                        break;
                }
            } else {
                wrapper.orderByDesc(Item::getCreateTime);
            }

            Page<Item> itemPage = itemMapper.selectPage(page, wrapper);
            log.info("搜索到 {} 个物品", itemPage.getTotal());

            // 批量处理物品数据
            List<ItemSimpleResponse> records = batchConvertToSimple(itemPage.getRecords());

            Page<ItemSimpleResponse> result = new Page<>(itemPage.getCurrent(), itemPage.getSize(), itemPage.getTotal());
            result.setRecords(records);
            log.info("搜索响应构建完成，返回 {} 条记录", records.size());
            return result;
        } catch (BusinessException e) {
            log.error("搜索物品失败", e);
            throw e;
        } catch (Exception e) {
            log.error("搜索物品时发生系统错误", e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "搜索物品失败");
        }
    }

    @Override
    public Page<ItemSimpleResponse> getUserItems(Long userId, Integer page, Integer size) {
        try {
            log.info("获取用户物品列表，用户ID: {}, 页码: {}, 每页大小: {}", userId, page, size);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (page == null || page < 1) {
                page = 1;
            }
            if (size == null || size < 1 || size > 100) {
                size = 20;
            }
            
            Page<Item> itemPage = itemMapper.selectPage(new Page<>(page, size),
                    new LambdaQueryWrapper<Item>().eq(Item::getOwnerId, userId)
                            .orderByDesc(Item::getCreateTime));
            List<ItemSimpleResponse> records = itemPage.getRecords().stream()
                    .map(this::convertToSimple)
                    .collect(Collectors.toList());
            Page<ItemSimpleResponse> result = new Page<>(itemPage.getCurrent(), itemPage.getSize(), itemPage.getTotal());
            result.setRecords(records);
            log.info("获取用户物品列表成功，用户ID: {}, 总数: {}", userId, result.getTotal());
            return result;
        } catch (BusinessException e) {
            log.error("获取用户物品列表失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取用户物品列表时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取用户物品列表失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favoriteItem(Long userId, Long itemId) {
        try {
            log.info("收藏物品，用户ID: {}, 物品ID: {}", userId, itemId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            Item item = itemMapper.selectById(itemId);
            if (item == null) {
                log.warn("物品不存在，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            // 检查是否已收藏
            Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId)
                    .eq(Favorite::getItemId, itemId));
            if (count > 0) {
                log.warn("物品已收藏，用户ID: {}, 物品ID: {}", userId, itemId);
                throw new BusinessException(ErrorCode.ALREADY_FAVORITED);
            }
            Favorite favorite = new Favorite();
            favorite.setUserId(userId);
            favorite.setItemId(itemId);
            favorite.setCreateTime(java.time.LocalDateTime.now());
            favoriteMapper.insert(favorite);
            // 增加物品收藏计数
            item.setFavoriteCount(item.getFavoriteCount() + 1);
            item.setUpdateTime(java.time.LocalDateTime.now());
            itemMapper.updateById(item);
            log.info("收藏物品成功，用户ID: {}, 物品ID: {}", userId, itemId);
        } catch (BusinessException e) {
            log.error("收藏物品失败，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("收藏物品时发生系统错误，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "收藏物品失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavoriteItem(Long userId, Long itemId) {
        try {
            log.info("取消收藏物品，用户ID: {}, 物品ID: {}", userId, itemId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            int deleted = favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId)
                    .eq(Favorite::getItemId, itemId));
            if (deleted > 0) {
                Item item = itemMapper.selectById(itemId);
                if (item != null && item.getFavoriteCount() > 0) {
                    item.setFavoriteCount(item.getFavoriteCount() - 1);
                    item.setUpdateTime(java.time.LocalDateTime.now());
                    itemMapper.updateById(item);
                }
                log.info("取消收藏物品成功，用户ID: {}, 物品ID: {}", userId, itemId);
            } else {
                log.warn("取消收藏失败，收藏记录不存在，用户ID: {}, 物品ID: {}", userId, itemId);
            }
        } catch (BusinessException e) {
            log.error("取消收藏物品失败，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("取消收藏物品时发生系统错误，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "取消收藏物品失败");
        }
    }

    @Override
    public Page<ItemSimpleResponse> getUserFavorites(Long userId, Integer page, Integer size) {
        try {
            log.info("获取用户收藏列表，用户ID: {}, 页码: {}, 每页大小: {}", userId, page, size);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (page == null || page < 1) {
                page = 1;
            }
            if (size == null || size < 1 || size > 100) {
                size = 20;
            }
            
            Page<Favorite> favoritePage = favoriteMapper.selectPage(new Page<>(page, size),
                    new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId)
                            .orderByDesc(Favorite::getCreateTime));
            List<Long> itemIds = favoritePage.getRecords().stream()
                    .map(Favorite::getItemId)
                    .collect(Collectors.toList());
            if (itemIds.isEmpty()) {
                Page<ItemSimpleResponse> empty = new Page<>(favoritePage.getCurrent(), favoritePage.getSize(), favoritePage.getTotal());
                empty.setRecords(Collections.emptyList());
                log.info("获取用户收藏列表成功，用户ID: {}, 无收藏记录", userId);
                return empty;
            }
            List<Item> items = itemMapper.selectBatchIds(itemIds);
            // 保持收藏顺序
            List<ItemSimpleResponse> records = itemIds.stream()
                    .map(id -> items.stream().filter(i -> i.getId().equals(id)).findFirst().orElse(null))
                    .filter(Objects::nonNull)
                    .map(this::convertToSimple)
                    .collect(Collectors.toList());
            Page<ItemSimpleResponse> result = new Page<>(favoritePage.getCurrent(), favoritePage.getSize(), favoritePage.getTotal());
            result.setRecords(records);
            log.info("获取用户收藏列表成功，用户ID: {}, 总数: {}", userId, result.getTotal());
            return result;
        } catch (BusinessException e) {
            log.error("获取用户收藏列表失败，用户ID: {}", userId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取用户收藏列表时发生系统错误，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取用户收藏列表失败");
        }
    }

    // 辅助方法：将Item转换为ItemSimpleResponse
    @Override
    public ItemSimpleResponse convertToSimple(Item item) {
        try {
            // 获取主图
            ItemImage mainImage = itemImageMapper.selectOne(new LambdaQueryWrapper<ItemImage>()
                    .eq(ItemImage::getItemId, item.getId())
                    .eq(ItemImage::getIsMain, true)
                    .last("LIMIT 1"));
            String mainImageUrl = mainImage != null ? mainImage.getImageUrl() : null;
            UserSimpleResponse owner = getUserSimple(item.getOwnerId());

            return ItemSimpleResponse.builder()
                    .id(item.getId())
                    .title(item.getTitle())
                    .mainImage(mainImageUrl)
                    .pricePerUnit(item.getPricePerUnit())
                    .deposit(item.getDeposit())
                    .rentalType(item.getRentalType())
                    .location(item.getLocation())
                    .campusArea(item.getCampusArea())
                    .viewCount(item.getViewCount())
                    .favoriteCount(item.getFavoriteCount())
                    .owner(owner)
                    .status(item.getStatus())
                    .createTime(item.getCreateTime())
                    .build();
        } catch (Exception e) {
            log.error("转换物品为简单响应失败，物品ID: {}", item.getId(), e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "转换物品信息失败");
        }
    }

    // 批量转换物品为ItemSimpleResponse，减少数据库查询次数
    private List<ItemSimpleResponse> batchConvertToSimple(List<Item> items) {
        try {
            if (items == null || items.isEmpty()) {
                return Collections.emptyList();
            }
            
            // 批量获取物品ID
            List<Long> itemIds = items.stream().map(Item::getId).collect(Collectors.toList());
            List<Long> userIds = items.stream().map(Item::getOwnerId).distinct().collect(Collectors.toList());
            
            // 批量查询主图
            Map<Long, String> mainImageMap = new HashMap<>();
            try {
                List<ItemImage> mainImages = itemImageMapper.selectList(
                        new LambdaQueryWrapper<ItemImage>()
                                .in(ItemImage::getItemId, itemIds)
                                .eq(ItemImage::getIsMain, true)
                );
                for (ItemImage image : mainImages) {
                    mainImageMap.put(image.getItemId(), image.getImageUrl());
                }
            } catch (Exception e) {
                log.error("批量查询主图失败", e);
            }
            
            // 批量查询用户信息
            Map<Long, UserSimpleResponse> userMap = new HashMap<>();
            for (Long userId : userIds) {
                try {
                    UserSimpleResponse user = getUserSimple(userId);
                    userMap.put(userId, user);
                } catch (Exception e) {
                    log.error("获取用户信息失败，用户ID: {}", userId, e);
                }
            }
            
            // 构建响应
            return items.stream().map(item -> {
                try {
                    String mainImageUrl = mainImageMap.get(item.getId());
                    UserSimpleResponse owner = userMap.get(item.getOwnerId());
                    
                    return ItemSimpleResponse.builder()
                            .id(item.getId())
                            .title(item.getTitle())
                            .mainImage(mainImageUrl)
                            .pricePerUnit(item.getPricePerUnit())
                            .deposit(item.getDeposit())
                            .rentalType(item.getRentalType())
                            .location(item.getLocation())
                            .campusArea(item.getCampusArea())
                            .viewCount(item.getViewCount())
                            .favoriteCount(item.getFavoriteCount())
                            .owner(owner)
                            .status(item.getStatus())
                            .createTime(item.getCreateTime())
                            .build();
                } catch (Exception e) {
                    log.error("转换单个物品为简单响应失败，物品ID: {}", item.getId(), e);
                    return null;
                }
            }).filter(Objects::nonNull).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("批量转换物品为简单响应失败", e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "批量转换物品信息失败");
        }
    }

    private UserSimpleResponse getUserSimple(Long userId) {
        try {
            UserDetailResponse userDetail = userService.getUserDetail(userId);
            return UserSimpleResponse.builder()
                    .id(userId)
                    .nickname(userDetail.getNickname())
                    .avatarUrl(userDetail.getAvatarUrl())
                    .creditLevel(userDetail.getCreditScore() != null ? userDetail.getCreditScore().getCreditLevel() : null)
                    .build();
        } catch (Exception e) {
            log.error("获取用户简单信息失败，用户ID: {}", userId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取用户信息失败");
        }
    }

    private CategoryResponse convertCategory(Category category) {
        try {
            // 这里只返回当前分类，不递归子分类，因为详情只需要分类名称
            return CategoryResponse.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .build();
        } catch (Exception e) {
            log.error("转换分类为响应失败，分类ID: {}", category.getId(), e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "转换分类信息失败");
        }
    }

    @Override
    public Page<ItemSimpleResponse> adminGetItems(AdminItemQueryRequest request) {
        try {
            log.info("管理员获取物品列表，参数: {}", request);
            
            // 校验参数
            if (request == null) {
                log.warn("请求参数为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getPage() == null || request.getPage() < 1) {
                request.setPage(1);
            }
            if (request.getSize() == null || request.getSize() < 1 || request.getSize() > 100) {
                request.setSize(20);
            }
            
            LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();
            if (StringUtils.hasText(request.getKeyword())) {
                wrapper.and(w -> w.like(Item::getTitle, request.getKeyword())
                        .or().like(Item::getDescription, request.getKeyword()));
            }
            if (request.getIsVerified() != null) {
                wrapper.eq(Item::getIsVerified, request.getIsVerified());
            }
            wrapper.orderByDesc(Item::getCreateTime);

            Page<Item> itemPage = itemMapper.selectPage(new Page<>(request.getPage(), request.getSize()), wrapper);
            List<ItemSimpleResponse> records = batchConvertToSimple(itemPage.getRecords());
            Page<ItemSimpleResponse> result = new Page<>(itemPage.getCurrent(), itemPage.getSize(), itemPage.getTotal());
            result.setRecords(records);
            log.info("管理员获取物品列表成功，总数: {}", result.getTotal());
            return result;
        } catch (BusinessException e) {
            log.error("管理员获取物品列表失败", e);
            throw e;
        } catch (Exception e) {
            log.error("管理员获取物品列表时发生系统错误", e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取物品列表失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminVerifyItem(Long adminId, AdminItemVerifyRequest request) {
        try {
            log.info("管理员审核物品，管理员ID: {}, 物品ID: {}, 是否通过: {}", adminId, request.getItemId(), request.getPass());
            
            // 校验参数
            if (adminId == null) {
                log.warn("管理员ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (request.getItemId() == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (!request.getPass() && (request.getRejectReason() == null || request.getRejectReason().trim().isEmpty())) {
                log.warn("拒绝原因不能为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            Item item = itemMapper.selectById(request.getItemId());
            if (item == null) {
                log.warn("物品不存在，物品ID: {}", request.getItemId());
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            if (request.getPass()) {
                item.setIsVerified(true);
                item.setVerificationNotes("管理员审核通过");
            } else {
                item.setIsVerified(false);
                item.setVerificationNotes(request.getRejectReason());
                // 审核不通过时，自动下架
                item.setStatus(ItemStatus.OFF_SHELF);
            }
            item.setUpdateTime(java.time.LocalDateTime.now());
            itemMapper.updateById(item);
            log.info("管理员审核物品成功，物品ID: {}", request.getItemId());
            // 可发送系统通知给物主
        } catch (BusinessException e) {
            log.error("管理员审核物品失败，管理员ID: {}, 物品ID: {}", adminId, request.getItemId(), e);
            throw e;
        } catch (Exception e) {
            log.error("管理员审核物品时发生系统错误，管理员ID: {}, 物品ID: {}", adminId, request.getItemId(), e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "审核物品失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminOffShelfItem(Long adminId, Long itemId, String reason) {
        try {
            log.info("管理员下架物品，管理员ID: {}, 物品ID: {}", adminId, itemId);
            
            // 校验参数
            if (adminId == null) {
                log.warn("管理员ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (reason == null || reason.trim().isEmpty()) {
                log.warn("下架原因为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            Item item = itemMapper.selectById(itemId);
            if (item == null) {
                log.warn("物品不存在，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            item.setStatus(ItemStatus.OFF_SHELF);
            item.setVerificationNotes("管理员下架：" + reason);
            item.setUpdateTime(java.time.LocalDateTime.now());
            itemMapper.updateById(item);
            log.info("管理员下架物品成功，物品ID: {}", itemId);
            // 可发送通知
        } catch (BusinessException e) {
            log.error("管理员下架物品失败，管理员ID: {}, 物品ID: {}", adminId, itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("管理员下架物品时发生系统错误，管理员ID: {}, 物品ID: {}", adminId, itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "下架物品失败");
        }
    }

    @Override
    @Transactional
    public void offShelfItem(Long userId, Long itemId) {
        try {
            log.info("用户下架物品，用户ID: {}, 物品ID: {}", userId, itemId);
            
            // 校验参数
            if (userId == null) {
                log.warn("用户ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            Item item = itemMapper.selectById(itemId);
            if (item == null) {
                log.warn("物品不存在，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            if (!item.getOwnerId().equals(userId)) {
                log.warn("无权限下架物品，用户ID: {}, 物品ID: {}", userId, itemId);
                throw new BusinessException(ErrorCode.FORBIDDEN);
            }
            // 检查是否有进行中的订单（租借中或待归还）
            Long ongoingCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .eq(Order::getItemId, itemId)
                    .in(Order::getStatus, OrderStatus.CONFIRMED, OrderStatus.IN_PROGRESS, OrderStatus.AWAITING_RETURN));
            if (ongoingCount > 0) {
                log.warn("物品有进行中的订单，无法下架，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_HAS_ONGOING_ORDER);
            }
            item.setStatus(ItemStatus.OFF_SHELF);
            item.setUpdateTime(java.time.LocalDateTime.now());
            itemMapper.updateById(item);
            log.info("用户下架物品成功，用户ID: {}, 物品ID: {}", userId, itemId);
        } catch (BusinessException e) {
            log.error("用户下架物品失败，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("用户下架物品时发生系统错误，用户ID: {}, 物品ID: {}", userId, itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "下架物品失败");
        }
    }

    @Override
    public String generateShareLink(Long itemId) {
        try {
            log.info("生成物品分享链接，物品ID: {}", itemId);
            
            // 校验参数
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 检查物品是否存在
            Item item = itemMapper.selectById(itemId);
            if (item == null) {
                log.warn("物品不存在，物品ID: {}", itemId);
                throw new BusinessException(ErrorCode.ITEM_NOT_FOUND);
            }
            
            // 生成分享链接（这里使用简单的URL格式，实际项目中可能需要更复杂的加密或短链接）
            String shareLink = "/api/v1/items/shared/" + itemId;
            log.info("生成分享链接成功，物品ID: {}, 链接: {}", itemId, shareLink);
            return shareLink;
        } catch (BusinessException e) {
            log.error("生成分享链接失败，物品ID: {}", itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("生成分享链接时发生系统错误，物品ID: {}", itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "生成分享链接失败");
        }
    }

    @Override
    public ItemDetailResponse getSharedItem(Long itemId) {
        try {
            log.info("获取分享物品详情，物品ID: {}", itemId);
            
            // 校验参数
            if (itemId == null) {
                log.warn("物品ID为空");
                throw new BusinessException(ErrorCode.BAD_REQUEST);
            }
            
            // 调用现有的getItemDetail方法，但传入null作为currentUserId，表示这是一个分享查看
            ItemDetailResponse response = getItemDetail(itemId, null);
            log.info("获取分享物品详情成功，物品ID: {}", itemId);
            return response;
        } catch (BusinessException e) {
            log.error("获取分享物品详情失败，物品ID: {}", itemId, e);
            throw e;
        } catch (Exception e) {
            log.error("获取分享物品详情时发生系统错误，物品ID: {}", itemId, e);
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "获取分享物品详情失败");
        }
    }
}
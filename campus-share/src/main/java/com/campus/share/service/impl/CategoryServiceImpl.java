package com.campus.share.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.share.dto.response.CategoryResponse;
import com.campus.share.entity.Category;
import com.campus.share.mapper.CategoryMapper;
import com.campus.share.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {
    private final CategoryMapper categoryMapper;

    @Override
    @Cacheable(value = "categories", key = "'all'")
    public List<CategoryResponse> getAllCategories() {
        try {
            log.info("开始获取所有分类");
            List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                    .eq(Category::getStatus, 1)
                    .orderByAsc(Category::getSortOrder));
            log.info("查询到 {} 个分类", categories.size());

            if (categories == null || categories.isEmpty()) {
                log.info("没有找到分类，返回空列表");
                return new ArrayList<>();
            }

            // 构建树形结构
            Map<Long, List<Category>> parentIdMap = categories.stream()
                    .filter(c -> c.getParentId() != null)
                    .collect(Collectors.groupingBy(Category::getParentId));
            log.info("分类分组完成，共有 {} 个父分类", parentIdMap.size());

            List<CategoryResponse> result = categories.stream()
                    .filter(c -> c.getParentId() == null) // 顶级分类
                    .map(c -> convertToResponse(c, parentIdMap))
                    .collect(Collectors.toList());
            log.info("分类树构建完成，返回 {} 个顶级分类", result.size());
            return result;
        } catch (Exception e) {
            log.error("获取分类列表失败", e);
            throw new RuntimeException("获取分类列表失败", e);
        }
    }

    @Override
    public Category getById(Long id) {
        try {
            log.debug("获取分类详情，分类ID: {}", id);
            if (id == null) {
                log.warn("分类ID为null");
                return null;
            }
            Category category = categoryMapper.selectById(id);
            if (category == null) {
                log.warn("分类不存在，分类ID: {}", id);
            }
            return category;
        } catch (Exception e) {
            log.error("获取分类详情失败，分类ID: {}", id, e);
            throw new RuntimeException("获取分类详情失败", e);
        }
    }

    private CategoryResponse convertToResponse(Category category, Map<Long, List<Category>> parentIdMap) {
        try {
            List<CategoryResponse> children = parentIdMap.getOrDefault(category.getId(), List.of())
                    .stream()
                    .map(child -> convertToResponse(child, parentIdMap))
                    .collect(Collectors.toList());

            return CategoryResponse.builder()
                    .id(category.getId())
                    .name(category.getName())
                    .parentId(category.getParentId())
                    .iconUrl(category.getIconUrl())
                    .sortOrder(category.getSortOrder())
                    .description(category.getDescription())
                    .children(children)
                    .build();
        } catch (Exception e) {
            log.error("分类转换失败，分类ID: {}", category.getId(), e);
            throw new RuntimeException("分类转换失败", e);
        }
    }
}
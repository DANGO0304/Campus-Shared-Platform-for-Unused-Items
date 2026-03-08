package com.campus.share.service;

import com.campus.share.dto.response.CategoryResponse;
import com.campus.share.entity.Category;

import java.util.List;

public interface CategoryService {
    List<CategoryResponse> getAllCategories();
    Category getById(Long id);
}
package com.bilibili.controller;

import com.bilibili.dto.ApiResponse;
import com.bilibili.entity.Category;
import com.bilibili.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping
    public ApiResponse<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ApiResponse.success(categories);
    }
    
    @GetMapping("/type/{type}")
    public ApiResponse<List<Category>> getCategoriesByType(@PathVariable String type) {
        List<Category> categories = categoryService.getCategoriesByType(type);
        return ApiResponse.success(categories);
    }
}

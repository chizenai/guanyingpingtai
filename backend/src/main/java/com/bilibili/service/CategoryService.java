package com.bilibili.service;

import com.bilibili.entity.Category;
import com.bilibili.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderBySortOrderAsc();
    }
    
    public List<Category> getCategoriesByType(String type) {
        return categoryRepository.findByTypeOrderBySortOrderAsc(type);
    }
}

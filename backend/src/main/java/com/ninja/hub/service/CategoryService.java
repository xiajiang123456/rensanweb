package com.ninja.hub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ninja.hub.entity.Category;
import com.ninja.hub.mapper.CategoryMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final CacheService cacheService;

    public CategoryService(CategoryMapper categoryMapper, CacheService cacheService) {
        this.categoryMapper = categoryMapper;
        this.cacheService = cacheService;
    }

    public List<Category> list() {
        return cacheService.getCategories(() -> {
            LambdaQueryWrapper<Category> qw = Wrappers.lambdaQuery();
            qw.orderByAsc(Category::getSort).orderByAsc(Category::getId);
            return categoryMapper.selectList(qw);
        });
    }

    public Category save(Category category) {
        category.setId(null);
        if (category.getSort() == null) category.setSort(0);
        category.setCreateTime(LocalDateTime.now());
        categoryMapper.insert(category);
        cacheService.clearCategoryCache();
        return category;
    }

    public void update(Category category) {
        categoryMapper.updateById(category);
        cacheService.clearCategoryCache();
    }

    public void delete(Long id) {
        categoryMapper.deleteById(id);
        cacheService.clearCategoryCache();
    }
}

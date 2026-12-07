package com.guoxiaopeng.springboot.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.module.product.entity.ProductCategory;
import com.guoxiaopeng.springboot.module.product.entity.ProductInfo;
import com.guoxiaopeng.springboot.module.product.mapper.ProductCategoryMapper;
import com.guoxiaopeng.springboot.module.product.mapper.ProductInfoMapper;
import com.guoxiaopeng.springboot.module.product.service.CategoryService;
import com.guoxiaopeng.springboot.module.product.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 分类域服务实现 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final ProductCategoryMapper categoryMapper;
    private final ProductInfoMapper productMapper;

    @Override
    public List<ProductCategory> list(Long parentId) {
        long parent = parentId == null ? 0L : parentId;
        return categoryMapper.selectList(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getParentId, parent)
                .orderByAsc(ProductCategory::getSort)
                .orderByAsc(ProductCategory::getCategoryId));
    }

    @Override
    public List<CategoryVO> tree() {
        List<ProductCategory> all = categoryMapper.selectList(new LambdaQueryWrapper<ProductCategory>()
                .orderByAsc(ProductCategory::getSort)
                .orderByAsc(ProductCategory::getCategoryId));
        Map<Long, CategoryVO> nodes = new HashMap<>();
        for (ProductCategory category : all) {
            CategoryVO vo = new CategoryVO();
            vo.setCategoryId(category.getCategoryId());
            vo.setParentId(category.getParentId());
            vo.setCategoryName(category.getCategoryName());
            vo.setSort(category.getSort());
            vo.setStatus(category.getStatus());
            nodes.put(category.getCategoryId(), vo);
        }
        List<CategoryVO> roots = new ArrayList<>();
        for (CategoryVO node : nodes.values()) {
            Long parentId = node.getParentId();
            if (parentId != null && nodes.containsKey(parentId)) {
                nodes.get(parentId).getChildren().add(node);
            } else {
                roots.add(node);
            }
        }
        return roots;
    }

    @Override
    public void create(String categoryName, Long parentId, Integer sort) {
        validateName(categoryName);
        long parent = parentId == null ? 0L : parentId;
        if (parent != 0) {
            requireExists(parent);
        }
        ProductCategory category = new ProductCategory();
        category.setCategoryName(categoryName.trim());
        category.setParentId(parent);
        category.setSort(sort == null ? 0 : sort);
        category.setStatus(1);
        category.setCreateTime(new Date());
        categoryMapper.insert(category);
    }

    @Override
    public void update(Long categoryId, String categoryName, Long parentId, Integer sort, Integer status) {
        ProductCategory category = requireExists(categoryId);
        if (categoryName != null) {
            validateName(categoryName);
            category.setCategoryName(categoryName.trim());
        }
        if (parentId != null) {
            if (parentId.equals(categoryId)) {
                throw BizException.badRequest("父分类不能是自己");
            }
            if (parentId != 0) {
                requireExists(parentId);
            }
            category.setParentId(parentId);
        }
        if (sort != null) {
            category.setSort(sort);
        }
        if (status != null) {
            if (status != 0 && status != 1) {
                throw BizException.badRequest("分类状态只能是 0 或 1");
            }
            category.setStatus(status);
        }
        categoryMapper.updateById(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long categoryId) {
        requireExists(categoryId);
        long children = categoryMapper.selectCount(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getParentId, categoryId));
        if (children > 0) {
            throw BizException.badRequest("该分类下还有子分类，请先删除子分类");
        }
        long products = productMapper.selectCount(new LambdaQueryWrapper<ProductInfo>()
                .eq(ProductInfo::getCategoryId, categoryId));
        if (products > 0) {
            throw BizException.badRequest("该分类下还有 " + products + " 件商品，无法删除");
        }
        categoryMapper.deleteById(categoryId);
    }

    @Override
    public List<Long> selfAndDescendantIds(Long categoryId) {
        List<ProductCategory> all = categoryMapper.selectList(null);
        Map<Long, List<Long>> childrenMap = new HashMap<>();
        for (ProductCategory category : all) {
            childrenMap.computeIfAbsent(category.getParentId(), k -> new ArrayList<>())
                    .add(category.getCategoryId());
        }
        List<Long> result = new ArrayList<>();
        List<Long> queue = new ArrayList<>();
        queue.add(categoryId);
        while (!queue.isEmpty()) {
            Long current = queue.remove(0);
            if (result.contains(current)) {
                continue;
            }
            result.add(current);
            queue.addAll(childrenMap.getOrDefault(current, List.of()));
        }
        return result;
    }

    @Override
    public ProductCategory requireExists(Long categoryId) {
        ProductCategory category = categoryId == null ? null : categoryMapper.selectById(categoryId);
        if (category == null) {
            throw BizException.badRequest("商品分类不存在");
        }
        return category;
    }

    private void validateName(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            throw BizException.badRequest("分类名称不能为空");
        }
        if (categoryName.length() > 50) {
            throw BizException.badRequest("分类名称不能超过 50 字");
        }
    }
}

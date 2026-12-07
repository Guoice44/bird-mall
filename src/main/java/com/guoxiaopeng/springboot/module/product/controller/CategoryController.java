package com.guoxiaopeng.springboot.module.product.controller;

import com.guoxiaopeng.springboot.common.constant.Role;
import com.guoxiaopeng.springboot.common.result.ApiResult;
import com.guoxiaopeng.springboot.module.product.entity.ProductCategory;
import com.guoxiaopeng.springboot.module.product.service.CategoryService;
import com.guoxiaopeng.springboot.module.product.vo.CategoryVO;
import com.guoxiaopeng.springboot.security.PublicApi;
import com.guoxiaopeng.springboot.security.RequireRole;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 商品分类接口 */
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /** 直接子分类（公开） */
    @PublicApi
    @GetMapping("/list")
    public ApiResult<List<ProductCategory>> list(@RequestParam(value = "parentId", defaultValue = "0") Long parentId) {
        return ApiResult.ok(categoryService.list(parentId));
    }

    /** 完整分类树（公开，前端导航、级联选择器共用） */
    @PublicApi
    @GetMapping("/tree")
    public ApiResult<List<CategoryVO>> tree() {
        return ApiResult.ok(categoryService.tree());
    }

    @RequireRole(Role.ADMIN)
    @PostMapping("/add")
    public ApiResult<Void> add(@RequestParam("categoryName") String categoryName,
                               @RequestParam(value = "parentId", defaultValue = "0") Long parentId,
                               @RequestParam(value = "sort", defaultValue = "0") Integer sort) {
        categoryService.create(categoryName, parentId, sort);
        return ApiResult.ok("分类添加成功", null);
    }

    @RequireRole(Role.ADMIN)
    @PostMapping("/update")
    public ApiResult<Void> update(@RequestParam("categoryId") Long categoryId,
                                  @RequestParam(value = "categoryName", required = false) String categoryName,
                                  @RequestParam(value = "parentId", required = false) Long parentId,
                                  @RequestParam(value = "sort", required = false) Integer sort,
                                  @RequestParam(value = "status", required = false) Integer status) {
        categoryService.update(categoryId, categoryName, parentId, sort, status);
        return ApiResult.ok("分类更新成功", null);
    }

    @RequireRole(Role.ADMIN)
    @PostMapping("/delete")
    public ApiResult<Void> delete(@RequestParam("categoryId") Long categoryId) {
        categoryService.delete(categoryId);
        return ApiResult.ok("分类删除成功", null);
    }
}

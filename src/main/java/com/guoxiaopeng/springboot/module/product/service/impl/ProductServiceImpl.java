package com.guoxiaopeng.springboot.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.guoxiaopeng.springboot.common.constant.AuditStatus;
import com.guoxiaopeng.springboot.common.constant.ProductStatus;
import com.guoxiaopeng.springboot.common.exception.BizException;
import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.common.util.Validators;
import com.guoxiaopeng.springboot.module.merchant.entity.MerchantInfo;
import com.guoxiaopeng.springboot.module.merchant.mapper.MerchantInfoMapper;
import com.guoxiaopeng.springboot.module.product.entity.ProductCategory;
import com.guoxiaopeng.springboot.module.product.entity.ProductImage;
import com.guoxiaopeng.springboot.module.product.entity.ProductInfo;
import com.guoxiaopeng.springboot.module.product.mapper.ProductCategoryMapper;
import com.guoxiaopeng.springboot.module.product.mapper.ProductImageMapper;
import com.guoxiaopeng.springboot.module.product.mapper.ProductInfoMapper;
import com.guoxiaopeng.springboot.module.product.service.CategoryService;
import com.guoxiaopeng.springboot.module.product.service.ProductService;
import com.guoxiaopeng.springboot.module.product.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** 商品域服务实现 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductInfoMapper productMapper;
    private final ProductImageMapper imageMapper;
    private final ProductCategoryMapper categoryMapper;
    private final MerchantInfoMapper merchantMapper;
    private final CategoryService categoryService;

    @Override
    public PageResult<ProductVO> pageForShop(String keyword, Long categoryId, String sort,
                                             Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<ProductInfo> query = new LambdaQueryWrapper<>();
        query.eq(ProductInfo::getStatus, ProductStatus.ON_SALE.code());
        applyKeyword(query, keyword);
        if (categoryId != null && categoryId > 0) {
            // 选中一级分类时，需要把其下所有子分类的商品一起展示
            List<Long> ids = categoryService.selfAndDescendantIds(categoryId);
            query.in(ProductInfo::getCategoryId, ids);
        }
        applySort(query, sort);
        Page<ProductInfo> page = productMapper.selectPage(
                new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), query);
        return PageResult.ofList(page, this::toVOList);
    }

    @Override
    public PageResult<ProductVO> pageForAdmin(String keyword, Long categoryId, Integer status,
                                              Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<ProductInfo> query = new LambdaQueryWrapper<>();
        if (status != null) {
            query.eq(ProductInfo::getStatus, status);
        }
        applyKeyword(query, keyword);
        if (categoryId != null && categoryId > 0) {
            query.eq(ProductInfo::getCategoryId, categoryId);
        }
        query.orderByDesc(ProductInfo::getCreateTime);
        Page<ProductInfo> page = productMapper.selectPage(
                new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), query);
        return PageResult.ofList(page, this::toVOList);
    }

    @Override
    public PageResult<ProductVO> pageForMerchant(Long merchantId, Integer status, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<ProductInfo> query = new LambdaQueryWrapper<>();
        query.eq(ProductInfo::getMerchantId, merchantId);
        if (status != null) {
            query.eq(ProductInfo::getStatus, status);
        }
        query.orderByDesc(ProductInfo::getCreateTime);
        Page<ProductInfo> page = productMapper.selectPage(
                new Page<>(Validators.pageNum(pageNum), Validators.pageSize(pageSize)), query);
        return PageResult.ofList(page, this::toVOList);
    }

    @Override
    public ProductVO detail(Long productId) {
        ProductInfo product = productMapper.selectById(productId);
        if (product == null) {
            throw BizException.notFound("商品不存在或已下架");
        }
        ProductVO vo = toVO(product);
        vo.setImages(imageMapper.selectList(new LambdaQueryWrapper<ProductImage>()
                        .eq(ProductImage::getProductId, productId)
                        .orderByAsc(ProductImage::getSort))
                .stream().map(ProductImage::getImageUrl).toList());
        if (vo.getImages().isEmpty() && StringUtils.hasText(product.getCoverImg())) {
            vo.setImages(List.of(product.getCoverImg()));
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long merchantId, String name, BigDecimal price, Integer stock,
                       Long categoryId, String imgUrl, String description, List<String> imageList) {
        MerchantInfo merchant = merchantMapper.selectById(merchantId);
        if (merchant == null) {
            throw BizException.notFound("商家不存在");
        }
        if (merchant.getAuditStatus() == null || merchant.getAuditStatus() != AuditStatus.APPROVED.code()) {
            throw BizException.forbidden("店铺尚未通过审核，暂时无法发布商品");
        }
        validateProductForm(name, price, stock, categoryId, imgUrl);

        ProductInfo product = new ProductInfo();
        product.setProductName(name.trim());
        product.setPrice(price);
        product.setStock(stock);
        product.setCategoryId(categoryId);
        product.setMerchantId(merchantId);
        product.setCoverImg(imgUrl.trim());
        product.setDetail(description);
        // 新商品默认待审核，审核通过后才在前台展示
        product.setStatus(ProductStatus.AUDITING.code());
        product.setCreateTime(new Date());
        product.setUpdateTime(new Date());
        productMapper.insert(product);

        saveImages(product.getProductId(), imageList, product.getCoverImg());
        return product.getProductId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long merchantId, Long productId, String name, BigDecimal price, Integer stock,
                       Long categoryId, String imgUrl, String description, List<String> imageList) {
        ProductInfo product = productMapper.selectById(productId);
        if (product == null) {
            throw BizException.notFound("商品不存在");
        }
        if (!Objects.equals(product.getMerchantId(), merchantId)) {
            throw BizException.forbidden("只能修改自己店铺的商品");
        }
        if (name != null) {
            product.setProductName(name.trim());
        }
        if (price != null) {
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                throw BizException.badRequest("商品价格必须大于 0");
            }
            product.setPrice(price);
        }
        if (stock != null) {
            if (stock < 0) {
                throw BizException.badRequest("库存不能为负数");
            }
            product.setStock(stock);
        }
        if (categoryId != null) {
            categoryService.requireExists(categoryId);
            product.setCategoryId(categoryId);
        }
        if (StringUtils.hasText(imgUrl)) {
            product.setCoverImg(imgUrl.trim());
        }
        if (description != null) {
            product.setDetail(description);
        }
        // 修改后重新进入审核，避免商家直接改动线上商品
        product.setStatus(ProductStatus.AUDITING.code());
        product.setUpdateTime(new Date());
        productMapper.updateById(product);

        if (imageList != null) {
            saveImages(productId, imageList, product.getCoverImg());
        }
    }

    @Override
    public void audit(Long productId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw BizException.badRequest("状态值错误，仅支持 0（下架）或 1（上架）");
        }
        ProductInfo product = productMapper.selectById(productId);
        if (product == null) {
            throw BizException.notFound("商品不存在");
        }
        product.setStatus(status == 1 ? ProductStatus.ON_SALE.code() : ProductStatus.OFF.code());
        product.setUpdateTime(new Date());
        productMapper.updateById(product);
    }

    @Override
    public List<ProductVO> recommend(int limit) {
        LambdaQueryWrapper<ProductInfo> query = new LambdaQueryWrapper<>();
        query.eq(ProductInfo::getStatus, ProductStatus.ON_SALE.code())
                .orderByDesc(ProductInfo::getCreateTime)
                .last("LIMIT " + Math.max(1, Math.min(limit, 20)));
        return toVOList(productMapper.selectList(query));
    }

    @Override
    public List<ProductVO> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return toVOList(productMapper.selectBatchIds(ids));
    }

    @Override
    public boolean belongsToMerchant(Long productId, Long merchantId) {
        ProductInfo product = productMapper.selectById(productId);
        return product != null && Objects.equals(product.getMerchantId(), merchantId);
    }

    // ------------------------------------------------------------------
    // 内部工具方法
    // ------------------------------------------------------------------

    private void validateProductForm(String name, BigDecimal price, Integer stock, Long categoryId, String imgUrl) {
        if (!StringUtils.hasText(name)) {
            throw BizException.badRequest("商品名称不能为空");
        }
        if (name.length() > 100) {
            throw BizException.badRequest("商品名称不能超过 100 字");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("商品价格必须大于 0");
        }
        if (stock == null || stock < 0) {
            throw BizException.badRequest("商品库存不能为空且不能为负数");
        }
        if (categoryId == null) {
            throw BizException.badRequest("请选择商品分类");
        }
        categoryService.requireExists(categoryId);
        if (!StringUtils.hasText(imgUrl)) {
            throw BizException.badRequest("请填写商品主图地址");
        }
    }

    private void saveImages(Long productId, List<String> imageList, String coverImg) {
        imageMapper.deleteByProductId(productId);
        List<String> urls = imageList == null ? new ArrayList<>() : imageList.stream()
                .filter(StringUtils::hasText).map(String::trim).toList();
        if (urls.isEmpty() && StringUtils.hasText(coverImg)) {
            urls = List.of(coverImg.trim());
        }
        int sort = 1;
        for (String url : urls) {
            ProductImage image = new ProductImage();
            image.setProductId(productId);
            image.setImageUrl(url);
            image.setSort(sort++);
            image.setCreateTime(new Date());
            imageMapper.insert(image);
        }
    }

    private void applyKeyword(LambdaQueryWrapper<ProductInfo> query, String keyword) {
        if (StringUtils.hasText(keyword)) {
            query.like(ProductInfo::getProductName, keyword.trim());
        }
    }

    private void applySort(LambdaQueryWrapper<ProductInfo> query, String sort) {
        if ("priceAsc".equals(sort)) {
            query.orderByAsc(ProductInfo::getPrice);
        } else if ("priceDesc".equals(sort)) {
            query.orderByDesc(ProductInfo::getPrice);
        } else {
            query.orderByDesc(ProductInfo::getCreateTime);
        }
    }

    /** 列表转换：分类名、商家名一次性批量查询，避免 N+1 */
    private List<ProductVO> toVOList(List<ProductInfo> products) {
        if (products.isEmpty()) {
            return List.of();
        }
        Collection<Long> categoryIds = products.stream().map(ProductInfo::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Collection<Long> merchantIds = products.stream().map(ProductInfo::getMerchantId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> categoryNames = categoryIds.isEmpty() ? Map.of()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(ProductCategory::getCategoryId, ProductCategory::getCategoryName, (a, b) -> a));
        Map<Long, String> merchantNames = merchantIds.isEmpty() ? Map.of()
                : merchantMapper.selectBatchIds(merchantIds).stream()
                .collect(Collectors.toMap(MerchantInfo::getMerchantId, MerchantInfo::getMerchantName, (a, b) -> a));
        return products.stream().map(p -> fillVO(p, categoryNames, merchantNames)).toList();
    }

    private ProductVO toVO(ProductInfo product) {
        return fillVO(product, Map.of(), Map.of());
    }

    private ProductVO fillVO(ProductInfo product, Map<Long, String> categoryNames, Map<Long, String> merchantNames) {
        ProductVO vo = new ProductVO();
        vo.setProductId(product.getProductId());
        vo.setName(product.getProductName());
        vo.setProductName(product.getProductName());
        vo.setPrice(product.getPrice());
        vo.setStock(product.getStock());
        vo.setCategoryId(product.getCategoryId());
        vo.setMerchantId(product.getMerchantId());
        vo.setImgUrl(product.getCoverImg());
        vo.setDescription(product.getDetail());
        vo.setCreateTime(product.getCreateTime());
        vo.setImages(new ArrayList<>());
        vo.applyStatus(product.getStatus());
        // 单条查询时（映射表为空）才回表查询；列表查询走批量映射
        vo.setCategoryName(categoryNames.isEmpty()
                ? categoryName(product.getCategoryId())
                : categoryNames.getOrDefault(product.getCategoryId(), "未分类"));
        vo.setMerchantName(merchantNames.isEmpty()
                ? merchantName(product.getMerchantId())
                : merchantNames.getOrDefault(product.getMerchantId(), "未知商家"));
        return vo;
    }

    private String categoryName(Long categoryId) {
        ProductCategory category = categoryId == null ? null : categoryMapper.selectById(categoryId);
        return category == null ? "未分类" : category.getCategoryName();
    }

    private String merchantName(Long merchantId) {
        MerchantInfo merchant = merchantId == null ? null : merchantMapper.selectById(merchantId);
        return merchant == null ? "未知商家" : merchant.getMerchantName();
    }
}

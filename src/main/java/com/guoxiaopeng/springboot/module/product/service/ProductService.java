package com.guoxiaopeng.springboot.module.product.service;

import com.guoxiaopeng.springboot.common.result.PageResult;
import com.guoxiaopeng.springboot.module.product.vo.ProductVO;

import java.util.List;

/**
 * 商品域服务。
 *
 * <p>按使用场景拆成三类查询：
 * 消费者只看已上架商品，商家看自己的全部商品，管理员看全平台商品。
 */
public interface ProductService {

    /** 商城前台：仅已上架商品 */
    PageResult<ProductVO> pageForShop(String keyword, Long categoryId, String sort,
                                      Integer pageNum, Integer pageSize);

    /** 后台管理：可按状态筛选 */
    PageResult<ProductVO> pageForAdmin(String keyword, Long categoryId, Integer status,
                                       Integer pageNum, Integer pageSize);

    /** 商家后台：只看自己店铺的商品 */
    PageResult<ProductVO> pageForMerchant(Long merchantId, Integer status, Integer pageNum, Integer pageSize);

    ProductVO detail(Long productId);

    /** 商家发布商品 */
    Long create(Long merchantId, String name, java.math.BigDecimal price, Integer stock,
                Long categoryId, String imgUrl, String description, List<String> imageList);

    /** 商家修改商品（修改后自动回到待审核） */
    void update(Long merchantId, Long productId, String name, java.math.BigDecimal price, Integer stock,
                Long categoryId, String imgUrl, String description, List<String> imageList);

    /** 平台审核上下架：status 1=上架，0=下架 */
    void audit(Long productId, Integer status);

    /** 首页推荐：按销量/上架时间取前 N 个 */
    List<ProductVO> recommend(int limit);

    /** 按 ID 批量查询（收藏夹等场景复用） */
    List<ProductVO> findByIds(java.util.Collection<Long> ids);

    /** 商品是否属于该商家 */
    boolean belongsToMerchant(Long productId, Long merchantId);
}

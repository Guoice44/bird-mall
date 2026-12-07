package com.guoxiaopeng.springboot.common.result;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.function.Function;

/**
 * 分页响应体。
 *
 * <p>前端期望的结构是 {@code {total, list, pageNum, pageSize}}，
 * 这里把 MyBatis-Plus 的 {@link IPage} 统一转换，避免每个接口自己算偏移量。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    private long total;
    private List<T> list;
    private long pageNum;
    private long pageSize;

    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page.getTotal(), page.getRecords(), page.getCurrent(), page.getSize());
    }

    /**
     * 分页对象转换：数据库实体 -> 视图对象（逐条转换）。
     */
    public static <S, T> PageResult<T> of(IPage<S> page, Function<S, T> mapper) {
        return new PageResult<>(page.getTotal(), page.getRecords().stream().map(mapper).toList(),
                page.getCurrent(), page.getSize());
    }

    /**
     * 批量转换：适用于需要一次性批量查关联表（分类名、商家名）的场景，避免 N+1 查询。
     */
    public static <S, T> PageResult<T> ofList(IPage<S> page, Function<java.util.List<S>, java.util.List<T>> mapper) {
        return new PageResult<>(page.getTotal(), mapper.apply(page.getRecords()),
                page.getCurrent(), page.getSize());
    }

    public static <T> PageResult<T> of(long total, List<T> list, long pageNum, long pageSize) {
        return new PageResult<>(total, list, pageNum, pageSize);
    }
}

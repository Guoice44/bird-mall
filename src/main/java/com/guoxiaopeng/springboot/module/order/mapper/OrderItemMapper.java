package com.guoxiaopeng.springboot.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guoxiaopeng.springboot.module.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/** 订单明细数据访问层 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}

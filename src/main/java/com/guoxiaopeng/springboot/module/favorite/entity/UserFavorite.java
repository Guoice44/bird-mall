package com.guoxiaopeng.springboot.module.favorite.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/** 用户收藏（user_favorite） */
@Data
@TableName("user_favorite")
public class UserFavorite {

    @TableId(value = "favorite_id", type = IdType.AUTO)
    private Long favoriteId;

    private Long userId;

    private Long productId;

    private Date createTime;
}

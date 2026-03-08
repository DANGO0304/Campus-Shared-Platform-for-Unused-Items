package com.campus.share.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.share.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
    @Select("SELECT COUNT(*) FROM favorite WHERE item_id = #{itemId}")
    int countByItemId(@Param("itemId") Long itemId);
}
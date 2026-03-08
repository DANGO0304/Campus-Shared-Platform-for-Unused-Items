package com.campus.share.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.share.entity.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ItemMapper extends BaseMapper<Item> {
    // 增加浏览量
    @Update("UPDATE item SET view_count = view_count + 1 WHERE id = #{itemId}")
    void incrementViewCount(Long itemId);
}
package com.campus.share.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.share.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
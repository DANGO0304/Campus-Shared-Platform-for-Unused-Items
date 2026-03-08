package com.campus.share.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.share.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Update("UPDATE message SET is_read = 1, read_time = NOW() " +
            "WHERE receiver_id = #{receiverId} AND sender_id = #{senderId} AND is_read = 0")
    int markAsRead(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    @Update("UPDATE message SET is_read = 1, read_time = NOW() " +
            "WHERE id = #{messageId} AND receiver_id = #{receiverId}")
    int markMessageAsRead(@Param("messageId") Long messageId, @Param("receiverId") Long receiverId);
}
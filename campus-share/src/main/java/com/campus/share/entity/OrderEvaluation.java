package com.campus.share.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("order_evaluation")
public class OrderEvaluation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long evaluatorId;      // 评价人
    private Long evaluatedId;       // 被评价人
    private Integer rating;         // 评分 1-5
    private String content;         // 评语
    private LocalDateTime createTime;
}
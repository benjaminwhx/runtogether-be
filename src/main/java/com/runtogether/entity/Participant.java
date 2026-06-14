package com.runtogether.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("participant")
public class Participant {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long activityId;
    private Long userId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime joinedAt;
}

package com.smartfire.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification_record")
public class NotificationRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String notificationType;
    private Long relatedId;
    private String recipientType;
    private Long recipientId;
    private String recipientName;
    private String channel;
    private String title;
    private String content;
    private Boolean isSent;
    private LocalDateTime sentTime;
    private Boolean isRead;
    private LocalDateTime readTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

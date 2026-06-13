package com.smartfire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartfire.common.Result;
import com.smartfire.entity.NotificationRecord;
import com.smartfire.mapper.NotificationRecordMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

    @Resource
    private NotificationRecordMapper notificationRecordMapper;

    @GetMapping("/list")
    public Result<List<NotificationRecord>> listNotifications(
            @RequestParam(required = false) String recipientType,
            @RequestParam(required = false) Long recipientId,
            @RequestParam(required = false) String notificationType,
            @RequestParam(required = false) Boolean isRead) {
        LambdaQueryWrapper<NotificationRecord> wrapper = new LambdaQueryWrapper<NotificationRecord>()
                .eq(recipientType != null, NotificationRecord::getRecipientType, recipientType)
                .eq(recipientId != null, NotificationRecord::getRecipientId, recipientId)
                .eq(notificationType != null, NotificationRecord::getNotificationType, notificationType)
                .eq(isRead != null, NotificationRecord::getIsRead, isRead)
                .orderByDesc(NotificationRecord::getCreateTime);
        return Result.ok(notificationRecordMapper.selectList(wrapper));
    }

    @PutMapping("/{id}/read")
    public Result<String> markAsRead(@PathVariable Long id) {
        NotificationRecord record = notificationRecordMapper.selectById(id);
        if (record != null) {
            record.setIsRead(true);
            notificationRecordMapper.updateById(record);
        }
        return Result.ok("Notification marked as read");
    }
}

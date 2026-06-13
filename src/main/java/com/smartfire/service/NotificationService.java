package com.smartfire.service;

import com.alibaba.fastjson.JSON;
import com.smartfire.entity.NotificationRecord;
import com.smartfire.mapper.NotificationRecordMapper;
import com.smartfire.websocket.NotificationWebSocket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class NotificationService {

    @Resource
    private NotificationRecordMapper notificationRecordMapper;

    public void sendNotification(String notificationType, Long relatedId,
                                  String recipientType, Long recipientId,
                                  String recipientName, String title, String content) {
        NotificationRecord record = new NotificationRecord();
        record.setNotificationType(notificationType);
        record.setRelatedId(relatedId);
        record.setRecipientType(recipientType);
        record.setRecipientId(recipientId);
        record.setRecipientName(recipientName);
        record.setChannel("websocket");
        record.setTitle(title);
        record.setContent(content);
        record.setIsSent(false);
        record.setIsRead(false);
        notificationRecordMapper.insert(record);

        Map<String, Object> message = new HashMap<>();
        message.put("type", notificationType);
        message.put("relatedId", relatedId);
        message.put("title", title);
        message.put("content", content);
        message.put("recipientType", recipientType);
        message.put("timestamp", LocalDateTime.now().toString());

        String jsonMessage = JSON.toJSONString(message);

        String clientId = recipientType + "_" + recipientId;
        NotificationWebSocket.sendToClient(clientId, jsonMessage);

        NotificationWebSocket.broadcast(jsonMessage);

        record.setIsSent(true);
        record.setSentTime(LocalDateTime.now());
        notificationRecordMapper.updateById(record);

        log.info("Notification sent: type={}, recipient={}/{}, title={}", notificationType, recipientType, recipientId, title);
    }

    public void sendWarningNotification(Long warningId, Integer warningLevel, String description,
                                         Long buildingId, String buildingName) {
        String title = String.format("消防预警 [级别%d] - %s", warningLevel, buildingName);
        sendNotification("warning", warningId, "property", buildingId, buildingName, title, description);
        sendNotification("warning", warningId, "fire_department", buildingId, buildingName, title, description);
    }

    public void sendWorkOrderNotification(Long orderId, String orderType, String title,
                                           String recipientType, Long recipientId, String recipientName) {
        String fullTitle = String.format("新工单 [%s] - %s", orderType, title);
        sendNotification("work_order", orderId, recipientType, recipientId, recipientName, fullTitle, title);
    }

    public void sendEscalationNotification(Long warningId, String reason, Long buildingId) {
        String title = "预警升级通知 - 区域指挥中心";
        String content = String.format("预警ID:%d已超时未响应，自动升级至区域指挥中心。原因：%s", warningId, reason);
        sendNotification("escalation", warningId, "fire_department", 0L, "区域指挥中心", title, content);
    }

    public void sendLaneViolationNotification(Long violationId, String plateNumber, String location) {
        String title = "消防通道违停告警";
        String content = String.format("车牌号 %s 在 %s 违停，占用消防通道", plateNumber, location);
        sendNotification("lane_violation", violationId, "property", 0L, "物业管理", title, content);
        sendNotification("lane_violation", violationId, "vehicle_owner", 0L, plateNumber, title, content);
    }

    public void sendEnforcementNotification(Long violationId, String plateNumber, String location) {
        String title = "违停超时上报 - 消防执法部门";
        String content = String.format("车牌号 %s 在 %s 违停超时30分钟未移车，已上报消防执法部门", plateNumber, location);
        sendNotification("enforcement", violationId, "fire_department", 0L, "消防执法部门", title, content);
    }
}

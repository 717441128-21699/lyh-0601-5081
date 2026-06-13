package com.smartfire.websocket;

import lombok.extern.slf4j.Slf4j;
import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@ServerEndpoint("/ws/notification/{clientId}")
public class NotificationWebSocket {

    private static final ConcurrentHashMap<String, Session> SESSION_MAP = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("clientId") String clientId) {
        SESSION_MAP.put(clientId, session);
        log.info("WebSocket connected: {}", clientId);
    }

    @OnClose
    public void onClose(@PathParam("clientId") String clientId) {
        SESSION_MAP.remove(clientId);
        log.info("WebSocket disconnected: {}", clientId);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket error", error);
    }

    @OnMessage
    public void onMessage(String message, @PathParam("clientId") String clientId) {
        log.info("Received message from {}: {}", clientId, message);
    }

    public static void sendToClient(String clientId, String message) {
        Session session = SESSION_MAP.get(clientId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                log.error("Failed to send message to {}", clientId, e);
            }
        }
    }

    public static void broadcast(String message) {
        SESSION_MAP.values().forEach(session -> {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    log.error("Failed to broadcast message", e);
                }
            }
        });
    }

    public static boolean isOnline(String clientId) {
        return SESSION_MAP.containsKey(clientId);
    }
}

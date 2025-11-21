package cn.dlmpx.mcp.server.websocket;

import cn.dlmpx.mcp.protocol.*;
import cn.dlmpx.mcp.server.handler.MessageDispatcher;
import cn.dlmpx.mcp.protocol.JsonUtil;
import cn.dlmpx.mcp.protocol.McpMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

/**
 * @author dlmpx
 * @description WebSocket Handler（核心逻辑）
 * @date 2025/11/21 15:57
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class McpWebSocketHandler implements WebSocketHandler {

    private final MessageDispatcher dispatcher;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        log.info("[WS] 客户端已连接: {}", session.getId());
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) {
        try {
            String raw = message.getPayload().toString();
            log.info("[WS] 收到消息: {}", raw);

            McpMessage msg = JsonUtil.fromJson(raw, McpMessage.class);

            String responseJson = dispatcher.dispatch(raw);

            if (responseJson != null) {
                session.sendMessage(new TextMessage(responseJson));
            }
        } catch (Exception e) {
            log.error("[WS] 消息处理异常", e);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("[WS] 传输错误", exception);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        log.info("[WS] 客户端断开连接: {}", session.getId());
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
}

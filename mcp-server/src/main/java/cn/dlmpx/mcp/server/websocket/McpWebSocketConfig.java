package cn.dlmpx.mcp.server.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

/**
 * @author dlmpx
 * @description WebSocket 配置（开启 WebSocket）
 * @date 2025/11/21 15:57
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class McpWebSocketConfig implements WebSocketConfigurer {

    private final McpWebSocketHandler handler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/mcp")
                .setAllowedOrigins("*");
    }
}

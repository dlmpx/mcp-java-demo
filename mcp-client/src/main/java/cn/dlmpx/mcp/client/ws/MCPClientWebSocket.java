package cn.dlmpx.mcp.client.ws;

import cn.dlmpx.mcp.protocol.*;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Component
public class MCPClientWebSocket extends TextWebSocketHandler {

    private final StandardWebSocketClient client;
    private final AtomicBoolean started = new AtomicBoolean(false);
    private WebSocketSession session;

    @Autowired
    public MCPClientWebSocket(StandardWebSocketClient client) {
        this.client = client;
    }

    @PostConstruct
    public void connect() {
        if (started.compareAndSet(false, true)) {
            try {
                log.info("Starting MCP Client WebSocket connection…");
                client.doHandshake(this, "ws://localhost:8090/mcp");
            } catch (Exception e) {
                log.error("WebSocket connect failed", e);
            }
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        this.session = session;
        log.info("WebSocket connected!");

        // Step 1: IDENTIFY
        identify();
    }

    private void identify() throws Exception {
        McpRequest req = MessageFactory.newRequest(McpMethod.IDENTIFY, "");
        send(req);

        log.info(">>> Sent: IDENTIFY");
    }

    private void listTools() throws Exception {
        McpRequest req = MessageFactory.newRequest(McpMethod.LIST_TOOLS, "");
        send(req);

        log.info(">>> Sent: LIST_TOOLS");
    }

    private void callEchoTool() throws Exception {
        McpToolCall mcpToolCall = new McpToolCall();
        mcpToolCall.setTool("echo");
        var arguments = new HashMap<String, String>();
        arguments.put("text", "这是一个参数");
        mcpToolCall.setArguments(arguments);
        McpRequest req = MessageFactory.newRequest(McpMethod.CALL_TOOL, mcpToolCall);
        send(req);

        log.info(">>> Sent: TOOL CALL: echo");
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.info("<<< Received: {}", message.getPayload());

        McpResponse msg = JsonUtil.fromJson(message.getPayload(), McpResponse.class);


        switch (msg.getMethod()) {

            case IDENTIFY -> {
                log.info("Server accepted identify. Now requesting tool list…");
                listTools();
            }

            case LIST_TOOLS -> {
                log.info("Tools received: {}", msg.getResult());
                callEchoTool();
            }

            case CALL_TOOL -> {
                var mcpToolResult = JsonUtil.fromJson(JsonUtil.toJson(msg.getResult()), McpToolResult.class);
                var tool = mcpToolResult.getTool();
                var result = mcpToolResult.getResult();
                log.info("Tool [{}] result received: {}", tool,result);
            }

            default -> log.warn("Unhandled message type: {}", msg.getType());
        }
    }

    private void send(Object obj) throws Exception {
        session.sendMessage(new TextMessage(JsonUtil.toJson(obj)));
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket transport error", exception);
    }
}

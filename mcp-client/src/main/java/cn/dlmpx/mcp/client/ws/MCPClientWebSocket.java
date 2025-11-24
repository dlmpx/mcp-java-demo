package cn.dlmpx.mcp.client.ws;

import cn.dlmpx.mcp.protocol.message.McpMessage;
import cn.dlmpx.mcp.protocol.message.common.McpError;
import cn.dlmpx.mcp.protocol.message.common.McpRequest;
import cn.dlmpx.mcp.protocol.message.common.McpResponse;
import cn.dlmpx.mcp.protocol.message.enums.McpMethod;
import cn.dlmpx.mcp.protocol.message.enums.MessageType;
import cn.dlmpx.mcp.protocol.tool.message.McpToolCall;
import cn.dlmpx.mcp.protocol.tool.message.McpToolResult;
import cn.dlmpx.mcp.protocol.util.JsonUtil;
import cn.dlmpx.mcp.protocol.util.MessageFactory;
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
//        mcpToolCall.setTool("echo");
        mcpToolCall.setTool("sadasdasda");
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

        McpMessage msg = JsonUtil.fromJson(message.getPayload(), McpMessage.class);

        if (msg.getType().equals(MessageType.RESPONSE)) {
            McpResponse rep = JsonUtil.fromJson(message.getPayload(), McpResponse.class);
            switch (rep.getMethod()) {

                case IDENTIFY -> {
                    log.info("Server accepted identify. Now requesting tool list…");
                    listTools();
                }

                case LIST_TOOLS -> {
                    log.info("Tools received: {}", rep.getResult());
                    callEchoTool();
                }

                case CALL_TOOL -> {
                    var mcpToolResult = JsonUtil.fromJson(JsonUtil.toJson(rep.getResult()), McpToolResult.class);
                    var tool = mcpToolResult.getTool();
                    var result = mcpToolResult.getResult();
                    log.info("Tool [{}] result received: {}", tool, result);
                }

                default -> log.warn("Unhandled message method: [{}] result: [{}]", rep.getMethod(), rep.getResult());
            }
        } else if (msg.getType().equals(MessageType.ERROR)) {
            McpError err = JsonUtil.fromJson(message.getPayload(), McpError.class);
            log.warn("[{}] code: [{}] message: [{}] data: [{}]", err.getType(), err.getCode(), err.getMessage(), err.getData());
        } else if (msg.getType().equals(MessageType.CALL)) {
            log.warn("[{}] 不处理", msg.getType());
        } else {
            log.warn("Unhandled message type: [{}]", msg.getType());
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

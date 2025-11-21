package cn.dlmpx.mcp.server.handler;

import cn.dlmpx.mcp.protocol.*;
import cn.dlmpx.mcp.server.model.ListToolsResult;
import cn.dlmpx.mcp.server.tool.ToolRegistry;
import cn.dlmpx.mcp.protocol.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author dlmpx
 * @description 消息分发器（根据 method 决定调用逻辑）
 * @date 2025/11/21 15:58
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageDispatcher {

    private final ToolRegistry toolRegistry;

    /**
     * 接受原始 JSON 文本，反序列化后进行处理
     */
    public String dispatch(String rawJson) {
        McpMessage base = JsonUtil.fromJson(rawJson, McpMessage.class);

        return switch (base.getType()) {
            case CALL -> handleCall(rawJson, base.getId());
            case RESPONSE -> null;  // demo 不处理客户端响应
            case ERROR -> null;
        };
    }


    private String handleCall(String rawJson, String id) {
        McpRequest request = JsonUtil.fromJson(rawJson, McpRequest.class);

        return switch (request.getMethod()) {

            case "identify" -> {
                var resp = MessageFactory.newResponse(id,
                        "mcp-java-server");
                yield JsonUtil.toJson(resp);
            }

            case "list_tools" -> {
                var resp = MessageFactory.newResponse(id,
                        new ListToolsResult(toolRegistry.listTools()));
                yield JsonUtil.toJson(resp);
            }

            case "call_tool" -> {
                // 参数转为 McpToolCall
                McpToolCall call = JsonUtil.fromJson(
                        JsonUtil.toJson(request.getParams()),
                        McpToolCall.class
                );

                var tool = toolRegistry.get(call.getTool());
                if (tool == null) {
                    var err = MessageFactory.newError(id, 404,
                            "Tool not found: " + call.getTool(), null);
                    yield JsonUtil.toJson(err);
                }

                Object result = tool.execute(call.getArguments());

                var resp = MessageFactory.newResponse(id,
                        new McpToolResult(call.getTool(), result));

                yield JsonUtil.toJson(resp);
            }

            default -> {
                var err = MessageFactory.newError(id, 400,
                        "Unknown method: " + request.getMethod(), null);
                yield JsonUtil.toJson(err);
            }
        };
    }
}

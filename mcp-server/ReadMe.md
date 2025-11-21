下面给出一个 **可直接运行的 MCP Server（Spring Boot 3.3 + Java 21）WebSocket 完整实现**，包含：

* `/mcp` WebSocket 端点
* 消息解析/分发
* 工具注册机制（McpTool 接口 + ToolRegistry）
* Demo 工具：`EchoTool`
* 支持 MCP 常用方法：

    * `identify`
    * `list_tools`
    * `call_tool`

整个代码是最小可运行版，你将它放到：

`mcp-server/src/main/java/com/example/mcp/server/`

即可运行。

---

# 🔥 **最终结构（建议）**

```
mcp-server/
└── src/main/java/com/example/mcp/server/
    ├── McpServerApplication.java
    ├── websocket/
    │   ├── McpWebSocketConfig.java
    │   ├── McpWebSocketHandler.java
    ├── handler/
    │   └── MessageDispatcher.java
    ├── tool/
    │   ├── McpTool.java
    │   ├── ToolRegistry.java
    │   └── EchoTool.java
    └── model/
        └── ListToolsResult.java
```

---

# 🚀 1. McpServerApplication.java（Spring Boot 主入口）

```java
package com.example.mcp.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class McpServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
    }
}
```

---

# 🚀 2. WebSocket 配置（开启 WebSocket）

`websocket/McpWebSocketConfig.java`

```java
package com.example.mcp.server.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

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
```

---

# 🚀 3. WebSocket Handler（核心逻辑）

`websocket/McpWebSocketHandler.java`

```java
package com.example.mcp.server.websocket;

import com.example.mcp.protocol.*;
import com.example.mcp.server.handler.MessageDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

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
```

---

# 🚀 4. 消息分发器（根据 method 决定调用逻辑）

`handler/MessageDispatcher.java`

```java
package com.example.mcp.server.handler;

import com.example.mcp.protocol.*;
import com.example.mcp.server.model.ListToolsResult;
import com.example.mcp.server.tool.ToolRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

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
```

---

# 🚀 5. 工具接口

`tool/McpTool.java`

```java
package com.example.mcp.server.tool;

public interface McpTool {

    String name();

    /**
     * 执行工具逻辑
     * @param args 参数对象（通常是 Map 或 DTO）
     */
    Object execute(Object args);
}
```

---

# 🚀 6. 工具注册中心

`tool/ToolRegistry.java`

```java
package com.example.mcp.server.tool;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class ToolRegistry {

    private final List<McpTool> tools;   // Spring 自动注入所有工具实现类
    private final Map<String, McpTool> map = new HashMap<>();

    @PostConstruct
    public void init() {
        for (McpTool t : tools) {
            map.put(t.name(), t);
        }
    }

    public McpTool get(String name) {
        return map.get(name);
    }

    public List<String> listTools() {
        return new ArrayList<>(map.keySet());
    }
}
```

---

# 🚀 7. EchoTool 示例（Demo 工具）

`tool/EchoTool.java`

```java
package com.example.mcp.server.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class EchoTool implements McpTool {

    @Override
    public String name() {
        return "echo";
    }

    /**
     * args: {"text": "..."}
     */
    @Override
    public Object execute(Object args) {
        Map<String, Object> map = (Map<String, Object>) args;
        String text = (String) map.get("text");
        return "Echo: " + text;
    }
}
```

---

# 🚀 8. list_tools 的返回模型

`model/ListToolsResult.java`

```java
package com.example.mcp.server.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ListToolsResult {
    private List<String> tools;
}
```

---

# 🎉 至此，Server 端已经完全具备 MCP 运行能力！

* 支持 WebSocket `/mcp`
* 支持 message 解析
* 支持 identify
* 支持 list_tools
* 支持 call_tool
* 已注册 echo 工具

你可以直接启动：

```
mvn spring-boot:run
```

---

# ✔ 下一步（你可以选择）

## A. **Client 端 WebSocket 完整代码（自动调用：identify → list_tools → echo）**

## B. **增加更多工具示例（calculator、weather、file_reader）**

## C. **支持批量调用、消息顺序控制、心跳 ping/pong**

## D. **改为 JSON-RPC 2.0 兼容框架**

告诉我你要继续哪一部分？

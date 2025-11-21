下面给你提供一套 **可直接使用、结构清晰、适配 MCP（Model Context Protocol）Demo** 的
**shared-protocol 模块全部 Java 代码模板**。

包含：

* `McpMessage`（基础消息）
* `McpRequest`
* `McpResponse`
* `McpError`
* `MessageType`（枚举）
* `McpToolCall`（工具调用）
* `McpToolResult`
* `JsonUtil`（序列化/反序列化）
* 基本异常类

全部 Java 21 + Jackson + Lombok。

你把下面代码复制到：

`shared-protocol/src/main/java/com/example/mcp/protocol/`

即可构建完整的 shared-protocol 模块。

---

# 📌 1. MessageType.java

```java
package com.example.mcp.protocol;

public enum MessageType {
    CALL,        // 客户端或服务器发起调用
    RESPONSE,    // 返回结果
    ERROR        // 错误响应
}
```

---

# 📌 2. McpMessage.java（所有消息的基础类）

```java
package com.example.mcp.protocol;

import lombok.Data;

@Data
public class McpMessage {
    private String id;            // 消息唯一 ID
    private MessageType type;     // CALL / RESPONSE / ERROR
}
```

---

# 📌 3. McpRequest.java（"CALL" 类型的消息）

```java
package com.example.mcp.protocol;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class McpRequest extends McpMessage {

    /** 调用的方法，比如：
     *  identify
     *  list_tools
     *  call_tool
     */
    private String method;

    /**
     * 请求参数（通用 Map）
     */
    private Object params;

    public McpRequest() {
        this.setType(MessageType.CALL);
    }
}
```

---

# 📌 4. McpResponse.java（成功响应）

```java
package com.example.mcp.protocol;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class McpResponse extends McpMessage {

    /**
     * 成功时返回的数据（任意结构）
     */
    private Object result;

    public McpResponse() {
        this.setType(MessageType.RESPONSE);
    }
}
```

---

# 📌 5. McpError.java（错误响应）

```java
package com.example.mcp.protocol;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class McpError extends McpMessage {

    private int code;
    private String message;
    private Object data;

    public McpError() {
        this.setType(MessageType.ERROR);
    }
}
```

---

# 📌 6. 工具调用：McpToolCall.java

```java
package com.example.mcp.protocol;

import lombok.Data;

/**
 * 用于 call_tool 方法的参数
 * {
 *   "tool": "echo",
 *   "arguments": { "text": "hello" }
 * }
 */
@Data
public class McpToolCall {
    private String tool;
    private Object arguments;
}
```

---

# 📌 7. 工具返回：McpToolResult.java

```java
package com.example.mcp.protocol;

import lombok.Data;

/**
 * 用于工具执行后的结构化返回
 */
@Data
public class McpToolResult {
    private String tool;
    private Object result;
}
```

---

# 📌 8. JsonUtil.java（强力序列化工具）

```java
package com.example.mcp.protocol;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static String toJson(Object obj) {
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return MAPPER.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }
}
```

---

# 📌 9. ProtocolException.java

```java
package com.example.mcp.protocol;

public class ProtocolException extends RuntimeException {
    public ProtocolException(String message) {
        super(message);
    }
    public ProtocolException(String message, Throwable t) {
        super(message, t);
    }
}
```

---

# 📌 10. Optional：一些方便构建消息的工厂类（推荐）

```java
package com.example.mcp.protocol;

import java.util.UUID;

public class MessageFactory {

    public static McpRequest newRequest(String method, Object params) {
        McpRequest req = new McpRequest();
        req.setId(UUID.randomUUID().toString());
        req.setMethod(method);
        req.setParams(params);
        return req;
    }

    public static McpResponse newResponse(String id, Object result) {
        McpResponse resp = new McpResponse();
        resp.setId(id);
        resp.setResult(result);
        return resp;
    }

    public static McpError newError(String id, int code, String msg, Object data) {
        McpError err = new McpError();
        err.setId(id);
        err.setCode(code);
        err.setMessage(msg);
        err.setData(data);
        return err;
    }
}
```

---

# 🎉 至此 shared-protocol 模块已经具备完整 MCP 消息闭环！

* request
* response
* error
* tool 调用与结果
* 序列化/反序列化
* 消息工厂

这套协议可直接被 **mcp-server 和 mcp-client** 使用。

---

# 下一步（你可以继续要我生成）

## A. **MCP Server 的 WebSocket 完整代码（带工具注册与 echo 工具）**

## B. **MCP Client 的 WebSocket 客户端 Demo（自动调用 echo）**

## C. **工具机制的抽象接口 + 注册中心代码**

## D. **完整可运行示例（server + client）**

你希望我继续生成哪一部分？

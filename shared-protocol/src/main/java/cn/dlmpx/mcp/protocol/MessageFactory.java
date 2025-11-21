package cn.dlmpx.mcp.protocol;

import java.util.UUID;

/**
 * @author dlmpx
 * @description 构建消息的工厂类
 * @date 2025/11/21 15:14
 */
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

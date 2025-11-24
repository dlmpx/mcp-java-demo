package cn.dlmpx.mcp.protocol.util;

import cn.dlmpx.mcp.protocol.message.enums.McpMethod;
import cn.dlmpx.mcp.protocol.message.common.McpError;
import cn.dlmpx.mcp.protocol.message.common.McpRequest;
import cn.dlmpx.mcp.protocol.message.common.McpResponse;

import java.util.UUID;

/**
 * @author dlmpx
 * @description 构建消息的工厂类
 * @date 2025/11/21 15:14
 */
public class MessageFactory {

    public static McpRequest newRequest(McpMethod method, Object params) {
        McpRequest req = new McpRequest();
        req.setId(UUID.randomUUID().toString());
        req.setMethod(method);
        req.setParams(params);
        return req;
    }

    public static McpResponse newResponse(String id, McpMethod method, Object result) {
        McpResponse resp = new McpResponse();
        resp.setId(id);
        resp.setMethod(method);
        resp.setResult(result);
        return resp;
    }

    public static McpResponse newResponse(McpRequest req, Object result) {
        McpResponse resp = new McpResponse();
        resp.setId(req.getId());
        resp.setMethod(req.getMethod());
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

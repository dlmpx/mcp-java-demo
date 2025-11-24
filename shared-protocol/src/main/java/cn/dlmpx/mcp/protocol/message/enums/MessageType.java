package cn.dlmpx.mcp.protocol.message.enums;

public enum MessageType {
    CALL,        // 客户端或服务器发起调用
    RESPONSE,    // 返回结果
    ERROR        // 错误响应
}
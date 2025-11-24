package cn.dlmpx.mcp.protocol;

public enum ResultType {
    IDENTIFY_RESULT,        // 客户端或服务器发起调用
    LIST_TOOLS_RESULT,    // 返回结果
    TOOL_RESULT        // 错误响应
}
package cn.dlmpx.mcp.protocol;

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

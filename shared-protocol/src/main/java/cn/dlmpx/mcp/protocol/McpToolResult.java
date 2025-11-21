package cn.dlmpx.mcp.protocol;

import lombok.Data;

/**
 * 用于工具执行后的结构化返回
 */
@Data
public class McpToolResult {
    private String tool;
    private Object result;
}

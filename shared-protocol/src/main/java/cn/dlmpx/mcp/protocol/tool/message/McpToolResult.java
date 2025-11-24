package cn.dlmpx.mcp.protocol.tool.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用于工具执行后的结构化返回
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class McpToolResult {
    private String tool;
    private Object result;

}

package cn.dlmpx.mcp.server.tool;

/**
 * @author dlmpx
 * @description 工具接口
 * @date 2025/11/21 15:58
 */
public interface McpTool {

    String name();

    /**
     * 执行工具逻辑
     * @param args 参数对象（通常是 Map 或 DTO）
     */
    Object execute(Object args);
}

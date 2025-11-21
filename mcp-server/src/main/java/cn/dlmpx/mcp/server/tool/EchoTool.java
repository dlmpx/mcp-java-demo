package cn.dlmpx.mcp.server.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author dlmpx
 * @description EchoTool 示例（Demo 工具）
 * @date 2025/11/21 15:59
 */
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

package cn.dlmpx.mcp.server.tool;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author dlmpx
 * @description 工具注册中心
 * @date 2025/11/21 15:58
 */
@Component
@RequiredArgsConstructor
public class ToolRegistry {

    private final List<McpTool> tools;   // Spring 自动注入所有工具实现类
    private final Map<String, McpTool> map = new HashMap<>();

    @PostConstruct
    public void init() {
        for (McpTool t : tools) {
            map.put(t.name(), t);
        }
    }

    public McpTool get(String name) {
        return map.get(name);
    }

    public List<String> listTools() {
        return new ArrayList<>(map.keySet());
    }
}

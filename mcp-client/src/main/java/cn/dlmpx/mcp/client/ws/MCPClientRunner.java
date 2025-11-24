package cn.dlmpx.mcp.client.ws;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class MCPClientRunner {

    @PostConstruct
    public void init() {
        System.out.println("MCP客户端启动。连接MCP服务器......");
    }
}

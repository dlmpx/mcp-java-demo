package cn.dlmpx.mcp.server.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * @author dlmpx
 * @description list_tools 的返回模型
 * @date 2025/11/21 15:59
 */
@Data
@AllArgsConstructor
public class ListToolsResult {
    private List<String> tools;
}

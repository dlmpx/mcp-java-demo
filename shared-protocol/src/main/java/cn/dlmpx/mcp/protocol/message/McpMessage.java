package cn.dlmpx.mcp.protocol.message;

import cn.dlmpx.mcp.protocol.message.enums.McpMethod;
import cn.dlmpx.mcp.protocol.message.enums.MessageType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/**
 * @author dlmpx
 * @description 所有消息的基础类
 * @date 2025/11/21 15:04
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class McpMessage {
    private String id;            // 消息唯一 ID
    private MessageType type;     // CALL / RESPONSE / ERROR
    /** 调用的方法，比如：
     *  identify
     *  list_tools
     *  call_tool
     */
    private McpMethod method;
}
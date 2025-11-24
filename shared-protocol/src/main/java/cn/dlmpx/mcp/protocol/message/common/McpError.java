package cn.dlmpx.mcp.protocol.message.common;

import cn.dlmpx.mcp.protocol.message.enums.MessageType;
import cn.dlmpx.mcp.protocol.message.McpMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author dlmpx
 * @description 错误响应
 * @date 2025/11/21 15:07
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class McpError extends McpMessage {

    private int code;
    private String message;
    private Object data;

    public McpError() {
        this.setType(MessageType.ERROR);
    }
}
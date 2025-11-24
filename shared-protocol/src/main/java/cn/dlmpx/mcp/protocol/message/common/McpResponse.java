package cn.dlmpx.mcp.protocol.message.common;

import cn.dlmpx.mcp.protocol.message.enums.MessageType;
import cn.dlmpx.mcp.protocol.message.McpMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author dlmpx
 * @description 成功响应
 * @date 2025/11/21 15:07
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class McpResponse extends McpMessage {

    /**
     * 成功时返回的数据（任意结构）
     */
    private Object result;

    public McpResponse() {
        this.setType(MessageType.RESPONSE);
    }
}
package cn.dlmpx.mcp.protocol;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author dlmpx
 * @description "CALL" 类型的消息
 * @date 2025/11/21 15:08
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class McpRequest extends McpMessage {

    /** 调用的方法，比如：
     *  identify
     *  list_tools
     *  call_tool
     */
    private String method;

    /**
     * 请求参数（通用 Map）
     */
    private Object params;

    public McpRequest() {
        this.setType(MessageType.CALL);
    }
}
package cn.dlmpx.mcp.protocol.message.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum McpMethod {

    IDENTIFY("identify"),
    LIST_TOOLS("list_tools"),
    CALL_TOOL("call_tool");

    private final String value;

    McpMethod(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}

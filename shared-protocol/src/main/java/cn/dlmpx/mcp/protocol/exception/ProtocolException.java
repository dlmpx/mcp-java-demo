package cn.dlmpx.mcp.protocol.exception;

public class ProtocolException extends RuntimeException {
    public ProtocolException(String message) {
        super(message);
    }
    public ProtocolException(String message, Throwable t) {
        super(message, t);
    }
}

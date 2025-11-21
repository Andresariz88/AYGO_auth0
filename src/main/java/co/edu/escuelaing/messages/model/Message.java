package co.edu.escuelaing.messages.model;

public class Message {
    private String message;
    private String clientIp;
    private long timestamp;

    public Message(String message, String clientIp, long timestamp) {
        this.message = message;
        this.clientIp = clientIp;
        this.timestamp = timestamp;
    }

    public String getMessage() { return message; }
    public String getClientIp() { return clientIp; }
    public long getTimestamp() { return timestamp; }
}
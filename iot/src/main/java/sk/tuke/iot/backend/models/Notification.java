package sk.tuke.iot.backend.models;

public class Notification {
    private int id;
    private String type;  // "low_stock", "spoiled", "climate_warning"
    private String message;
    private Integer shelfId;  //  null
    private String severity;  // "info", "warning", "critical"
    private boolean isRead;
    private String createdAt;


    public Notification() {}


    public Notification(int id, String type, String message, Integer shelfId,
                        String severity, boolean isRead, String createdAt) {
        this.id = id;
        this.type = type;
        this.message = message;
        this.shelfId = shelfId;
        this.severity = severity;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Integer getShelfId() { return shelfId; }
    public void setShelfId(Integer shelfId) { this.shelfId = shelfId; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
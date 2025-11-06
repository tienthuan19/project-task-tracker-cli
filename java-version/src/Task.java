

import java.time.Instant;

public class Task {
    private int id;
    private String description;
    private String status; // "todo", "in-progress", "done"
    private String createdAt;
    private String updatedAt;

    // Constructor để tạo task mới
    public Task(int id, String description) {
        this.id = id;
        this.description = description;
        this.status = "todo"; 
        String now = Instant.now().toString();
        this.createdAt = now;
        this.updatedAt = now;
    }
    
    // --- Getters ---
    public int getId() { return id; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }

    // --- Setters ---
    public void setId(int id) { this.id = id; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        String statusLabel = String.format("[%S]", status).replace('_', '-'); // [IN-PROGRESS]
        return String.format("ID: %d - %-15s - %s", id, statusLabel, description);
    }
}
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskService {

    // Đường dẫn tới file JSON, nằm cùng cấp với thư mục 'src'
    private static final Path FILE_PATH = Paths.get("tasks.json");

    // === PHẦN 1: LOGIC NGHIỆP VỤ (BUSINESS LOGIC) ===

    public void addTask(String description) {
        try {
            List<Task> tasks = loadTasks(); // Lấy danh sách task hiện có
            int newId = getNextId(tasks);   // Lấy ID tiếp theo
            
            Task newTask = new Task(newId, description);
            tasks.add(newTask);
            
            saveTasks(tasks); // Lưu lại
            System.out.println("Task added successfully (ID: " + newId + ")");
        } catch (IOException e) {
            System.err.println("Error: Could not add task. " + e.getMessage());
        }
    }

    public void listTasks(String filterStatus) {
        try {
            List<Task> tasks = loadTasks();
            
            List<Task> filteredTasks;
            if (filterStatus.equals("all")) {
                filteredTasks = tasks;
            } else {
                filteredTasks = tasks.stream()
                        .filter(task -> task.getStatus().equals(filterStatus))
                        .collect(Collectors.toList());
            }

            if (filteredTasks.isEmpty()) {
                System.out.println("No tasks to show.");
                return;
            }

            for (Task task : filteredTasks) {
                System.out.println(task.toString()); // Dùng hàm toString() đã viết
            }
        } catch (IOException e) {
            System.err.println("Error: Could not list tasks. " + e.getMessage());
        }
    }
    
    public void updateTaskStatus(int id, String newStatus) {
        try {
            List<Task> tasks = loadTasks();
            Optional<Task> taskToUpdate = tasks.stream()
                    .filter(task -> task.getId() == id)
                    .findFirst();

            if (taskToUpdate.isPresent()) {
                Task task = taskToUpdate.get();
                task.setStatus(newStatus);
                task.setUpdatedAt(Instant.now().toString());
                saveTasks(tasks);
                System.out.println("Task " + id + " updated to " + newStatus + ".");
            } else {
                System.err.println("Error: Task with ID " + id + " not found.");
            }
        } catch (IOException e) {
            System.err.println("Error: Could not update task. " + e.getMessage());
        }
    }

    public void deleteTask(int id) {
        try {
            List<Task> tasks = loadTasks();
            boolean removed = tasks.removeIf(task -> task.getId() == id);

            if (removed) {
                saveTasks(tasks);
                System.out.println("Task " + id + " deleted successfully.");
            } else {
                System.err.println("Error: Task with ID " + id + " not found.");
            }
        } catch (IOException e) {
            System.err.println("Error: Could not delete task. " + e.getMessage());
        }
    }

    private int getNextId(List<Task> tasks) {
        if (tasks.isEmpty()) {
            return 1;
        }
        // Tìm ID lớn nhất và + 1
        return tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
    }

    // === PHẦN 2: FILE I/O VÀ JSON (PHẦN THỬ THÁCH) ===
    
    /**
     * Ghi List<Task> ra file tasks.json
     * Đây là nơi chúng ta "build" chuỗi JSON bằng tay.
     */
    private void saveTasks(List<Task> tasks) throws IOException {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[\n");

        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            jsonBuilder.append("  {\n");
            jsonBuilder.append("    \"id\": ").append(task.getId()).append(",\n");
            // Phải "escape" dấu ngoặc kép trong description
            String escapedDesc = task.getDescription().replace("\"", "\\\"");
            jsonBuilder.append("    \"description\": \"").append(escapedDesc).append("\",\n");
            jsonBuilder.append("    \"status\": \"").append(task.getStatus()).append("\",\n");
            jsonBuilder.append("    \"createdAt\": \"").append(task.getCreatedAt()).append("\",\n");
            jsonBuilder.append("    \"updatedAt\": \"").append(task.getUpdatedAt()).append("\"\n");
            jsonBuilder.append("  }");

            if (i < tasks.size() - 1) {
                jsonBuilder.append(",\n"); // Thêm dấu phẩy giữa các object
            } else {
                jsonBuilder.append("\n");
            }
        }

        jsonBuilder.append("]");
        
        // Ghi đè file
        Files.writeString(FILE_PATH, jsonBuilder.toString(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /**
     * Đọc file tasks.json và chuyển thành List<Task>
     * Đây là phần KHÓ NHẤT vì phải "parse" JSON bằng tay.
     * Cách làm dưới đây RẤT ĐƠN GIẢN và sẽ lỗi nếu file JSON không chuẩn.
     */
    private List<Task> loadTasks() throws IOException {
        if (!Files.exists(FILE_PATH)) {
            // Nếu file không tồn tại, trả về danh sách rỗng
            return new ArrayList<>();
        }

        String jsonContent = Files.readString(FILE_PATH);
        if (jsonContent.isEmpty() || jsonContent.equals("[]")) {
            return new ArrayList<>();
        }

        return parseJsonArray(jsonContent);
    }

    /**
     * Một hàm parse JSON siêu đơn giản.
     * CẢNH BÁO: Đây không phải là cách làm trong thực tế.
     * Chúng ta làm vì yêu cầu "không dùng thư viện".
     */
    private List<Task> parseJsonArray(String json) {
        List<Task> tasks = new ArrayList<>();
        
        // Bỏ dấu [ ] ở đầu và cuối
        String content = json.substring(1, json.length() - 1).trim();
        if (content.isEmpty()) {
            return tasks;
        }

        // Tách các object (giả định object nằm trên các dòng riêng)
        String[] objectStrings = content.split("\\},\\s*\\{");

        for (String objStr : objectStrings) {
            // Dọn dẹp các dấu { } còn sót lại
            objStr = objStr.replace("{", "").replace("}", "").trim();
            tasks.add(parseJsonObject(objStr));
        }
        return tasks;
    }

    private Task parseJsonObject(String objStr) {
        Task task = new Task(0, ""); // Tạo task tạm
        String[] lines = objStr.split(",\n");
        
        for (String line : lines) {
            String[] parts = line.split(":", 2); // Tách "key": "value"
            String key = parts[0].trim().replace("\"", "");
            String value = parts[1].trim().replace("\"", "");

            switch (key) {
                case "id":
                    task.setId(Integer.parseInt(value));
                    break;
                case "description":
                    task.setDescription(value); // Sẽ lỗi nếu value có dấu phẩy
                    break;
                case "status":
                    task.setStatus(value);
                    break;
                case "createdAt":
                    task.setCreatedAt(value);
                    break;
                case "updatedAt":
                    task.setUpdatedAt(value);
                    break;
            }
        }
        return task;
    }
}
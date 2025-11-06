// FEATURE:
// Add, Update, and Delete tasks
// Mark a task as in progress or done
// List all tasks
// List all tasks that are done
// List all tasks that are not done
// List all tasks that are in progress

import java.util.Arrays;
public class App {
    public static void main(String[] args) throws Exception {
        TaskService taskService = new TaskService(); //Nhúng service

        if (args.length == 0) {
            printHelp();
            return;
        }

        String command = args[0];

        try {
            switch (command) {
                case "add":
                    if (args.length < 2) {
                        System.err.println("Error: Missing description for 'add' command.");
                        break;
                    }
                    // Gộp tất cả các từ sau 'add' thành description
                    String description = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
                    taskService.addTask(description);
                    break;

                case "list":
                    String filter = "all"; // Mặc định
                    if (args.length > 1) {
                        filter = args[1]; // "todo", "done", "in-progress"
                    }
                    taskService.listTasks(filter);
                    break;

                case "mark-in-progress":
                case "mark-done":
                case "delete":
                    if (args.length < 2) {
                        System.err.println("Error: Missing ID for '" + command + "' command.");
                        break;
                    }
                    int id = Integer.parseInt(args[1]);
                    if (command.equals("delete")) {
                        taskService.deleteTask(id);
                    } else {
                        String status = command.equals("mark-done") ? "done" : "in-progress";
                        taskService.updateTaskStatus(id, status);
                    }
                    break;

                case "update":
                     // Bạn có thể tự implement phần 'update' (thay đổi description)
                     // Tương tự như 'delete' nhưng cần 2 tham số: ID và description mới
                    System.out.println("Update command not implemented yet.");
                    break;

                default:
                    System.err.println("Error: Unknown command '" + command + "'.");
                    printHelp();
            }
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid ID. Please provide a number.");
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printHelp() {
        System.out.println("--- Task Tracker CLI ---");
        System.out.println("Usage: java com.taskcli.Main <command> [arguments]");
        System.out.println("\nCommands:");
        System.out.println("  add <description>       - Adds a new task");
        System.out.println("  list [status]           - Lists all tasks (or filter by: todo, in-progress, done)");
        System.out.println("  mark-done <id>          - Marks a task as done");
        System.out.println("  mark-in-progress <id>   - Marks a task as in-progress");
        System.out.println("  delete <id>             - Deletes a task");
    }
}

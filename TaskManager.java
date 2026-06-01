import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private static final String FILE_PATH = "tasks.json";

    // CREATE: Add a new task
    public static void addTask(String description) {
        List<Task> tasks = loadAllTasks();

        // Auto-increment ID based on the last element in the list
        int nextId = tasks.isEmpty() ? 1 : tasks.get(tasks.size() - 1).getId() + 1;

        Task newTask = new Task(nextId, description);
        tasks.add(newTask);

        saveAllTasks(tasks);
        System.out.println("Task added successfully (ID: " + nextId + ")");
    }

    // UPDATE: Update description of an existing task
    public static void updateTask(int id, String newDescription) {
        List<Task> tasks = loadAllTasks();
        boolean found = false;

        for (Task task : tasks) {
            if (task.getId() == id) {
                task.setDescription(newDescription);
                task.setUpdatedAt(LocalDateTime.now());
                found = true;
                break;
            }
        }

        if (found) {
            saveAllTasks(tasks);
            System.out.println("Task " + id + " updated successfully.");
        } else {
            System.out.println("Error: Task with ID " + id + " not found.");
        }
    }

    // UPDATE: Update status (In Progress / Done)
    public static void updateStatus(int id, String status) {
        List<Task> tasks = loadAllTasks();
        boolean found = false;

        for (Task task : tasks) {
            if (task.getId() == id) {
                task.setStatus(status);
                task.setUpdatedAt(LocalDateTime.now());
                found = true;
                break;
            }
        }

        if (found) {
            saveAllTasks(tasks);
            System.out.println("Task " + id + " marked as '" + status + "'.");
        } else {
            System.out.println("Error: Task with ID " + id + " not found.");
        }
    }

    // DELETE: Remove a task by ID
    public static void deleteTask(int id) {
        List<Task> tasks = loadAllTasks();
        boolean removed = tasks.removeIf(task -> task.getId() == id);

        if (removed) {
            saveAllTasks(tasks);
            System.out.println("Task " + id + " deleted successfully.");
        } else {
            System.out.println("Error: Task with ID " + id + " not found.");
        }
    }

    // READ: List tasks (optional filtering by status)
    public static void listTasks(String filterStatus) {
        List<Task> tasks = loadAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        for (Task task : tasks) {
            if (filterStatus == null || task.getStatus().equalsIgnoreCase(filterStatus)) {
                System.out.printf("[%s] ID: %d | %s (Last Updated: %s)\n", 
                    task.getStatus(), task.getId(), task.getDescription(), task.getUpdatedAt());
            }
        }
    }

    // Overwrites the JSON file with the current state of the array list
    private static void saveAllTasks(List<Task> tasks) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {
            StringBuilder jsonBuilder = new StringBuilder();
            jsonBuilder.append("[\n");

            for (int i = 0; i < tasks.size(); i++) {
                Task t = tasks.get(i);
                String taskJson = String.format(
                    "  {\"id\":%d,\"description\":\"%s\",\"status\":\"%s\",\"createdAt\":\"%s\",\"updatedAt\":\"%s\"}",
                    t.getId(), t.getDescription(), t.getStatus(), t.getCreatedAt(), t.getUpdatedAt()
                );
                jsonBuilder.append(taskJson);
                if (i < tasks.size() - 1) {
                    jsonBuilder.append(",\n"); // Separator for valid JSON formatting
                }
            } 
            jsonBuilder.append("\n]");
            writer.write(jsonBuilder.toString());
        } catch (IOException e) {
            System.out.println("Error saving tasks: " + e.getMessage());
        }
    }

    // Reads raw file contents and pieces it back into Task objects
    private static List<Task> loadAllTasks() {
        List<Task> tasks = new ArrayList<>();
        try {
            if (!Files.exists(Paths.get(FILE_PATH))) {
                return tasks; // File doesn't exist yet, return fresh empty list
            }
            
            String content = new String(Files.readAllBytes(Paths.get(FILE_PATH))).trim();
            if (content.isEmpty() || content.equals("[]")) {
                return tasks;
            }

            // Slice out the brackets '[' and ']' from the file boundaries
            content = content.substring(1, content.length() - 1).trim();
            
            // Splits JSON array items using Lookarounds to ignore strings containing internal commas
            String[] rawJsonObjects = content.split("(?<=\\}),\\s*(?=\\{)");

            for (String rawObj : rawJsonObjects) {
                rawObj = rawObj.trim();
                if (rawObj.isEmpty()) continue;

                int id = Integer.parseInt(extractJsonValue(rawObj, "id"));
                String description = extractJsonValue(rawObj, "description");
                String status = extractJsonValue(rawObj, "status");
                LocalDateTime createdAt = LocalDateTime.parse(extractJsonValue(rawObj, "createdAt"));
                LocalDateTime updatedAt = LocalDateTime.parse(extractJsonValue(rawObj, "updatedAt"));

                tasks.add(new Task(id, description, status, createdAt, updatedAt));
            }
        } catch (Exception e) {
            System.out.println("Error decoding task storage file: " + e.getMessage());
        }
        return tasks;
    }

    // Manual string parsing util to strip out data bounds
    private static String extractJsonValue(String json, String key) {
        String matchPattern = "\"" + key + "\":";
        int startIdx = json.indexOf(matchPattern) + matchPattern.length();
        
        if (json.charAt(startIdx) == '"') { // Handling quoted string value
            startIdx++; 
            int endIdx = json.indexOf("\"", startIdx);
            return json.substring(startIdx, endIdx);
        } else { // Handling plain primitive integer data
            int endIdx = json.indexOf(",", startIdx);
            if (endIdx == -1) endIdx = json.indexOf("}", startIdx); 
            return json.substring(startIdx, endIdx).trim();
        }
    }
}

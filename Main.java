import java.util.Scanner;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to the Task Management System!");
        System.out.println("Please enter a command followed by the parameters(add, update, delete, markInProgress, markDone):");

        if (args.length == 0) {
            System.out.println("Welcome to the Task Tracker CLI!");
            System.out.println("Usage:");
            System.out.println("  java Main add \"[description]\"");
            System.out.println("  java Main update [id] \"[new description]\"");
            System.out.println("  java Main delete [id]");
            System.out.println("  java Main markInProgress [id]");
            System.out.println("  java Main markDone [id]");
            System.out.println("  java Main list");
            System.out.println("  java Main list [status]");
            return; 
        }

        String command = args[0];

        switch(command) {
            case "add":
                if (args.length > 1) {
                    TaskManager.addTask(args[1]);
                } else {
                    System.out.println("Error: Missing task description.");
                }
                break;

            case "update":
                if (args.length > 2) {
                    TaskManager.updateTask(Integer.parseInt(args[1]), args[2]);
                } else {
                    System.out.println("Error: Missing task ID or new description.");
                }
                break;

            case "delete":
                if (args.length > 1) {
                    TaskManager.deleteTask(Integer.parseInt(args[1]));
                } else {
                    System.out.println("Error: Missing task ID.");
                }
                break;

            case "markInProgress":
                if (args.length > 1) {
                    TaskManager.updateStatus(Integer.parseInt(args[1]), "In Progress");
                } else {
                    System.out.println("Error: Missing task ID.");
                }
                break;

            case "markDone":
                if (args.length > 1) {
                    TaskManager.updateStatus(Integer.parseInt(args[1]), "Done");
                } else {
                    System.out.println("Error: Missing task ID.");
                }
                break;

            case "list":
                // If they typed 'java Main list todo', filter by status. Otherwise, pass null to list all.
                String filterStatus = (args.length > 1) ? args[1] : null;
                TaskManager.listTasks(filterStatus);
                break;

            default:
                System.out.println("Unknown command: '" + command + "'. Type 'java Main' to see available commands.");
                break;
        }
    }
}
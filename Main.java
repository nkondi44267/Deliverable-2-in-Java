import java.util.*;
import java.util.concurrent.*;

// ---------------- TASK CLASS ----------------
class Task {
    String title;
    String category;
    boolean completed;
    String assignedUser;

    public Task(String title, String category, String assignedUser) {
        this.title = title;
        this.category = category;
        this.assignedUser = assignedUser;
        this.completed = false;
    }

    public void markComplete() {
        completed = true;
    }

    @Override
    public String toString() {
        return "[" + (completed ? "✓" : "✗") + "] "
                + title + " (Category: " + category + ", User: " + assignedUser + ")";
    }
}

// ---------------- USER CLASS ----------------
class User {
    String username;

    public User(String username) {
        this.username = username;
    }
}

// ---------------- TASK MANAGER ----------------
class TaskManager {
    private ConcurrentHashMap<String, Task> tasks = new ConcurrentHashMap<>();

    // Add task
    public synchronized void addTask(Task task) {
        tasks.put(task.title, task);
        System.out.println("Task added: " + task.title);
    }

    // Remove task
    public synchronized void removeTask(String title) {
        if (tasks.remove(title) != null) {
            System.out.println("Task removed.");
        } else {
            System.out.println("Task not found.");
        }
    }

    // Mark complete
    public void completeTask(String title) {
        Task t = tasks.get(title);
        if (t != null) {
            t.markComplete();
            System.out.println("Task marked complete.");
        } else {
            System.out.println("Task not found.");
        }
    }

    // List tasks
    public void listTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks available.");
            return;
        }

        for (Task t : tasks.values()) {
            System.out.println(t);
        }
    }
}

// ---------------- CONCURRENT USER THREAD ----------------
class UserThread extends Thread {
    TaskManager manager;
    String username;

    public UserThread(TaskManager manager, String username) {
        this.manager = manager;
        this.username = username;
    }

    public void run() {
        manager.addTask(new Task(
                "AutoTask-" + username,
                "General",
                username
        ));
    }
}

// ---------------- MAIN CLASS ----------------
public class Main {

    static Scanner scanner = new Scanner(System.in);
    static TaskManager manager = new TaskManager();

    public static void main(String[] args) {

        System.out.println("=== Collaborative To-Do List ===");

        // Demonstrate concurrency
        System.out.println("\nSimulating concurrent users...");
        Thread u1 = new UserThread(manager, "Alice");
        Thread u2 = new UserThread(manager, "Bob");

        u1.start();
        u2.start();

        try {
            u1.join();
            u2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // CLI Menu
        while (true) {
            System.out.println("\n1. Add Task");
            System.out.println("2. Remove Task");
            System.out.println("3. Complete Task");
            System.out.println("4. View Tasks");
            System.out.println("5. Exit");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(scanner.nextLine());

            try {
                switch (choice) {
                    case 1:
                        addTaskCLI();
                        break;
                    case 2:
                        removeTaskCLI();
                        break;
                    case 3:
                        completeTaskCLI();
                        break;
                    case 4:
                        manager.listTasks();
                        break;
                    case 5:
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void addTaskCLI() {
        System.out.print("Title: ");
        String title = scanner.nextLine();

        System.out.print("Category: ");
        String category = scanner.nextLine();

        System.out.print("Assign to user: ");
        String user = scanner.nextLine();

        manager.addTask(new Task(title, category, user));
    }

    static void removeTaskCLI() {
        System.out.print("Task title to remove: ");
        manager.removeTask(scanner.nextLine());
    }

    static void completeTaskCLI() {
        System.out.print("Task title to complete: ");
        manager.completeTask(scanner.nextLine());
    }
}

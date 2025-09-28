import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

// ------------------------- Task Class -------------------------
class Task {
    private String description;
    private LocalTime startTime;
    private LocalTime endTime;
    private String priority;
    private boolean completed;

    public Task(String description, LocalTime startTime, LocalTime endTime, String priority) {
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
        this.priority = priority;
        this.completed = false;
    }

    public String getDescription() { return description; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getPriority() { return priority; }
    public boolean isCompleted() { return completed; }

    public void markCompleted() { this.completed = true; }

    @Override
    public String toString() {
        return String.format("%s - %s: %s [%s]%s",
                startTime, endTime, description, priority, (completed ? " (Completed)" : ""));
    }
}

// ------------------------- Factory Pattern -------------------------
class TaskFactory {
    public static Task createTask(String description, String start, String end, String priority) throws Exception {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime startTime = LocalTime.parse(start, formatter);
            LocalTime endTime = LocalTime.parse(end, formatter);

            if (endTime.isBefore(startTime) || endTime.equals(startTime)) {
                throw new Exception("Error: End time must be after start time.");
            }
            return new Task(description, startTime, endTime, priority);
        } catch (DateTimeParseException e) {
            throw new Exception("Error: Invalid time format. Use HH:mm.");
        }
    }
}

// ------------------------- Observer Pattern -------------------------
interface TaskObserver {
    void onConflict(Task newTask, Task existingTask);
}

class ConflictNotifier implements TaskObserver {
    @Override
    public void onConflict(Task newTask, Task existingTask) {
        System.out.println("Error: Task \"" + newTask.getDescription()
                + "\" conflicts with existing task \"" + existingTask.getDescription() + "\".");
    }
}

// ------------------------- Singleton Pattern -------------------------
class ScheduleManager {
    private static ScheduleManager instance;
    private List<Task> tasks;
    private List<TaskObserver> observers;

    private ScheduleManager() {
        tasks = new ArrayList<>();
        observers = new ArrayList<>();
    }

    public static ScheduleManager getInstance() {
        if (instance == null) {
            instance = new ScheduleManager();
        }
        return instance;
    }

    public void addObserver(TaskObserver observer) {
        observers.add(observer);
    }

    private void notifyConflict(Task newTask, Task existingTask) {
        for (TaskObserver observer : observers) {
            observer.onConflict(newTask, existingTask);
        }
    }

    public void addTask(Task task) {
        for (Task t : tasks) {
            if (task.getStartTime().isBefore(t.getEndTime()) &&
                    task.getEndTime().isAfter(t.getStartTime())) {
                notifyConflict(task, t);
                return;
            }
        }
        tasks.add(task);
        System.out.println("Task added successfully. No conflicts.");
    }

    public void removeTask(String description) {
        Iterator<Task> it = tasks.iterator();
        while (it.hasNext()) {
            Task t = it.next();
            if (t.getDescription().equalsIgnoreCase(description)) {
                it.remove();
                System.out.println("Task removed successfully.");
                return;
            }
        }
        System.out.println("Error: Task not found.");
    }

    public void viewTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks scheduled for the day.");
            return;
        }
        tasks.stream()
                .sorted(Comparator.comparing(Task::getStartTime))
                .forEach(System.out::println);
    }

    public void markCompleted(String description) {
        for (Task t : tasks) {
            if (t.getDescription().equalsIgnoreCase(description)) {
                t.markCompleted();
                System.out.println("Task marked as completed.");
                return;
            }
        }
        System.out.println("Error: Task not found.");
    }

    public void viewByPriority(String priority) {
        List<Task> filtered = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getPriority().equalsIgnoreCase(priority)) {
                filtered.add(t);
            }
        }
        if (filtered.isEmpty()) {
            System.out.println("No tasks with priority: " + priority);
        } else {
            filtered.stream()
                    .sorted(Comparator.comparing(Task::getStartTime))
                    .forEach(System.out::println);
        }
    }
}

// ------------------------- Main Application -------------------------
public class AstronautScheduleApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        ScheduleManager manager = ScheduleManager.getInstance();
        manager.addObserver(new ConflictNotifier());

        while (true) {
            System.out.println("\n--- Astronaut Daily Schedule Organizer ---");
            System.out.println("1. Add Task");
            System.out.println("2. Remove Task");
            System.out.println("3. View All Tasks");
            System.out.println("4. Mark Task as Completed");
            System.out.println("5. View Tasks by Priority");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    addTask(manager);
                    break;
                case "2":
                    removeTask(manager);
                    break;
                case "3":
                    manager.viewTasks();
                    break;
                case "4":
                    markCompleted(manager);
                    break;
                case "5":
                    viewByPriority(manager);
                    break;
                case "6":
                    System.out.println("Exiting... Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void addTask(ScheduleManager manager) {
        try {
            System.out.print("Enter description: ");
            String desc = scanner.nextLine();
            System.out.print("Enter start time (HH:mm): ");
            String start = scanner.nextLine();
            System.out.print("Enter end time (HH:mm): ");
            String end = scanner.nextLine();
            System.out.print("Enter priority (High/Medium/Low): ");
            String priority = scanner.nextLine();

            Task task = TaskFactory.createTask(desc, start, end, priority);
            manager.addTask(task);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private static void removeTask(ScheduleManager manager) {
        System.out.print("Enter task description to remove: ");
        String desc = scanner.nextLine();
        manager.removeTask(desc);
    }

    private static void markCompleted(ScheduleManager manager) {
        System.out.print("Enter task description to mark completed: ");
        String desc = scanner.nextLine();
        manager.markCompleted(desc);
    }

    private static void viewByPriority(ScheduleManager manager) {
        System.out.print("Enter priority (High/Medium/Low): ");
        String priority = scanner.nextLine();
        manager.viewByPriority(priority);
    }
}
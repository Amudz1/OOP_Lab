import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

class Task {
    private int id;
    private String title;
    private boolean done;

    public Task(int id, String title, boolean done) {
        this.id = id;
        this.title = title;
        this.done = done;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public String toFileLine() {
        return id + ";" + done + ";" + title;
    }

    public static Task fromFileLine(String line) {
        String[] parts = line.split(";", 3);
        if (parts.length < 3) {
            return null;
        }
        int id = Integer.parseInt(parts[0]);
        boolean done = Boolean.parseBoolean(parts[1]);
        String title = parts[2];
        return new Task(id, title, done);
    }

    @Override
    public String toString() {
        String status = done ? "[x]" : "[ ]";
        return id + ". " + status + " " + title;
    }
}

class TaskManager {
    private final File storageFile;
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public TaskManager(String filePath) {
        this.storageFile = new File(filePath);
        loadFromFile();
    }

    public void addTask(String title) {
        Task task = new Task(nextId++, title, false);
        tasks.add(task);
        saveToFile();
    }

    public boolean markDone(int id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                task.setDone(true);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public boolean removeTask(int id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == id) {
                tasks.remove(i);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    public void printTasks() {
        if (tasks.isEmpty()) {
            System.out.println("Список задач пуст.");
            return;
        }
        for (Task task : tasks) {
            System.out.println(task);
        }
    }

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(storageFile))) {
            for (Task task : tasks) {
                writer.write(task.toFileLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка сохранения файла: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        tasks.clear();
        if (!storageFile.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(storageFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                Task task = Task.fromFileLine(line);
                if (task != null) {
                    tasks.add(task);
                    if (task.getId() >= nextId) {
                        nextId = task.getId() + 1;
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        }
    }
}

public class TaskManagerDemo {
    public static void main(String[] args) {
        String fileName = "tasks.txt";
        File oldFile = new File(fileName);
        if (oldFile.exists()) {
            oldFile.delete();
        }

        TaskManager manager = new TaskManager(fileName);
        manager.addTask("Сделать лабораторную работу по Java");
        manager.addTask("Проверить работу с файлами");
        manager.addTask("Загрузить код на GitHub");

        System.out.println("После добавления:");
        manager.printTasks();

        manager.markDone(1);
        manager.removeTask(2);

        System.out.println("\nПосле отметки задачи 1 и удаления задачи 2:");
        TaskManager reloaded = new TaskManager(fileName);
        reloaded.printTasks();
    }
}

package utils;
import models.Task;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class CSVUtil {
    public static List<Task> loadTasks(String filePath) throws IOException {
        List<Task> tasks = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            throw new FileNotFoundException("CSV file not found: " + filePath);
        }
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty() || line.toLowerCase().startsWith("id,")) {
                continue;
            }
            String[] data = line.split(",", -1);
            if (data.length >= 5) {
                int id = Integer.parseInt(data[0].trim());
                String title = data[1].trim();
                String status = data[2].trim();
                String addedBy = data[3].trim();
                LocalDate date = LocalDate.parse(data[4].trim());
                tasks.add(new Task(id, title, status, addedBy, date));
            }
        }
        reader.close();
        return tasks;
    }
    public static void appendTask(String filePath, Task task) throws IOException {
        File file = new File(filePath);
        boolean fileIsNew = !file.exists() || file.length() == 0;
        BufferedWriter writer = new BufferedWriter(new FileWriter(file, true));
        if (fileIsNew) {
            writer.write("id,title,status,addedBy,creationDate");
            writer.newLine();
        }
        writer.write(task.getId() + "," +
                task.getTitle() + "," +
                task.getStatus() + "," +
                task.getAddedBy() + "," +
                task.getCreationDate());
        writer.newLine();
        writer.close();
    }
}
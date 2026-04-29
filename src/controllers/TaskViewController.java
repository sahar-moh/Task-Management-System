package controllers;
import models.Task;
import utils.CSVUtil;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
public class TaskViewController {
    @FXML
    private BorderPane mainPane;
    @FXML
    private TextField titleField;
    @FXML
    private ComboBox<String> statusComboBox;
    @FXML
    private TextField addedByField;
    @FXML
    private DatePicker creationDatePicker;
    @FXML
    private TextField userSearchField;
    @FXML
    private ListView<Task> tasksListView;
    @FXML
    private Label totalTasksLabel;
    @FXML
    private Label openTasksLabel;
    @FXML
    private Label closedTasksLabel;
    @FXML
    private TextArea resultArea;
    private ObservableList<Task> tasks = FXCollections.observableArrayList();
    private final String FILE_PATH = "src/data/tasks.csv";
    private String fontFamily = "Arial";
    private int fontSize = 14;
    private String fontWeight = "normal";
    private String fontStyle = "normal";
    @FXML
    public void initialize() {
        statusComboBox.getItems().addAll("open", "closed");
        statusComboBox.setValue("open");
        creationDatePicker.setValue(LocalDate.now());
        loadTasksFromCSV();
        showAllTasks();
        updateStatistics();
        applyStyle();
    }
    private void loadTasksFromCSV() {
        try {
            List<Task> loadedTasks = CSVUtil.loadTasks(FILE_PATH);
            tasks.addAll(loadedTasks);
        } catch (Exception e) {
            showAlert("File Error", "Could not load tasks from CSV file.\nMake sure tasks.csv exists inside src/data.");
        }
    }
    @FXML
    private void handleAddTask() {
        String title = titleField.getText().trim();
        String status = statusComboBox.getValue();
        String addedBy = addedByField.getText().trim();
        LocalDate date = creationDatePicker.getValue();
        if (title.isEmpty()) {
            showAlert("Invalid Input", "Title must not be empty.");
            return;
        }
        if (status == null || (!status.equalsIgnoreCase("open") && !status.equalsIgnoreCase("closed"))) {
            showAlert("Invalid Input", "Status must be open or closed.");
            return;
        }
        if (addedBy.isEmpty()) {
            showAlert("Invalid Input", "Added By field must not be empty.");
            return;
        }
        if (date == null) {
            showAlert("Invalid Input", "Please choose a valid date.");
            return;
        }
        int newId = getNextId();
        Task newTask = new Task(newId, title, status.toLowerCase(), addedBy, date);
        tasks.add(newTask);
        try {
            CSVUtil.appendTask(FILE_PATH, newTask);
        } catch (IOException e) {
            showAlert("File Error", "Task added to the screen, but could not be saved to CSV.");
        }
        clearFields();
        showAllTasks();
        updateStatistics();
        resultArea.setText("Task added successfully.");
    }
    private int getNextId() {
        if (tasks.isEmpty()) {
            return 1;
        }
        int maxId = tasks.stream()
                .mapToInt(Task::getId)
                .max()
                .orElse(0);

        return maxId + 1;
    }
    private void clearFields() {
        titleField.clear();
        addedByField.clear();
        statusComboBox.setValue("open");
        creationDatePicker.setValue(LocalDate.now());
    }
    @FXML
    private void handleShowAllTasks() {
        showAllTasks();
        resultArea.setText("All tasks are displayed.");
    }

    private void showAllTasks() {
        tasksListView.setItems(tasks);
    }
    @FXML
    private void handleTasksByUser() {
        String user = userSearchField.getText().trim();
        if (user.isEmpty()) {
            user = "Ali";
        }
        String finalUser = user;
        List<Task> result = tasks.stream()
                .filter(task -> task.getAddedBy().equalsIgnoreCase(finalUser))
                .sorted(Comparator.comparingInt(Task::getId))
                .collect(Collectors.toList());
        if (result.isEmpty()) {
            resultArea.setText("No tasks found for user: " + finalUser);
            return;
        }
        StringBuilder output = new StringBuilder();
        output.append("Task titles added by ").append(finalUser).append(":\n");
        for (Task task : result) {
            output.append("- ").append(task.getTitle()).append("\n");
        }
        resultArea.setText(output.toString());
    }
    @FXML
    private void handleEarliestTasks() {
        List<Task> earliestTasks = tasks.stream()
                .sorted(Comparator.comparing(Task::getCreationDate))
                .limit(4)
                .collect(Collectors.toList());
        StringBuilder output = new StringBuilder();
        output.append("Earliest 4 tasks:\n");
        for (Task task : earliestTasks) {
            output.append(task).append("\n");
        }
        resultArea.setText(output.toString());
    }
    @FXML
    private void handleStartWithA() {
        List<Task> result = tasks.stream()
                .filter(task -> task.getTitle().toLowerCase().startsWith("a"))
                .filter(task -> task.getTitle().length() == 7)
                .collect(Collectors.toList());
        StringBuilder output = new StringBuilder();
        output.append("Tasks that start with 'a' and have exactly 7 letters:\n");
        if (result.isEmpty()) {
            output.append("No matching tasks found.");
        } else {
            for (Task task : result) {
                output.append(task).append("\n");
            }
        }
        resultArea.setText(output.toString());
    }
    @FXML
    private void handleMostActiveUser() {
        if (tasks.isEmpty()) {
            resultArea.setText("No tasks available.");
            return;
        }
        Map<String, Long> countByUser = tasks.stream()
                .collect(Collectors.groupingBy(Task::getAddedBy, Collectors.counting()));
        Map.Entry<String, Long> mostActive = countByUser.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
        if (mostActive != null) {
            resultArea.setText("Most active user: " + mostActive.getKey()
                    + "\nNumber of tasks: " + mostActive.getValue());
        }
    }
    @FXML
    private void handleCountStatus() {
        long openCount = tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase("open"))
               .count();
        long closedCount = tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase("closed"))
                .count();
        resultArea.setText("Open tasks: " + openCount + "\nClosed tasks: " + closedCount);
        updateStatistics();
    }
    @FXML
    private void handleCountTasksByUser() {
        String user = userSearchField.getText().trim();
        if (user.isEmpty()) {
            user = "Sami";
        }
        String finalUser = user;
        long count = tasks.stream()
                .filter(task -> task.getAddedBy().equalsIgnoreCase(finalUser))
               .count();
        resultArea.setText("Number of tasks added by " + finalUser + ": " + count);
    }
    private void updateStatistics() {
        totalTasksLabel.setText("Total Tasks: " + tasks.size());
        long openCount = tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase("open"))
                .count();
        long closedCount = tasks.stream()
                .filter(task -> task.getStatus().equalsIgnoreCase("closed"))
                .count();
        openTasksLabel.setText("Open: " + openCount);
        closedTasksLabel.setText("Closed: " + closedCount);
    }
    @FXML
    private void handleExit() {
        Platform.exit();
    }
    @FXML
    private void handleAbout() {
        showAlert("About", "Task Management System\nJavaFX desktop application for managing tasks.");
    }
    @FXML
    private void setFontArial() {
        fontFamily = "Arial";
        applyStyle();
    }
    @FXML
    private void setFontTahoma() {
        fontFamily = "Tahoma";
        applyStyle();
    }
    @FXML
    private void setFontSize14() {
        fontSize = 14;
        applyStyle();
    }
    @FXML
    private void setFontSize18() {
        fontSize = 18;
        applyStyle();
    }
    @FXML
    private void setBold() {
        fontWeight = "bold";
        applyStyle();
    }
    @FXML
    private void setItalic() {
        fontStyle = "italic";
        applyStyle();
    }
    @FXML
    private void setNormalStyle() {
        fontWeight = "normal";
        fontStyle = "normal";
        applyStyle();
    }
    private void applyStyle() {
        if (mainPane != null) {
            mainPane.setStyle(
                    "-fx-font-family: '" + fontFamily + "';" +
                    "-fx-font-size: " + fontSize + "px;" +
                    "-fx-font-weight: " + fontWeight + ";" +
                    "-fx-font-style: " + fontStyle + ";"
            );
        }
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
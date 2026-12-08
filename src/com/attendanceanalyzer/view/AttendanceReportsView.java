
package com.attendanceanalyzer.view;
import java.util.List;
import com.attendanceanalyzer.model.AttendanceSummary;
import com.attendanceanalyzer.repository.AttendanceRepository;

import com.attendanceanalyzer.util.ReportSerializationUtil;

import java.io.IOException;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;



public class AttendanceReportsView extends VBox {

    private final AttendanceRepository repository =
            new AttendanceRepository();

    private final ObservableList<AttendanceSummary> reportData =
            FXCollections.observableArrayList();

    private final TableView<AttendanceSummary> table =
            new TableView<>();

    private final ComboBox<String> reportType = new ComboBox<>();

    private final TextField thresholdField = new TextField("75");
        
        private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Attendance Reports");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        }


    public AttendanceReportsView() {
        setSpacing(16);
        setPadding(new Insets(25));
        setStyle("-fx-background-color: #f8fafc;");

        Label heading = new Label("Attendance Reports");
        heading.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Analyze attendance, identify shortages, and rank students."
        );

        reportType.setItems(FXCollections.observableArrayList(
                "Attendance Analysis",
                "Shortage Report",
                "Ranking Report"
        ));
        reportType.setValue("Attendance Analysis");
        reportType.setPrefWidth(220);

        thresholdField.setPrefWidth(80);
        thresholdField.setPromptText("75");

        Button generateButton = new Button("Generate Report");
        generateButton.setOnAction(event -> generateReport());

        Button refreshButton = new Button("Refresh Data");
        refreshButton.setOnAction(event -> loadData());
        Button exportButton = new Button("Export CSV");
        exportButton.setOnAction(event -> exportCSV());

        Button saveSnapshotButton = new Button("Save Snapshot");
        saveSnapshotButton.setOnAction(event -> saveSnapshot());

        Button loadSnapshotButton = new Button("Load Snapshot");
        loadSnapshotButton.setOnAction(event -> loadSnapshot());
        HBox controls = new HBox(
            10,
            new Label("Report Type:"),
            reportType,
            new Label("Shortage Threshold (%):"),
            thresholdField,
            generateButton,
            refreshButton,
            exportButton,
            saveSnapshotButton,
            loadSnapshotButton
         );
        controls.setPadding(new Insets(10, 0, 10, 0));
        controls.setSpacing(10);
        configureTable();

        getChildren().addAll(
                heading, subtitle, controls, table
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        loadData();
    } 
        
    private void exportCSV() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Attendance Report");
        chooser.setInitialFileName("attendance_report.csv");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        File file = chooser.showSaveDialog(getScene().getWindow());

        if (file == null) {
            return;
        }

        try (PrintWriter writer = new PrintWriter(
                file, StandardCharsets.UTF_8)) {

            writer.println(
                    "Roll Number,Student Name,Course,Total Classes,"
                    + "Present Classes,Attendance Percentage"
            );

            for (AttendanceSummary summary : table.getItems()) {
                writer.println(
                        csv(summary.getRollNo()) + ","
                        + csv(summary.getFullName()) + ","
                        + csv(summary.getCourseName()) + ","
                        + summary.getTotalClasses() + ","
                        + summary.getPresentClasses() + ","
                        + String.format(
                                java.util.Locale.US, "%.2f",
                                summary.getAttendancePercentage()
                        )
                );
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export Complete");
            alert.setHeaderText("Report exported successfully");
            alert.setContentText(file.getAbsolutePath());
            alert.showAndWait();

        } catch (Exception e) {
            showError("Could not export CSV:\n" + e.getMessage());
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "\"\"";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }


    private void configureTable() {
        TableColumn<AttendanceSummary, String> rollColumn =
                new TableColumn<>("Roll Number");
        rollColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getRollNo()
                )
        );

        TableColumn<AttendanceSummary, String> nameColumn =
                new TableColumn<>("Student Name");
        nameColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getFullName()
                )
        );

        TableColumn<AttendanceSummary, String> courseColumn =
                new TableColumn<>("Course");
        courseColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getCourseName()
                )
        );

        TableColumn<AttendanceSummary, Integer> totalColumn =
                new TableColumn<>("Total Classes");
        totalColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(
                        cell.getValue().getTotalClasses()
                )
        );

        TableColumn<AttendanceSummary, Integer> presentColumn =
                new TableColumn<>("Present");
        presentColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(
                        cell.getValue().getPresentClasses()
                )
        );

        TableColumn<AttendanceSummary, Double> percentageColumn =
                new TableColumn<>("Attendance %");
        percentageColumn.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(
                        cell.getValue().getAttendancePercentage()
                )
        );        
        percentageColumn.setCellFactory(column ->
                new TableCell<AttendanceSummary, Double>() {
                    @Override
                    protected void updateItem(
                            Double percentage, boolean empty) {
                        super.updateItem(percentage, empty);

                        if (empty || percentage == null) {
                            setText(null);
                        } else {
                            setText(String.format("%.2f%%", percentage));
                        }
                    }
                }
        );


        table.getColumns().addAll(
                rollColumn,
                nameColumn,
                courseColumn,
                totalColumn,
                presentColumn,
                percentageColumn
        );

        table.setItems(reportData);
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        table.setPlaceholder(
                new Label("No attendance records found. Mark attendance first.")
        );
    }

    
       private void saveSnapshot() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Attendance Snapshot");
        chooser.setInitialFileName("attendance_report.dat");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Data Files", "*.dat")
        );

        File file = chooser.showSaveDialog(getScene().getWindow());

        if (file == null) {
                return;
        }

        try {
                ReportSerializationUtil.saveReport(
                        table.getItems(),
                        file.getAbsolutePath()
                );

                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Report snapshot saved successfully."
                ).showAndWait();

        } catch (IOException e) {
                showError("Could not save snapshot:\n" + e.getMessage());
        }
        }

        private void loadSnapshot() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Attendance Snapshot");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Data Files", "*.dat")
        );

        File file = chooser.showOpenDialog(getScene().getWindow());

        if (file == null) {
                return;
        }

        try {
                List<AttendanceSummary> summaries =
                        ReportSerializationUtil.loadReport(
                                file.getAbsolutePath()
                        );

                reportData.setAll(summaries);
                table.setItems(reportData);

                new Alert(
                        Alert.AlertType.INFORMATION,
                        "Report snapshot loaded successfully."
                ).showAndWait();

        } catch (IOException | ClassNotFoundException e) {
                showError("Could not load snapshot:\n" + e.getMessage());
        }
        }
    
    private void loadData() {
        Task<List<AttendanceSummary>> task = new Task<>() {
            @Override
            protected List<AttendanceSummary> call() throws Exception {
                return repository.getAttendanceSummary();
            }
        };

        task.setOnSucceeded(event -> {
            reportData.setAll(task.getValue());
            generateReport();
        });

        task.setOnFailed(event -> {
            Throwable error = task.getException();

            showError("Could not load attendance data:\n"
                    + (error == null ? "Unknown error" : error.getMessage())
            );
        });

        Thread thread = new Thread(task, "attendance-report-loader");
        thread.setDaemon(true);
        thread.start();
    }
    
        private void generateReport() {

        String selectedReport = reportType.getValue();

        if (selectedReport == null) {
                showError("Please select a report type.");
                return;
        }

        if (reportData.isEmpty()) {
                table.setItems(FXCollections.observableArrayList());
                showError("No attendance data available. Click Refresh Data first.");
                return;
        }

        switch (selectedReport) {

                case "Attendance Analysis" -> {
                table.setItems(
                        FXCollections.observableArrayList(reportData)
                );
                }

                case "Shortage Report" -> {
                double threshold;

                try {
                        threshold = Double.parseDouble(
                                thresholdField.getText().trim()
                        );

                        if (threshold < 0 || threshold > 100) {
                        showError("Threshold must be between 0 and 100.");
                        return;
                        }

                } catch (NumberFormatException e) {
                        showError("Enter a valid numeric threshold.");
                        return;
                }

                List<AttendanceSummary> shortages = reportData.stream()
                        .filter(s -> s.getAttendancePercentage() < threshold)
                        .sorted(Comparator.comparingDouble(
                                AttendanceSummary::getAttendancePercentage
                        ))
                        .collect(Collectors.toList());

                table.setItems(
                        FXCollections.observableArrayList(shortages)
                );

                if (shortages.isEmpty()) {
                        showInfo("No students have attendance below "
                                + threshold + "%.");
                }
                }

                case "Ranking Report" -> {
                List<AttendanceSummary> ranking = reportData.stream()
                        .sorted(
                                Comparator.comparingDouble(
                                        AttendanceSummary::getAttendancePercentage
                                ).reversed()
                        )
                        .collect(Collectors.toList());

                table.setItems(
                        FXCollections.observableArrayList(ranking)
                );
                }

                default -> showError("Unknown report type.");
        }

        table.refresh();
        }


    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Report Error");
        alert.setHeaderText("Unable to generate report");
        alert.setContentText(message);
        alert.showAndWait();
    }
}

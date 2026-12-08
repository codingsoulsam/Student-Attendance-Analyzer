
package com.attendanceanalyzer.view;

import com.attendanceanalyzer.model.Course;
import com.attendanceanalyzer.model.Student;
import com.attendanceanalyzer.repository.CourseRepository;
import com.attendanceanalyzer.repository.StudentRepository;
import com.attendanceanalyzer.service.AttendanceService;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MarkAttendanceView extends VBox {

    private final CourseRepository courseRepository =
            new CourseRepository();

    private final StudentRepository studentRepository =
            new StudentRepository();

    private final AttendanceService attendanceService =
            new AttendanceService();

    private final ComboBox<Course> courseBox = new ComboBox<>();
    private final DatePicker datePicker =
            new DatePicker(LocalDate.now());

    private final VBox studentRows = new VBox(8);

    private final Map<Integer, ComboBox<String>> statusControls =
            new LinkedHashMap<>();

    public MarkAttendanceView() {
        setSpacing(16);
        setPadding(new Insets(25));
        setStyle("-fx-background-color: #f8fafc;");

        Label heading = new Label("Mark Attendance");
        heading.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "Select a course and date, then mark each student's status."
        );

        courseBox.setPromptText("Select Course");
        courseBox.setPrefWidth(280);

        datePicker.setPrefWidth(180);

        HBox selectionRow = new HBox(
                15,
                new VBox(5, new Label("Course"), courseBox),
                new VBox(5, new Label("Attendance Date"), datePicker)
        );
        selectionRow.setAlignment(Pos.CENTER_LEFT);

        HBox tableHeader = new HBox(15);
        tableHeader.setPadding(new Insets(10));
        tableHeader.setStyle(
                "-fx-background-color: #e2e8f0; " +
                "-fx-font-weight: bold;"
        );

        Label rollHeading = new Label("Roll Number");
        Label nameHeading = new Label("Student Name");
        Label statusHeading = new Label("Status");

        rollHeading.setPrefWidth(150);
        nameHeading.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nameHeading, Priority.ALWAYS);
        statusHeading.setPrefWidth(150);

        tableHeader.getChildren().addAll(
                rollHeading, nameHeading, statusHeading
        );

        ScrollPane scrollPane = new ScrollPane(studentRows);
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Button reloadButton = new Button("Load Students");
        reloadButton.setOnAction(event -> loadStudents());

        Button saveButton = new Button("Save Attendance");
        saveButton.setStyle(
                "-fx-background-color: #2563eb; " +
                "-fx-text-fill: white; -fx-font-weight: bold;"
        );
        saveButton.setOnAction(event -> saveAttendance());

        HBox actionRow = new HBox(10, reloadButton, saveButton);

        getChildren().addAll(
                heading, subtitle, selectionRow,
                tableHeader, scrollPane, actionRow
        );

        loadCourses();
        loadStudents();
    }

    private void loadCourses() {
        try {
            List<Course> courses = courseRepository.getAllCourses();

            courseBox.setItems(
                    FXCollections.observableArrayList(courses)
            );

            if (!courses.isEmpty()) {
                courseBox.getSelectionModel().selectFirst();
            }

        } catch (SQLException e) {
            showError("Could not load courses: " + e.getMessage());
        }
    }

    private void loadStudents() {
        try {
            List<Student> students = studentRepository.getAllStudents();

            studentRows.getChildren().clear();
            statusControls.clear();

            for (Student student : students) {
                ComboBox<String> statusBox = new ComboBox<>(
                        FXCollections.observableArrayList(
                                "Present", "Absent"
                        )
                );

                statusBox.setValue("Present");
                statusBox.setPrefWidth(150);

                statusControls.put(student.getStudentId(), statusBox);

                Label rollLabel = new Label(student.getRollNo());
                Label nameLabel = new Label(student.getFullName());

                rollLabel.setPrefWidth(150);
                nameLabel.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(nameLabel, Priority.ALWAYS);

                HBox row = new HBox(
                        15, rollLabel, nameLabel, statusBox
                );

                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(10));
                row.setStyle(
                        "-fx-background-color: white; " +
                        "-fx-border-color: #e2e8f0;"
                );

                studentRows.getChildren().add(row);
            }

            if (students.isEmpty()) {
                studentRows.getChildren().add(
                        new Label("No students found. Add students first.")
                );
            }

        } catch (SQLException e) {
            showError("Could not load students: " + e.getMessage());
        }
    }

    private void saveAttendance() {
        Course selectedCourse = courseBox.getValue();
        LocalDate selectedDate = datePicker.getValue();

        if (selectedCourse == null) {
            showError("Please select a course.");
            return;
        }

        if (selectedDate == null) {
            showError("Please select an attendance date.");
            return;
        }

        if (statusControls.isEmpty()) {
            showError("There are no students to mark.");
            return;
        }

        Map<Integer, String> statuses = new LinkedHashMap<>();

        for (Map.Entry<Integer, ComboBox<String>> entry
                : statusControls.entrySet()) {

            String status = entry.getValue().getValue();

            if (status == null) {
                showError("Please select a status for every student.");
                return;
            }

            statuses.put(entry.getKey(), status);
        }

        try {
            attendanceService.markAttendance(
                    selectedCourse.getCourseId(),
                    selectedDate,
                    statuses
            );

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Attendance Saved");
            alert.setHeaderText("Attendance recorded successfully");
            alert.setContentText(
                    "Course: " + selectedCourse.getCourseName()
                    + "\nDate: " + selectedDate
                    + "\nStudents recorded: " + statuses.size()
            );
            alert.showAndWait();

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());

        } catch (SQLException e) {
            showError(
                    "Attendance could not be saved. "
                    + "Check whether records already exist for this "
                    + "course and date.\n\nDetails: " + e.getMessage()
            );
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Attendance Error");
        alert.setHeaderText("Unable to complete the operation");
        alert.setContentText(message);
        alert.showAndWait();
    }
}

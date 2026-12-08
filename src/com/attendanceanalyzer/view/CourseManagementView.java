
package com.attendanceanalyzer.view;

import com.attendanceanalyzer.model.Course;
import com.attendanceanalyzer.repository.CourseRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

public class CourseManagementView extends VBox {

    private final CourseRepository repository = new CourseRepository();
    private final ObservableList<Course> courses =
            FXCollections.observableArrayList();

    private final TableView<Course> table = new TableView<>();

    public CourseManagementView() {
        setSpacing(15);
        setPadding(new Insets(25));
        setStyle("-fx-background-color: #f8fafc;");

        Label heading = new Label("Course Management");
        heading.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #0f172a;"
        );

        Label subtitle = new Label("View courses stored in the database.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");

        configureTable();

        Button refreshButton = new Button("Refresh Courses");
        refreshButton.setOnAction(event -> loadCourses());

        getChildren().addAll(heading, subtitle, table, refreshButton);

        loadCourses();
    }

    private void configureTable() {
        TableColumn<Course, Integer> idColumn =
                new TableColumn<>("Course ID");
        idColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        cell.getValue().getCourseId()
                )
        );

        TableColumn<Course, String> nameColumn =
                new TableColumn<>("Course Name");
        nameColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        cell.getValue().getCourseName()
                )
        );

        TableColumn<Course, Integer> semesterColumn =
                new TableColumn<>("Semester");
        semesterColumn.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        cell.getValue().getSemester()
                )
        );

        idColumn.setPrefWidth(120);
        nameColumn.setPrefWidth(450);
        semesterColumn.setPrefWidth(150);

        table.getColumns().addAll(
                idColumn, nameColumn, semesterColumn
        );

        table.setItems(courses);
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
        table.setPlaceholder(new Label("No courses found."));
        table.setPrefHeight(450);
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);
    }

    private void loadCourses() {
        try {
            List<Course> result = repository.getAllCourses();
            courses.setAll(result);
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText("Could not load courses");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}

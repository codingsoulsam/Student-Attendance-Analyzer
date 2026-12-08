
package com.attendanceanalyzer;

import com.attendanceanalyzer.database.DatabaseConnection;
import com.attendanceanalyzer.view.AttendanceReportsView;
import com.attendanceanalyzer.view.MarkAttendanceView;
import com.attendanceanalyzer.view.CourseManagementView;
import com.attendanceanalyzer.view.StudentManagementView;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private final BorderPane root = new BorderPane();
    private final VBox sidebar = new VBox(10);
    private final BorderPane pageArea = new BorderPane();

    private Button activeButton;

    private Label studentMetricValue;
    private Label courseMetricValue;
    private Label classesMetricValue;
    private Label attendanceRateValue;

    private Label overallPercentageLabel;
    private Label overviewInfoLabel;

    @Override
    public void start(Stage stage) {

        root.setLeft(createSidebar());
        root.setCenter(pageArea);

        showDashboard();

        Scene scene = new Scene(root, 1200, 760);

        File cssFile = new File("resources/css/dashboard.css");

        if (cssFile.exists()) {
            scene.getStylesheets().add(
                    cssFile.toURI().toString());
        }

        stage.setTitle("Student Attendance Analyzer");
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    private VBox createSidebar() {

        sidebar.getStyleClass().add("sidebar");

        Label brand = new Label("▣  Attendance\n      Analyzer");
        brand.getStyleClass().add("brand");
        sidebar.getChildren().add(brand);

        addNavigation("Dashboard", this::showDashboard);

        addNavigation("Students", () ->
                pageArea.setCenter(new StudentManagementView()));

        addNavigation("Courses", () ->
                pageArea.setCenter(new CourseManagementView()));

        addNavigation("Mark Attendance", () ->
                pageArea.setCenter(new MarkAttendanceView()));

        addNavigation("Attendance Analysis", () ->
                pageArea.setCenter(new AttendanceReportsView()));

        addNavigation("Shortage Report", () ->
                pageArea.setCenter(new AttendanceReportsView()));

        addNavigation("Ranking Report", () ->
                pageArea.setCenter(new AttendanceReportsView()));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        Label footer = new Label(
                "Student Attendance Analyzer\nVersion 1.0");

        footer.setStyle(
                "-fx-text-fill: #94a3b8; -fx-font-size: 11px;");

        sidebar.getChildren().add(footer);

        return sidebar;
    }

    private void addNavigation(String name, Runnable action) {

        Button button = new Button("   " + name);
        button.getStyleClass().add("sidebar-button");
        button.setMaxWidth(Double.MAX_VALUE);

        button.setOnAction(event -> {
            setActiveButton(button);
            action.run();
        });

        sidebar.getChildren().add(button);

        if (name.equals("Dashboard")) {
            setActiveButton(button);
        }
    }

    private void setActiveButton(Button button) {

        if (activeButton != null) {
            activeButton.getStyleClass().remove("active");
        }

        activeButton = button;

        if (!activeButton.getStyleClass().contains("active")) {
            activeButton.getStyleClass().add("active");
        }
    }

    private void showDashboard() {

        VBox page = new VBox(22);
        page.setPadding(new Insets(28));
        page.setStyle("-fx-background-color: #f3f6fb;");

        HBox heading = new HBox();
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);

        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Overview of student attendance and academic activity");
        subtitle.getStyleClass().add("page-subtitle");

        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label admin = new Label("Administrator");
        admin.setStyle(
                "-fx-text-fill: #334155; -fx-font-weight: bold;");

        heading.getChildren().addAll(titleBox, spacer, admin);

        HBox metrics = new HBox(16);

        VBox studentCard = createMetric(
                "Total Students", "0", "Registered students");

        VBox courseCard = createMetric(
                "Total Courses", "0", "Available courses");

        VBox classesCard = createMetric(
                "Classes Held", "0", "Recorded class sessions");

        VBox attendanceCard = createMetric(
                "Attendance Rate", "0%", "Overall attendance");

        metrics.getChildren().addAll(
                studentCard,
                courseCard,
                classesCard,
                attendanceCard
        );

        HBox.setHgrow(studentCard, Priority.ALWAYS);
        HBox.setHgrow(courseCard, Priority.ALWAYS);
        HBox.setHgrow(classesCard, Priority.ALWAYS);
        HBox.setHgrow(attendanceCard, Priority.ALWAYS);

        HBox lowerPanels = new HBox(18);
        lowerPanels.setAlignment(Pos.TOP_LEFT);

        VBox overview = new VBox(16);
        overview.getStyleClass().add("panel");
        HBox.setHgrow(overview, Priority.ALWAYS);

        Label overviewTitle = new Label("Overall Attendance");
        overviewTitle.getStyleClass().add("panel-title");

        overallPercentageLabel =
                new Label("Loading attendance...");

        overallPercentageLabel.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold;"
                        + "-fx-text-fill: #2563eb;");

        overviewInfoLabel =
                new Label("Loading attendance summary...");

        overviewInfoLabel.setWrapText(true);
        overviewInfoLabel.getStyleClass().add("secondary-text");

        Label progressTitle = new Label("Attendance progress");
        progressTitle.getStyleClass().add("secondary-text");

        Region progressTrack = new Region();
        progressTrack.getStyleClass().add("progress-track");
        progressTrack.setMinHeight(12);
        progressTrack.setMaxHeight(12);

        overview.getChildren().addAll(
                overviewTitle,
                overallPercentageLabel,
                overviewInfoLabel,
                progressTitle,
                progressTrack
        );

        VBox activity = new VBox(14);
        activity.getStyleClass().add("panel");
        HBox.setHgrow(activity, Priority.ALWAYS);

        Label activityTitle = new Label("Recent Activity");
        activityTitle.getStyleClass().add("panel-title");

        Label activityInfo = new Label(
                "Dashboard metrics are loaded from MySQL.");

        activityInfo.getStyleClass().add("secondary-text");
        activityInfo.setWrapText(true);

        Label nextStep = new Label(
                "Use the sidebar to manage students, courses "
                        + "and attendance.");

        nextStep.setWrapText(true);
        nextStep.setStyle("-fx-text-fill: #334155;");

        activity.getChildren().addAll(
                activityTitle, activityInfo, nextStep);

        lowerPanels.getChildren().addAll(overview, activity);

        page.getChildren().addAll(
                heading, metrics, lowerPanels);

        pageArea.setCenter(page);

        loadDashboardMetrics();
    }

    private VBox createMetric(
            String name, String value, String description) {

        VBox card = new VBox(9);
        card.getStyleClass().add("metric-card");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label label = new Label(name);
        label.getStyleClass().add("metric-label");

        Label number = new Label(value);
        number.getStyleClass().add("metric-value");

        switch (name) {
            case "Total Students":
                studentMetricValue = number;
                break;

            case "Total Courses":
                courseMetricValue = number;
                break;

            case "Classes Held":
                classesMetricValue = number;
                break;

            case "Attendance Rate":
                attendanceRateValue = number;
                break;

            default:
                break;
        }

        Label info = new Label(description);
        info.getStyleClass().add("secondary-text");
        info.setWrapText(true);

        card.getChildren().addAll(label, number, info);

        return card;
    }

    private void loadDashboardMetrics() {

        String sql =
                "SELECT "
                + "(SELECT COUNT(*) FROM student) AS students, "
                + "(SELECT COUNT(*) FROM course) AS courses, "
                + "(SELECT COUNT(*) FROM ("
                + " SELECT DISTINCT course_id, attendance_date "
                + " FROM attendance"
                + ") AS sessions) AS classes_held, "
                + "(SELECT COUNT(*) FROM attendance "
                + " WHERE LOWER(status) = 'present') AS present_count, "
                + "(SELECT COUNT(*) FROM attendance) AS total_records";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                int students = rs.getInt("students");
                int courses = rs.getInt("courses");
                int classes = rs.getInt("classes_held");
                int present = rs.getInt("present_count");
                int total = rs.getInt("total_records");

                double rate = total == 0
                        ? 0.0
                        : (present * 100.0) / total;

                studentMetricValue.setText(
                        String.valueOf(students));

                courseMetricValue.setText(
                        String.valueOf(courses));

                classesMetricValue.setText(
                        String.valueOf(classes));

                attendanceRateValue.setText(
                        String.format("%.1f%%", rate));

                overallPercentageLabel.setText(
                        String.format("%.1f%% Attendance", rate));

                overviewInfoLabel.setText(
                        present + " present records out of "
                                + total + " total attendance records.");
            }

        } catch (SQLException ex) {

            studentMetricValue.setText("-");
            courseMetricValue.setText("-");
            classesMetricValue.setText("-");
            attendanceRateValue.setText("-");

            overallPercentageLabel.setText(
                    "Unable to load attendance");

            overviewInfoLabel.setText(
                    "Database error: " + ex.getMessage());

            System.err.println(
                    "Dashboard loading error: " + ex.getMessage());
        }
    }

    private void showPlaceholder(
            String titleText, String descriptionText) {

        VBox page = new VBox(20);
        page.setPadding(new Insets(32));
        page.setStyle("-fx-background-color: #f3f6fb;");

        Label title = new Label(titleText);
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(descriptionText);
        subtitle.getStyleClass().add("page-subtitle");

        VBox panel = new VBox(14);
        panel.getStyleClass().add("panel");
        panel.setMaxWidth(Double.MAX_VALUE);

        Label panelTitle = new Label("Getting Started");
        panelTitle.getStyleClass().add("panel-title");

        Label message = new Label(
                "This screen is ready for implementation. "
                        + "We will add the required forms, tables, "
                        + "validation and MySQL integration next.");

        message.setWrapText(true);

        panel.getChildren().addAll(panelTitle, message);
        page.getChildren().addAll(title, subtitle, panel);

        pageArea.setCenter(page);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

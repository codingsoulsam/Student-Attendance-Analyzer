package com.attendanceanalyzer.view;

import com.attendanceanalyzer.model.Student;
import com.attendanceanalyzer.repository.StudentRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.sql.SQLException;
import java.util.List;

public class StudentManagementView extends BorderPane {

    private final StudentRepository repository = new StudentRepository();

    private final ObservableList<Student> students =
            FXCollections.observableArrayList();

    private final TextField rollField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final ComboBox<String> departmentBox = new ComboBox<>();
    private final ComboBox<Integer> yearBox = new ComboBox<>();
    private final TextField searchField = new TextField();

    private final TableView<Student> table = new TableView<>();

    private final Label statusLabel = new Label();
    private Student selectedStudent;

    public StudentManagementView() {
        setPadding(new Insets(28));
        setStyle("-fx-background-color: #f3f6fb;");

        setTop(createHeader());
        setCenter(createContent());

        loadStudents();
    }

    private VBox createHeader() {
        Label title = new Label("Student Management");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Register, search, update and manage student records");
        subtitle.getStyleClass().add("page-subtitle");

        VBox header = new VBox(6, title, subtitle);
        header.setPadding(new Insets(0, 0, 22, 0));
        return header;
    }

    private VBox createContent() {
        VBox content = new VBox(20);

        VBox form = new VBox(14);
        form.getStyleClass().add("panel");

        Label formTitle = new Label("Student Details");
        formTitle.getStyleClass().add("panel-title");

        rollField.setPromptText("e.g. MCA001");
        nameField.setPromptText("Enter full name");
        emailField.setPromptText("Enter email address");

        departmentBox.setItems(FXCollections.observableArrayList("MCA", "BCA", "BBA", "Other"));
        departmentBox.setValue("MCA");
        departmentBox.setMaxWidth(Double.MAX_VALUE);

        yearBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4));
        yearBox.setValue(1);
        yearBox.setMaxWidth(Double.MAX_VALUE);

        GridPane fields = new GridPane();
        fields.setHgap(16);
        fields.setVgap(12);

        addField(fields, "Roll Number", rollField, 0, 0);
        addField(fields, "Full Name", nameField, 1, 0);
        addField(fields, "Email", emailField, 0, 1);
        addField(fields, "Department", departmentBox, 1, 1);
        addField(fields, "Academic Year", yearBox, 0, 2);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);

        fields.getColumnConstraints().addAll(col1, col2);

        Button addButton = new Button("Add Student");
        addButton.getStyleClass().add("primary-button");
        addButton.setOnAction(e -> addStudent());

        Button updateButton = new Button("Update");
        updateButton.getStyleClass().add("primary-button");
        updateButton.setOnAction(e -> updateStudent());

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle(
                "-fx-background-color: #dc2626; -fx-text-fill: white;"
                        + "-fx-background-radius: 7; -fx-padding: 10 16;");
        deleteButton.setOnAction(e -> deleteStudent());

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> clearForm());

        HBox actions = new HBox(10,addButton, updateButton, deleteButton, clearButton);

        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-text-fill: #475569;");

        form.getChildren().addAll(
                formTitle, fields, actions, statusLabel);
        VBox tablePanel = new VBox(14);
        tablePanel.getStyleClass().add("panel");
        HBox tableHeader = new HBox(12);
        tableHeader.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Label tableTitle = new Label("Registered Students");
        tableTitle.getStyleClass().add("panel-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        searchField.setPromptText("Search roll number, name or email...");
        searchField.setPrefWidth(280);
        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> searchStudents(newValue));
        tableHeader.getChildren().addAll(tableTitle, spacer, searchField);
        configureTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        tablePanel.getChildren().addAll(tableHeader, table);
        content.getChildren().addAll(form, tablePanel);
        return content;
    }
    private void addField(GridPane grid, String labelText,
                          Control control, int col, int row) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
        VBox box = new VBox(6, label, control);
        if (control instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        grid.add(box, col, row);
    }

    

private void configureTable() {
    TableColumn<Student, String> rollColumn =
            new TableColumn<>("Roll Number");
    rollColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(
                cell.getValue().getRollNo() ));

    TableColumn<Student, String> nameColumn =
            new TableColumn<>("Full Name");
    nameColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(
                cell.getValue().getFullName() ));

    TableColumn<Student, String> emailColumn =
            new TableColumn<>("Email");
    emailColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(
                cell.getValue().getEmail() ) );

    TableColumn<Student, String> departmentColumn =
            new TableColumn<>("Department");
    departmentColumn.setCellValueFactory(
            cell -> new ReadOnlyStringWrapper(
                cell.getValue().getDepartment() ) );

    TableColumn<Student, Integer> yearColumn =
            new TableColumn<>("Year");
    yearColumn.setCellValueFactory(
            cell -> new ReadOnlyObjectWrapper<>(
                cell.getValue().getAcademicYear()  ));

    TableColumn<Student, Void> selectColumn =
            new TableColumn<>("Action");

    selectColumn.setSortable(false);
    selectColumn.setCellFactory(column -> new TableCell<>() {
        private final Button selectButton = new Button("Select");

        {
            selectButton.getStyleClass().add("primary-button");
            selectButton.setOnAction(event -> {
                Student student = getTableView()
                        .getItems().get(getIndex());
                selectStudent(student);
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : selectButton);
        }
    });

    table.getColumns().setAll(
            rollColumn,
            nameColumn,
            emailColumn,
            departmentColumn,
            yearColumn,
            selectColumn
    );

    table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY);

    table.setItems(students);
    table.setPlaceholder(new Label("No students found."));

    table.getSelectionModel().selectedItemProperty()
            .addListener((obs, oldStudent, newStudent) -> {
                if (newStudent != null) {
                    selectedStudent = newStudent;
                    fillForm(newStudent);
                }
            });

    table.setRowFactory(tv -> {
        TableRow<Student> row = new TableRow<>();

        row.setOnMouseClicked(event -> {
            if (!row.isEmpty()) {
                selectStudent(row.getItem());
            }
        });

        return row;
    });
}
    
    private void selectStudent(Student student) {
        selectedStudent = student;
        table.getSelectionModel().select(student);
        fillForm(student);
        statusLabel.setText("Selected student: " + student.getFullName());
    }


    
     private void loadStudents() {
      try {
        List<Student> result = repository.getAllStudents();

        System.out.println("Students fetched: " + result.size());

                students.setAll(result);

        statusLabel.setText("Total students: " + students.size());

     }  catch (SQLException e) {
        e.printStackTrace();
        showError("Could not load students", e);
     }
    }

    private void searchStudents(String keyword) {
        try {
            List<Student> result = keyword == null || keyword.isBlank()
                    ? repository.getAllStudents()
                    : repository.searchStudents(keyword.trim());
            students.setAll(result);
        } catch (SQLException ex) {
            showError("Search failed", ex);
        }
    }

    private void addStudent() {
        if (!validateForm()) {
            return;
        }

        try {
            repository.addStudent(readForm(0));
            loadStudents();
            clearForm();
            statusLabel.setText("Student added successfully.");
        } catch (SQLException ex) {
          showError("Could not add student. Check duplicate roll numbers.",ex);
        }
    }

    private void updateStudent() {
        if (selectedStudent == null) {
            statusLabel.setText("Select a student from the table first.");
            return;
        }

        if (!validateForm()) {
            return;
        }
        try {
            Student updated = readForm(selectedStudent.getStudentId());
            repository.updateStudent(updated);
            loadStudents();
            clearForm();
            statusLabel.setText("Student updated successfully.");
        } catch (SQLException ex) {
            showError("Could not update student", ex);
        }
    }

    private void deleteStudent() {
        if (selectedStudent == null) {
            statusLabel.setText("Select a student to delete.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete Student");
        confirmation.setHeaderText("Delete " + selectedStudent.getFullName() + "?");
        confirmation.setContentText("This action cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)!= ButtonType.OK) {
            return;
        }
        try {
            repository.deleteStudent(selectedStudent.getStudentId());
            loadStudents();
            clearForm();
            statusLabel.setText("Student deleted successfully.");
        } catch (SQLException ex) {
            showError("Could not delete student", ex);
        }
    }
    private boolean validateForm() {
        if (rollField.getText().isBlank()|| nameField.getText().isBlank()
                || departmentBox.getValue() == null|| yearBox.getValue() == null) {
            statusLabel.setText("Roll number, name, department and year are required.");
            return false;
        }
        String email = emailField.getText().trim();
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            statusLabel.setText("Enter a valid email address.");
            return false;
        }
        return true;
    }
    private Student readForm(int studentId) {
        return new Student(
                studentId,
                rollField.getText().trim(),
                nameField.getText().trim(),
                emailField.getText().trim(),
                departmentBox.getValue(),
                yearBox.getValue()
        );
    }

    private void fillForm(Student student) {
        rollField.setText(student.getRollNo());
        nameField.setText(student.getFullName());
        emailField.setText(student.getEmail());
        departmentBox.setValue(student.getDepartment());
        yearBox.setValue(student.getAcademicYear());
    }

    private void clearForm() {
        selectedStudent = null;
        table.getSelectionModel().clearSelection();

        rollField.clear();
        nameField.clear();
        emailField.clear();
        departmentBox.setValue("MCA");
        yearBox.setValue(1);
    }

    private void showError(String message, Exception ex) {
        statusLabel.setText(message + ": " + ex.getMessage());

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Student Management Error");
        alert.setHeaderText(message);
        alert.setContentText(ex.getMessage());
        alert.showAndWait();
    }
}

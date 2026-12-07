package ru.kafpin.testfx.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import ru.kafpin.testfx.dao.StudentApiDao;
import ru.kafpin.testfx.models.Department;
import ru.kafpin.testfx.models.Student;
import ru.kafpin.testfx.models.StudentDTO;

import java.util.Optional;

public class MainController {

    @FXML
    private TextField tfId;
    @FXML
    private TextField tfDepartment;

    @FXML
    private TableView<Student> tableStudents;
    @FXML
    private TableColumn<Student, String> colName;
    @FXML
    private TableColumn<Student, Number> colAge;
    @FXML
    private TableColumn<Student, String> colDepartment;

    private final StudentApiDao studentDao = new StudentApiDao();
    private final ObservableList<Student> studentsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Настройка колонок таблицы
        colName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        colAge.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getAge()));
        colDepartment.setCellValueFactory(cell -> {
            Department dept = cell.getValue().getDepartment();
            return new SimpleStringProperty(dept != null ? dept.getTitle() : "");
        });

        tableStudents.setItems(studentsList);
        loadAllStudents();
    }

    private void loadAllStudents() {
        studentsList.setAll(studentDao.findAll());
    }

    @FXML
    private void onNewClick() {
        Optional<StudentDTO> result = showStudentDialog("Новый студент", null);
        result.ifPresent(dto -> {
            studentDao.saveDto(dto);
            loadAllStudents();
        });
    }

    @FXML
    private void onEditClick() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите студента в таблице для редактирования!");
            return;
        }

        Optional<StudentDTO> result = showStudentDialog("Редактирование студента", selected);
        result.ifPresent(dto -> {
            selected.setName(dto.getName());
            selected.setAge(dto.getAge());
            if (selected.getDepartment() == null) {
                selected.setDepartment(new Department(dto.getDepartment()));
            } else {
                selected.getDepartment().setTitle(dto.getDepartment());
            }
            studentDao.update(selected);
            loadAllStudents();
        });
    }

    @FXML
    private void onDeleteClick() {
        Student selected = tableStudents.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Внимание", "Выберите студента в таблице для удаления!");
            return;
        }
        studentDao.delete(selected);
        loadAllStudents();
    }

    @FXML
    private void onFindByIdClick() {
        String idText = tfId.getText().trim();
        if (idText.isEmpty()) {
            showAlert("Ошибка", "Введите id студента!");
            return;
        }
        try {
            Long id = Long.parseLong(idText);
            Student student = studentDao.findById(id);
            if (student != null) {
                studentsList.setAll(student);
            } else {
                studentsList.clear();
                showAlert("Результат", "Студент с id=" + id + " не найден.");
            }
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "ID должен быть числом!");
        }
    }

    @FXML
    private void onFindByGroupClick() {
        String dep = tfDepartment.getText().trim();
        studentsList.setAll(studentDao.findByDepartment(dep));
    }

    @FXML
    private void onClearClick() {
        tfId.clear();
        tfDepartment.clear();
        loadAllStudents();
    }

    // Диалоговое окно для создания или редактирования студента
    private Optional<StudentDTO> showStudentDialog(String title, Student existing) {
        Dialog<StudentDTO> dialog = new Dialog<>();
        dialog.setTitle(title);

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 100, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Имя");
        TextField ageField = new TextField();
        ageField.setPromptText("Возраст");
        TextField depField = new TextField();
        depField.setPromptText("Группа (например, ПИн-119)");

        if (existing != null) {
            nameField.setText(existing.getName());
            ageField.setText(String.valueOf(existing.getAge()));
            if (existing.getDepartment() != null) {
                depField.setText(existing.getDepartment().getTitle());
            }
        }

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Возраст:"), 0, 1);
        grid.add(ageField, 1, 1);
        grid.add(new Label("Группа:"), 0, 2);
        grid.add(depField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    int age = Integer.parseInt(ageField.getText().trim());
                    return new StudentDTO(nameField.getText().trim(), age, depField.getText().trim());
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Возраст должен быть целым числом!");
                    return null;
                }
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
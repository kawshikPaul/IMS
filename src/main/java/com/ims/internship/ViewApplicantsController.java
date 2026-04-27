package com.ims.internship;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import java.sql.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ViewApplicantsController {

    @FXML private ComboBox<String> internshipFilter;
    @FXML private TextField searchField;
    @FXML private TableView<Applicant> table;
    @FXML private TableColumn<Applicant, String> nameCol;
    @FXML private TableColumn<Applicant, String> universityCol;
    @FXML private TableColumn<Applicant, String> subjectCol;
    @FXML private TableColumn<Applicant, String> cgpaCol;
    @FXML private TableColumn<Applicant, String> skillsCol;
    @FXML private TableColumn<Applicant, String> statusCol;
    @FXML private TableColumn<Applicant, Void> actionCol;
    @FXML private Label totalCountLabel;
    @FXML private Label selectedInternshipLabel;

    private final ObservableList<Applicant> data = FXCollections.observableArrayList();
    private Map<String, Integer> internshipMap = new HashMap<>();

    @FXML
    public void initialize() {
        setupTableColumns();
        loadInternships();

        searchField.textProperty().addListener((obs, old, newVal) -> loadApplicants());

        internshipFilter.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                loadApplicants();
            }
        });
    }

    private void setupTableColumns() {
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        universityCol.setCellValueFactory(new PropertyValueFactory<>("university"));
        subjectCol.setCellValueFactory(new PropertyValueFactory<>("subject"));
        cgpaCol.setCellValueFactory(new PropertyValueFactory<>("cgpa"));
        skillsCol.setCellValueFactory(new PropertyValueFactory<>("skills"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        actionCol.setCellFactory(col -> new TableCell<Applicant, Void>() {
            private final Button viewResumeBtn = new Button("📄 View Resume");
            private final Button acceptBtn = new Button("✅ Accept");
            private final Button rejectBtn = new Button("❌ Reject");
            private final HBox buttons = new HBox(5, viewResumeBtn, acceptBtn, rejectBtn);

            {
                viewResumeBtn.setStyle("-fx-background-color: #3B82F6; -fx-text-fill: white; -fx-font-size: 11; -fx-background-radius: 5;");
                acceptBtn.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-size: 11; -fx-background-radius: 5;");
                rejectBtn.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-size: 11; -fx-background-radius: 5;");

                viewResumeBtn.setOnAction(event -> {
                    Applicant applicant = getTableView().getItems().get(getIndex());
                    viewResume(applicant.getId());
                });

                acceptBtn.setOnAction(event -> {
                    Applicant applicant = getTableView().getItems().get(getIndex());
                    updateStatus(applicant.getId(), "ACCEPTED");
                });

                rejectBtn.setOnAction(event -> {
                    Applicant applicant = getTableView().getItems().get(getIndex());
                    updateStatus(applicant.getId(), "REJECTED");
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);
                }
            }
        });
    }

    private void loadInternships() {
        internshipFilter.getItems().clear();
        internshipFilter.getItems().add("All Internships");

        try (Connection con = DB.connect()) {
            String sql = "SELECT id, title FROM internships WHERE company_user_id = ? AND status = 'APPROVED' ORDER BY created_at DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, Session.getUserId());

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String title = rs.getString("title");
                String display = id + " - " + title;
                internshipFilter.getItems().add(display);
                internshipMap.put(display, id);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        internshipFilter.setValue("All Internships");
    }

    private void loadApplicants() {
        data.clear();

        String selectedInternship = internshipFilter.getValue();
        String keyword = searchField.getText().trim();

        StringBuilder sql = new StringBuilder("""
            SELECT a.id, u.full_name, 
                   COALESCE(s.university, '') as university,
                   COALESCE(s.subject, '') as subject,
                   COALESCE(s.cgpa, '') as cgpa,
                   COALESCE(s.skills, '') as skills,
                   a.status,
                   i.title as internship_title
            FROM applications a
            JOIN users u ON a.student_user_id = u.id
            LEFT JOIN students s ON s.user_id = u.id
            JOIN internships i ON a.internship_id = i.id
            WHERE i.company_user_id = ?
            AND a.admin_status = 'APPROVED'
            """);

        if (selectedInternship != null && !selectedInternship.equals("All Internships")) {
            int internshipId = internshipMap.get(selectedInternship);
            sql.append(" AND a.internship_id = ").append(internshipId);
            selectedInternshipLabel.setText("Showing: " + selectedInternship);
        } else {
            selectedInternshipLabel.setText("Showing: All Internships");
        }

        if (!keyword.isEmpty()) {
            sql.append(" AND (u.full_name LIKE '%").append(keyword)
                    .append("%' OR s.university LIKE '%").append(keyword)
                    .append("%' OR s.subject LIKE '%").append(keyword)
                    .append("%' OR s.skills LIKE '%").append(keyword)
                    .append("%' OR s.cgpa LIKE '%").append(keyword).append("%')");
        }

        sql.append(" ORDER BY a.applied_at DESC");

        try (Connection con = DB.connect();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            ps.setInt(1, Session.getUserId());

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                data.add(new Applicant(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("university"),
                        rs.getString("subject"),
                        rs.getString("cgpa"),
                        rs.getString("skills"),
                        rs.getString("status")
                ));
            }

            table.setItems(data);
            totalCountLabel.setText("Total: " + data.size() + " applicants");

        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to load applicants");
        }
    }

    private void viewResume(int applicationId) {
        try (Connection con = DB.connect()) {
            String sql = """
                SELECT s.resume, s.resume_name 
                FROM applications a
                JOIN students s ON a.student_user_id = s.user_id
                WHERE a.id = ?
                """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, applicationId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                byte[] resumeData = rs.getBytes("resume");
                String resumeName = rs.getString("resume_name");

                if (resumeData != null && resumeName != null) {
                    String tempDir = System.getProperty("java.io.tmpdir");
                    File tempFile = new File(tempDir + "/" + resumeName);
                    java.nio.file.Files.write(tempFile.toPath(), resumeData);
                    java.awt.Desktop.getDesktop().open(tempFile);
                } else {
                    AlertUtil.showInfo("No Resume", "This applicant hasn't uploaded a resume yet.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to open resume");
        }
    }

    private void updateStatus(int applicationId, String status) {
        if (!AlertUtil.showConfirmation("Confirm", "Are you sure you want to " + status + " this applicant?")) {
            return;
        }

        try (Connection con = DB.connect()) {
            String sql = "UPDATE applications SET status = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, applicationId);

            int updated = ps.executeUpdate();
            if (updated > 0) {
                AlertUtil.showInfo("Success", "Application " + status.toLowerCase() + " successfully!");
                loadApplicants();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to update status");
        }
    }

    @FXML
    private void handleBack() {
        Main.loadScene("CompanyDashboard.fxml", 900, 650, "Company Dashboard");
    }
}
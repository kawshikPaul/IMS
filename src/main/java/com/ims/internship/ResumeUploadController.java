package com.ims.internship;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileInputStream;
import java.sql.*;
public class ResumeUploadController {

    @FXML private Label fileNameLabel;
    @FXML private Label fileSizeLabel;
    @FXML private Label uploadStatusLabel;
    @FXML private Label lastUpdatedLabel;
    @FXML private Button uploadButton;
    @FXML private Button viewButton;
    @FXML private Button downloadButton;
    @FXML private Button removeButton;
    @FXML private ProgressBar uploadProgress;
    @FXML private VBox resumeInfoBox;

    private File selectedFile;
    private boolean hasResume = false;
    private byte[] currentResumeData;
    private String currentResumeName;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    @FXML
    public void initialize() {
        uploadProgress.setVisible(false);
        checkExistingResume();
    }

    private void checkExistingResume() {
        String sql = "SELECT resume, resume_name, resume_updated_at FROM students WHERE user_id = ?";

        try (Connection con = DB.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Session.getUserId());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                currentResumeData = rs.getBytes("resume");
                currentResumeName = rs.getString("resume_name");
                Timestamp updatedAt = rs.getTimestamp("resume_updated_at");

                if (currentResumeData != null && currentResumeData.length > 0) {
                    hasResume = true;
                    displayResumeInfo(currentResumeName, updatedAt);
                    enableResumeButtons(true);
                    System.out.println("✅ Existing resume found: " + currentResumeName);
                } else {
                    enableResumeButtons(false);
                    fileNameLabel.setText("No resume uploaded");
                    System.out.println("ℹ️ No resume found for user: " + Session.getUserId());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println(" Database error: " + e.getMessage());
            AlertUtil.showError("Database Error", "Failed to check resume: " + e.getMessage());
        }
    }

    private void displayResumeInfo(String fileName, Timestamp updatedAt) {
        resumeInfoBox.setVisible(true);
        fileNameLabel.setText("📄 " + fileName);

        if (updatedAt != null) {
            lastUpdatedLabel.setText("Last updated: " + updatedAt.toString());
        }
    }

    private void enableResumeButtons(boolean enabled) {
        viewButton.setDisable(!enabled);
        downloadButton.setDisable(!enabled);
        removeButton.setDisable(!enabled);
        uploadButton.setText(enabled ? "Replace Resume" : "Upload Resume");
    }

    @FXML
    private void handleUpload() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Resume/CV");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
                new FileChooser.ExtensionFilter("Word Documents", "*.doc", "*.docx")
        );

        selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            validateAndUpload();
        }
    }

    private void validateAndUpload() {

        if (selectedFile.length() > MAX_FILE_SIZE) {
            AlertUtil.showError("File Too Large", "File size must be less than 5MB");
            return;
        }

        String fileName = selectedFile.getName().toLowerCase();
        if (!fileName.endsWith(".pdf") && !fileName.endsWith(".doc") && !fileName.endsWith(".docx")) {
            AlertUtil.showError("Invalid Format", "Please select PDF or Word document only");
            return;
        }

        fileNameLabel.setText("Uploading: " + selectedFile.getName());
        fileSizeLabel.setText("Size: " + formatFileSize(selectedFile.length()));
        uploadProgress.setVisible(true);
        uploadProgress.setProgress(0.5);

        uploadToDatabase();
    }

    private void uploadToDatabase() {
        String sql = "UPDATE students SET resume = ?, resume_name = ?, resume_type = ?, resume_updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";

        try (Connection con = DB.connect();
             FileInputStream fis = new FileInputStream(selectedFile);
             PreparedStatement ps = con.prepareStatement(sql)) {

            byte[] fileData = new byte[(int) selectedFile.length()];
            fis.read(fileData);

            System.out.println("📄 File size: " + fileData.length + " bytes");
            System.out.println("👤 User ID: " + Session.getUserId());

            ps.setBytes(1, fileData);
            ps.setString(2, selectedFile.getName());
            ps.setString(3, getFileExtension(selectedFile.getName()));
            ps.setInt(4, Session.getUserId());

            int updated = ps.executeUpdate();
            System.out.println("📊 Database updated: " + updated + " rows");

            if (updated > 0) {
                uploadProgress.setProgress(1.0);
                currentResumeData = fileData;
                currentResumeName = selectedFile.getName();
                hasResume = true;

                uploadStatusLabel.setText("✅ Uploaded successfully!");
                displayResumeInfo(selectedFile.getName(), new Timestamp(System.currentTimeMillis()));
                enableResumeButtons(true);

                AlertUtil.showInfo("Success", "Resume uploaded successfully!");
            } else {
                uploadStatusLabel.setText(" Upload failed - User not found");
                AlertUtil.showError("Error", "Student record not found");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println(" SQL Error: " + e.getMessage());
            uploadStatusLabel.setText(" Database error");
            AlertUtil.showError("Database Error", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(" Error: " + e.getMessage());
            uploadStatusLabel.setText(" Upload failed");
            AlertUtil.showError("Error", e.getMessage());
        } finally {
            uploadProgress.setVisible(false);
        }
    }

    @FXML
    private void handleView() {
        if (currentResumeData == null) return;

        try {
            String tempDir = System.getProperty("java.io.tmpdir");
            File tempFile = new File(tempDir + "/" + currentResumeName);
            java.nio.file.Files.write(tempFile.toPath(), currentResumeData);
            java.awt.Desktop.getDesktop().open(tempFile);
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to open file");
        }
    }

    @FXML
    private void handleDownload() {
        if (currentResumeData == null) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialFileName(currentResumeName);
        File file = fileChooser.showSaveDialog(null);

        if (file != null) {
            try {
                java.nio.file.Files.write(file.toPath(), currentResumeData);
                AlertUtil.showInfo("Success", "Resume downloaded successfully!");
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("Error", "Failed to download");
            }
        }
    }

    @FXML
    private void handleRemove() {
        if (!hasResume || !AlertUtil.showConfirmation("Confirm", "Remove resume?")) return;

        String sql = "UPDATE students SET resume = NULL, resume_name = NULL, resume_type = NULL, resume_updated_at = NULL WHERE user_id = ?";

        try (Connection con = DB.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Session.getUserId());
            int updated = ps.executeUpdate();

            if (updated > 0) {
                hasResume = false;
                currentResumeData = null;
                currentResumeName = null;
                resumeInfoBox.setVisible(false);
                fileNameLabel.setText("No resume uploaded");
                fileSizeLabel.setText("");
                lastUpdatedLabel.setText("");
                uploadStatusLabel.setText("");
                enableResumeButtons(false);
                AlertUtil.showInfo("Success", "Resume removed!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to remove resume");
        }
    }

    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return (size / 1024) + " KB";
        return (size / (1024 * 1024)) + " MB";
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }

    @FXML
    private void goBack() {
        Main.loadScene("StudentDashboard.fxml", 900, 650, "Student Dashboard");
    }
}
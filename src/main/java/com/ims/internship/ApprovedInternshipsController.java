package com.ims.internship;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import java.sql.*;

public class ApprovedInternshipsController {

    @FXML private GridPane cardsGrid;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterLocationBox;
    @FXML private ComboBox<String> filterDurationBox;
    @FXML private Label resultCountLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private int currentColumn = 0;
    private int currentRow = 0;
    private static final int CARDS_PER_ROW = 2;

    @FXML
    public void initialize() {
        loadingIndicator.setVisible(false);
        loadFilters();
        loadInternships("");
    }

    private void loadFilters() {
        filterLocationBox.getItems().addAll("All Locations", "Dhaka", "Chattogram", "Rajshahi", "Khulna", "Sylhet", "Barishal", "Rangpur", "Mymensingh");
        filterLocationBox.setValue("All Locations");

        filterDurationBox.getItems().addAll("All Durations", "1 Month", "2 Months", "3 Months", "6 Months", "1 Year");
        filterDurationBox.setValue("All Durations");
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        String location = filterLocationBox.getValue();
        String duration = filterDurationBox.getValue();

        StringBuilder filterQuery = new StringBuilder();

        if (!keyword.isEmpty()) {
            filterQuery.append(" AND (i.title LIKE '%").append(keyword).append("%' OR i.description LIKE '%").append(keyword).append("%')");
        }

        if (!"All Locations".equals(location)) {
            filterQuery.append(" AND i.location LIKE '%").append(location).append("%'");
        }

        if (!"All Durations".equals(duration)) {
            filterQuery.append(" AND i.duration LIKE '%").append(duration).append("%'");
        }

        loadInternships(filterQuery.toString());
    }

    @FXML
    private void handleReset() {
        searchField.clear();
        filterLocationBox.setValue("All Locations");
        filterDurationBox.setValue("All Durations");
        loadInternships("");
    }

    private void loadInternships(String additionalFilter) {
        cardsGrid.getChildren().clear();
        cardsGrid.getColumnConstraints().clear();

        for (int i = 0; i < CARDS_PER_ROW; i++) {
            ColumnConstraints colConst = new ColumnConstraints();
            colConst.setPercentWidth(100.0 / CARDS_PER_ROW);
            colConst.setHgrow(Priority.ALWAYS);
            cardsGrid.getColumnConstraints().add(colConst);
        }

        currentColumn = 0;
        currentRow = 0;

        loadingIndicator.setVisible(true);

        new Thread(() -> {
            Connection con = null;
            PreparedStatement ps = null;
            ResultSet rs = null;

            try {
                con = DB.connect();
                String sql = """
                    SELECT i.id, i.title, i.description, i.location, 
                           i.duration, i.stipend, i.created_at,
                           u.full_name as company_name, u.email as company_email,
                           (SELECT COUNT(*) FROM applications WHERE internship_id = i.id) as total_applicants
                    FROM internships i
                    JOIN users u ON i.company_user_id = u.id
                    WHERE i.status = 'APPROVED'
                    """ + additionalFilter + """
                    ORDER BY i.created_at DESC
                    """;

                ps = con.prepareStatement(sql);
                rs = ps.executeQuery();

                java.util.List<InternshipData> internships = new java.util.ArrayList<>();

                while (rs.next()) {
                    internships.add(new InternshipData(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("location"),
                            rs.getString("duration"),
                            rs.getString("stipend"),
                            rs.getString("company_name"),
                            rs.getString("company_email"),
                            rs.getInt("total_applicants"),
                            rs.getTimestamp("created_at")
                    ));
                }

                rs.close();
                ps.close();
                con.close();

                javafx.application.Platform.runLater(() -> {
                    try {
                        for (InternshipData data : internships) {
                            createInternshipCard(
                                    data.id, data.title, data.description,
                                    data.location, data.duration, data.stipend,
                                    data.companyName, data.companyEmail,
                                    data.totalApplicants, data.createdAt
                            );
                        }
                        resultCountLabel.setText(internships.size() + " internships found");
                        loadingIndicator.setVisible(false);

                        if (internships.isEmpty()) {
                            showNoResultsMessage();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

            } catch (SQLException e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    AlertUtil.showError("Error", "Failed to load internships");
                });
            } finally {
                // Ensure resources are closed
                try { if (rs != null) rs.close(); } catch (SQLException e) {}
                try { if (ps != null) ps.close(); } catch (SQLException e) {}
                try { if (con != null) con.close(); } catch (SQLException e) {}
            }
        }).start();
    }

    private static class InternshipData {
        int id; String title; String description; String location;
        String duration; String stipend; String companyName;
        String companyEmail; int totalApplicants; Timestamp createdAt;

        InternshipData(int id, String title, String description, String location,
                       String duration, String stipend, String companyName,
                       String companyEmail, int totalApplicants, Timestamp createdAt) {
            this.id = id; this.title = title; this.description = description;
            this.location = location; this.duration = duration; this.stipend = stipend;
            this.companyName = companyName; this.companyEmail = companyEmail;
            this.totalApplicants = totalApplicants; this.createdAt = createdAt;
        }
    }

    private void createInternshipCard(int id, String title, String description,
                                      String location, String duration, String stipend,
                                      String companyName, String companyEmail,
                                      int totalApplicants, Timestamp createdAt) {

        VBox card = new VBox(15);
        card.setStyle("""
            -fx-background-color: #1E293B;
            -fx-background-radius: 16;
            -fx-padding: 20;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 5);
            -fx-border-color: #334155;
            -fx-border-radius: 16;
            """);

        card.setOnMouseEntered(e ->
                card.setStyle("""
                -fx-background-color: #2D3B4F;
                -fx-background-radius: 16;
                -fx-padding: 20;
                -fx-effect: dropshadow(gaussian, rgba(37,99,235,0.3), 20, 0, 0, 8);
                -fx-border-color: #3B82F6;
                -fx-border-radius: 16;
                -fx-border-width: 2;
                """));

        card.setOnMouseExited(e ->
                card.setStyle("""
                -fx-background-color: #1E293B;
                -fx-background-radius: 16;
                -fx-padding: 20;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 5);
                -fx-border-color: #334155;
                -fx-border-radius: 16;
                """));

        HBox companyBadge = new HBox(8);
        companyBadge.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label companyIcon = new Label("🏢");
        companyIcon.setStyle("-fx-font-size: 16;");

        Label companyLabel = new Label(companyName);
        companyLabel.setStyle("""
            -fx-text-fill: #94A3B8;
            -fx-font-size: 13;
            -fx-font-weight: 600;
            """);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label daysAgo = new Label(getDaysAgo(createdAt));
        daysAgo.setStyle("""
            -fx-text-fill: #6B7280;
            -fx-font-size: 11;
            -fx-background-color: #2D3748;
            -fx-padding: 4 8;
            -fx-background-radius: 12;
            """);

        companyBadge.getChildren().addAll(companyIcon, companyLabel, spacer, daysAgo);

        Label titleLabel = new Label(title);
        titleLabel.setWrapText(true);
        titleLabel.setStyle("""
            -fx-text-fill: white;
            -fx-font-size: 20;
            -fx-font-weight: 800;
            -fx-font-family: 'Segoe UI Semibold';
            """);

        Text descriptionText = new Text(description.length() > 150 ?
                description.substring(0, 150) + "..." : description);
        descriptionText.setStyle("-fx-fill: #CBD5E1; -fx-font-size: 13;");

        TextFlow descriptionFlow = new TextFlow(descriptionText);
        descriptionFlow.setMaxHeight(60);

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(15);
        detailsGrid.setVgap(10);
        detailsGrid.setPadding(new Insets(5, 0, 5, 0));

        addDetailRow(detailsGrid, 0, 0, "📍", "Location:", location != null ? location : "Not specified");
        addDetailRow(detailsGrid, 1, 0, "⏱️", "Duration:", duration != null ? duration : "Not specified");

        addDetailRow(detailsGrid, 0, 1, "💰", "Stipend:", stipend != null && !stipend.isEmpty() ? stipend : "Unpaid");
        addDetailRow(detailsGrid, 1, 1, "👥", "Applicants:", String.valueOf(totalApplicants));

        Button applyBtn = new Button("Apply Now");
        applyBtn.setPrefHeight(40);
        applyBtn.setMaxWidth(Double.MAX_VALUE);
        applyBtn.setStyle("""
            -fx-background-color: linear-gradient(to right, #2563EB, #3B82F6);
            -fx-text-fill: white;
            -fx-font-size: 14;
            -fx-font-weight: 700;
            -fx-background-radius: 12;
            -fx-cursor: hand;
            """);

        applyBtn.setOnMouseEntered(e ->
                applyBtn.setStyle("""
                -fx-background-color: linear-gradient(to right, #1D4ED8, #2563EB);
                -fx-text-fill: white;
                -fx-font-size: 14;
                -fx-font-weight: 700;
                -fx-background-radius: 12;
                -fx-cursor: hand;
                """));

        applyBtn.setOnMouseExited(e ->
                applyBtn.setStyle("""
                -fx-background-color: linear-gradient(to right, #2563EB, #3B82F6);
                -fx-text-fill: white;
                -fx-font-size: 14;
                -fx-font-weight: 700;
                -fx-background-radius: 12;
                -fx-cursor: hand;
                """));

        applyBtn.setOnAction(e -> applyForInternship(id, applyBtn));

        card.getChildren().addAll(companyBadge, titleLabel, descriptionFlow, detailsGrid, applyBtn);

        cardsGrid.add(card, currentColumn, currentRow);
        GridPane.setMargin(card, new Insets(10));
        GridPane.setHgrow(card, Priority.ALWAYS);
        GridPane.setVgrow(card, Priority.ALWAYS);

        currentColumn++;
        if (currentColumn >= CARDS_PER_ROW) {
            currentColumn = 0;
            currentRow++;
        }
    }

    private void addDetailRow(GridPane grid, int col, int row, String icon, String label, String value) {
        HBox detailBox = new HBox(8);
        detailBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 14;");

        VBox textBox = new VBox(2);

        Label labelText = new Label(label);
        labelText.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 11;");

        Label valueText = new Label(value);
        valueText.setStyle("-fx-text-fill: white; -fx-font-size: 13; -fx-font-weight: 600;");
        valueText.setWrapText(true);

        textBox.getChildren().addAll(labelText, valueText);
        detailBox.getChildren().addAll(iconLabel, textBox);

        grid.add(detailBox, col, row);
    }

    private void showNoResultsMessage() {
        VBox messageBox = new VBox(20);
        messageBox.setAlignment(javafx.geometry.Pos.CENTER);
        messageBox.setPrefHeight(300);
        messageBox.setMaxWidth(Double.MAX_VALUE);

        Label iconLabel = new Label("🔍");
        iconLabel.setStyle("-fx-font-size: 48;");

        Label messageLabel = new Label("No internships found");
        messageLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18; -fx-font-weight: 600;");

        Label subMessage = new Label("Try adjusting your search filters");
        subMessage.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 14;");

        Button resetBtn = new Button("Reset Filters");
        resetBtn.setStyle("""
            -fx-background-color: #2563EB;
            -fx-text-fill: white;
            -fx-font-size: 14;
            -fx-padding: 10 20;
            -fx-background-radius: 8;
            """);
        resetBtn.setOnAction(e -> handleReset());

        messageBox.getChildren().addAll(iconLabel, messageLabel, subMessage, resetBtn);

        cardsGrid.add(messageBox, 0, 0, CARDS_PER_ROW, 1);
        GridPane.setHgrow(messageBox, Priority.ALWAYS);
    }

    private String getDaysAgo(Timestamp timestamp) {
        if (timestamp == null) return "Recently";

        long diff = System.currentTimeMillis() - timestamp.getTime();
        long days = diff / (1000 * 60 * 60 * 24);

        if (days == 0) return "Today";
        if (days == 1) return "Yesterday";
        if (days < 7) return days + " days ago";
        if (days < 30) return (days / 7) + " weeks ago";
        return (days / 30) + " months ago";
    }

    private void applyForInternship(int internshipId, Button button) {
        if (!Session.isAuthenticated() || !Session.isStudent()) {
            AlertUtil.showError("Error", "Please login as student to apply");
            return;
        }

        Connection con = null;
        PreparedStatement checkPs = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = DB.connect();

            String checkSql = "SELECT id FROM applications WHERE internship_id = ? AND student_user_id = ?";
            checkPs = con.prepareStatement(checkSql);
            checkPs.setInt(1, internshipId);
            checkPs.setInt(2, Session.getUserId());

            rs = checkPs.executeQuery();
            if (rs.next()) {
                AlertUtil.showInfo("Already Applied", "You have already applied for this internship");
                button.setText("Already Applied");
                button.setDisable(true);
                return;
            }

            String sql = "INSERT INTO applications (internship_id, student_user_id, status) VALUES (?, ?, 'APPLIED')";
            ps = con.prepareStatement(sql);
            ps.setInt(1, internshipId);
            ps.setInt(2, Session.getUserId());

            ps.executeUpdate();

            button.setText("✓ Applied");
            button.setStyle("""
                -fx-background-color: #10B981;
                -fx-text-fill: white;
                -fx-font-size: 14;
                -fx-font-weight: 700;
                -fx-background-radius: 12;
                """);
            button.setDisable(true);

            AlertUtil.showInfo("Success", "Application submitted successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getMessage().contains("Duplicate entry")) {
                AlertUtil.showInfo("Already Applied", "You have already applied for this internship");
                button.setText("Already Applied");
                button.setDisable(true);
            } else {
                AlertUtil.showError("Error", "Failed to apply: " + e.getMessage());
            }
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (checkPs != null) checkPs.close(); } catch (SQLException e) {}
            try { if (ps != null) ps.close(); } catch (SQLException e) {}
            try { if (con != null) con.close(); } catch (SQLException e) {}
        }
    }

    @FXML
    private void handleBack() {
        Main.loadScene("StudentDashboard.fxml", 900, 650, "Student Dashboard");
    }
}
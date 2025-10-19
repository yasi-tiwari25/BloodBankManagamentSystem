package com.bloodbank;

import com.bloodbank.model.BloodStock;
import com.bloodbank.model.Donor;
import com.bloodbank.util.HibernateUtil;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class MainApp extends Application {

    private static final String PRIMARY_COLOR = "#c0392b";
    private static final String SUCCESS_COLOR = "#27ae60";
    private static final String INFO_COLOR = "#2980b9";
    private static final String LIGHT_GREY_BACKGROUND = "#f4f4f4";

    private TableView<BloodStock> stockTable = new TableView<>();
    private ObservableList<BloodStock> stockData = FXCollections.observableArrayList();
    private ComboBox<String> searchBloodGroupCombo = new ComboBox<>();
    private ComboBox<String> searchStatusCombo = new ComboBox<>();


    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Blood Bank Management System");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-font-family: 'Arial';");

        // Header
        Label headerLabel = new Label("Blood Bank Management System");
        headerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        headerLabel.setTextFill(Color.WHITE);
        HBox headerBox = new HBox(headerLabel);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(20));
        headerBox.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        root.setTop(headerBox);

        // TabPane for different sections
        TabPane tabPane = new TabPane();
        Tab dashboardTab = new Tab("Dashboard", createDashboardPane());
        Tab donorTab = new Tab("Donor Registration & Donation", createDonorRegistrationPane());
        Tab stockTab = new Tab("Blood Stock Availability", createStockAvailabilityPane());

        dashboardTab.setClosable(false);
        donorTab.setClosable(false);
        stockTab.setClosable(false);

        tabPane.getTabs().addAll(dashboardTab, donorTab, stockTab);
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.show();

        loadStockData();
    }

    private VBox createDashboardPane() {
        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(25));
        dashboard.setAlignment(Pos.TOP_CENTER);
        dashboard.setStyle("-fx-background-color: " + LIGHT_GREY_BACKGROUND + ";");

        Text welcomeText = new Text("Welcome to the Blood Bank Portal");
        welcomeText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        welcomeText.setFill(Color.web(PRIMARY_COLOR));

        // Compatibility Chart
        GridPane chart = new GridPane();
        chart.setHgap(10);
        chart.setVgap(10);
        chart.setAlignment(Pos.CENTER);
        chart.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; -fx-border-color: #ddd; -fx-border-radius: 10;");

        String[][] compatibilityData = {
                {"Blood Type", "Donate Blood To", "Receive Blood From"},
                {"A+", "A+, AB+", "A+, A-, O+, O-"},
                {"O+", "O+, A+, B+, AB+", "O+, O-"},
                {"B+", "B+, AB+", "B+, B-, O+, O-"},
                {"AB+", "AB+", "Everyone"},
                {"A-", "A+, A-, AB+, AB-", "A-, O-"},
                {"O-", "Everyone", "O-"},
                {"B-", "B+, B-, AB+, AB-", "B-, O-"},
                {"AB-", "AB+, AB-", "A-, B-, AB-, O-"}
        };

        for (int row = 0; row < compatibilityData.length; row++) {
            for (int col = 0; col < compatibilityData[row].length; col++) {
                Label label = new Label(compatibilityData[row][col]);
                label.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
                label.setPadding(new Insets(5, 10, 5, 10));

                String style = "-fx-text-fill: #333;";
                if (row == 0) {
                    style = "-fx-font-weight: bold; -fx-background-color: " + PRIMARY_COLOR + "; -fx-text-fill: white;";
                }
                label.setStyle(style);
                GridPane.setHgrow(label, Priority.ALWAYS);
                label.setMaxWidth(Double.MAX_VALUE);
                if(col > 0) label.setAlignment(Pos.CENTER);
                chart.add(label, col, row);
            }
        }

        dashboard.getChildren().addAll(welcomeText, chart);
        return dashboard;
    }

    private ScrollPane createDonorRegistrationPane() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(40));
        grid.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        grid.setMaxWidth(650); // Increased width of the form grid

        VBox container = new VBox(grid);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(25));
        container.setStyle("-fx-background-color: " + LIGHT_GREY_BACKGROUND + ";");

        Label sceneTitle = new Label("Register New Donor and Donation");
        sceneTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        sceneTitle.setTextFill(Color.web("#333"));
        grid.add(sceneTitle, 0, 0, 2, 1);

        // Form fields with prompt text
        TextField fullNameField = new TextField();
        fullNameField.setPromptText("e.g., John Doe");
        ComboBox<String> bloodGroupCombo = new ComboBox<>();
        bloodGroupCombo.getItems().addAll("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
        bloodGroupCombo.setPromptText("Select Blood Group");
        TextField phoneField = new TextField();
        phoneField.setPromptText("e.g., 9876543210");
        TextField emailField = new TextField();
        emailField.setPromptText("e.g., john.doe@example.com");

        // Add labels and fields
        grid.add(new Label("Full Name:"), 0, 1);
        grid.add(fullNameField, 1, 1);
        grid.add(new Label("Blood Group:"), 0, 2);
        grid.add(bloodGroupCombo, 1, 2);
        grid.add(new Label("Phone Number:"), 0, 3);
        grid.add(phoneField, 1, 3);
        grid.add(new Label("Email Address:"), 0, 4);
        grid.add(emailField, 1, 4);

        // Styling form fields
        for (Node node : grid.getChildren()) {
            if (node instanceof TextField || node instanceof ComboBox) {
                node.setStyle("-fx-font-size: 14px; -fx-pref-height: 35px; -fx-background-radius: 5;");
            }
            if(node instanceof Label) {
                node.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #555;");
            }
        }
        sceneTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #333;");


        Button registerButton = new Button("Register Donor & Add Donation");
        styleButton(registerButton, SUCCESS_COLOR);

        HBox hbBtn = new HBox(10);
        hbBtn.setAlignment(Pos.BOTTOM_RIGHT);
        hbBtn.getChildren().add(registerButton);
        grid.add(hbBtn, 1, 6);

        registerButton.setOnAction(e -> {
            handleDonorRegistration(
                    fullNameField.getText(),
                    bloodGroupCombo.getValue(),
                    phoneField.getText(),
                    emailField.getText()
            );
            fullNameField.clear();
            bloodGroupCombo.getSelectionModel().clearSelection();
            phoneField.clear();
            emailField.clear();
        });

        return new ScrollPane(container);
    }

    private VBox createStockAvailabilityPane() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(25));
        vbox.setStyle("-fx-background-color: " + LIGHT_GREY_BACKGROUND + ";");

        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Filter by Blood Group:");
        searchLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        searchBloodGroupCombo.getItems().addAll("All", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
        searchBloodGroupCombo.setValue("All");
        searchBloodGroupCombo.setStyle("-fx-font-size: 14px;");

        Label statusLabel = new Label("Filter by Status:");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        searchStatusCombo.getItems().addAll("All", "Available", "Dispensed", "Expired");
        searchStatusCombo.setValue("All");
        searchStatusCombo.setStyle("-fx-font-size: 14px;");

        Button searchButton = new Button("Search");
        styleButton(searchButton, INFO_COLOR);
        searchButton.setOnAction(e -> loadStockData());

        searchBox.getChildren().addAll(searchLabel, searchBloodGroupCombo, statusLabel, searchStatusCombo, searchButton);

        // Table setup
        setupStockTable();
        stockTable.setItems(stockData);

        HBox actionButtons = new HBox(10);
        actionButtons.setAlignment(Pos.CENTER_RIGHT);
        Button updateButton = new Button("Update Status");
        Button deleteButton = new Button("Delete Record");

        styleButton(updateButton, INFO_COLOR);
        styleButton(deleteButton, PRIMARY_COLOR);

        updateButton.setOnAction(e -> handleUpdateStatus());
        deleteButton.setOnAction(e -> handleDeleteRecord());

        actionButtons.getChildren().addAll(updateButton, deleteButton);

        vbox.getChildren().addAll(searchBox, stockTable, actionButtons);
        VBox.setVgrow(stockTable, Priority.ALWAYS);
        return vbox;
    }

    private void setupStockTable() {
        stockTable.getColumns().clear();
        TableColumn<BloodStock, Integer> stockIdCol = new TableColumn<>("Stock ID");
        stockIdCol.setCellValueFactory(new PropertyValueFactory<>("stockId"));

        TableColumn<BloodStock, String> donorNameCol = new TableColumn<>("Donor Name");
        donorNameCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDonor().getFullName()));

        TableColumn<BloodStock, String> bloodGroupCol = new TableColumn<>("Blood Group");
        bloodGroupCol.setCellValueFactory(new PropertyValueFactory<>("bloodGroup"));

        TableColumn<BloodStock, Date> collectionDateCol = new TableColumn<>("Collection Date");
        collectionDateCol.setCellValueFactory(new PropertyValueFactory<>("collectionDate"));

        TableColumn<BloodStock, Date> expiryDateCol = new TableColumn<>("Expiry Date");
        expiryDateCol.setCellValueFactory(new PropertyValueFactory<>("expiryDate"));

        TableColumn<BloodStock, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        stockTable.getColumns().addAll(stockIdCol, donorNameCol, bloodGroupCol, collectionDateCol, expiryDateCol, statusCol);
        stockTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        stockTable.setStyle("-fx-font-size: 14px;");
    }

    // --- Database Logic ---
    private void handleDonorRegistration(String fullName, String bloodGroup, String phone, String email) {
        if (fullName.isEmpty() || bloodGroup == null) {
            showAlert(Alert.AlertType.ERROR, "Form Error!", "Please enter full name and select a blood group.");
            return;
        }

        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Donor donor = new Donor();
            donor.setFullName(fullName);
            donor.setBloodGroup(bloodGroup);
            donor.setPhoneNumber(phone);
            donor.setEmail(email);
            donor.setRegistrationDate(new Date());
            session.save(donor);

            BloodStock stock = new BloodStock();
            stock.setDonor(donor);
            stock.setBloodGroup(bloodGroup);
            Date collectionDate = new Date();
            stock.setCollectionDate(collectionDate);

            Calendar cal = Calendar.getInstance();
            cal.setTime(collectionDate);
            cal.add(Calendar.DATE, 42);
            stock.setExpiryDate(cal.getTime());

            stock.setStatus("Available");
            session.save(stock);

            transaction.commit();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Donor and donation registered successfully!");

            loadStockData();
        } catch (Exception ex) {
            if (transaction != null) transaction.rollback();
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to register donor.");
        }
    }

    private void loadStockData() {
        stockData.clear();
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String selectedGroup = searchBloodGroupCombo.getValue();
            String selectedStatus = searchStatusCombo.getValue();

            StringBuilder hql = new StringBuilder("from BloodStock bs where 1=1");

            if (selectedGroup != null && !selectedGroup.equals("All")) {
                hql.append(" and bs.bloodGroup = :bloodGroup");
            }
            if (selectedStatus != null && !selectedStatus.equals("All")) {
                hql.append(" and bs.status = :status");
            }

            Query<BloodStock> query = session.createQuery(hql.toString(), BloodStock.class);

            if (selectedGroup != null && !selectedGroup.equals("All")) {
                query.setParameter("bloodGroup", selectedGroup);
            }
            if (selectedStatus != null && !selectedStatus.equals("All")) {
                query.setParameter("status", selectedStatus);
            }

            List<BloodStock> result = query.list();
            stockData.addAll(result);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Load Error", "Failed to load blood stock data.");
        }
    }

    private void handleUpdateStatus() {
        BloodStock selectedStock = stockTable.getSelectionModel().getSelectedItem();
        if (selectedStock == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a record to update.");
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(selectedStock.getStatus(), "Available", "Dispensed", "Expired");
        dialog.setTitle("Update Status");
        dialog.setHeaderText("Update Blood Stock Status for Stock ID: " + selectedStock.getStockId());
        dialog.setContentText("Choose the new status:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newStatus -> {
            Transaction transaction = null;
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                transaction = session.beginTransaction();
                selectedStock.setStatus(newStatus);
                session.update(selectedStock);
                transaction.commit();

                showAlert(Alert.AlertType.INFORMATION, "Update Success", "Record status updated successfully.");
                loadStockData();
            } catch (Exception e) {
                if (transaction != null) transaction.rollback();
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Update Error", "Failed to update record status.");
            }
        });
    }

    private void handleDeleteRecord() {
        BloodStock selectedStock = stockTable.getSelectionModel().getSelectedItem();
        if (selectedStock == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a record to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Delete Blood Stock Record (ID: " + selectedStock.getStockId() + ")");
        alert.setContentText("Are you sure? This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Transaction transaction = null;
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                transaction = session.beginTransaction();
                session.delete(selectedStock);
                transaction.commit();

                showAlert(Alert.AlertType.INFORMATION, "Delete Success", "Record deleted successfully.");
                stockData.remove(selectedStock);
            } catch (Exception e) {
                if (transaction != null) transaction.rollback();
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Delete Error", "Failed to delete the record.");
            }
        }
    }

    // --- Helper Methods ---
    private void styleButton(Button button, String color) {
        String baseStyle = "-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 8 15;";
        button.setStyle(baseStyle);
        button.setOnMouseEntered(e -> {
            button.setStyle(baseStyle + "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 0);");
        });
        button.setOnMouseExited(e -> {
            button.setStyle(baseStyle);
        });
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        HibernateUtil.shutdown();
    }
}


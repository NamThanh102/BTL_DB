package com.cinema.controller;

import com.cinema.dao.NhanVienDAO;
import com.cinema.dao.UserDAO;
import com.cinema.dao.VeDAO;
import com.cinema.dao.CaLamViecDAO;
import com.cinema.dao.PhimDAO;
import com.cinema.dao.SuatChieuDAO;
import com.cinema.dao.GheDAO;
import com.cinema.dao.PhuongThucThanhToanDAO;
import com.cinema.model.KhachHang;
import com.cinema.model.NhanVien;
import com.cinema.model.TicketInfo;
import com.cinema.model.CaLamViec;
import com.cinema.model.Phim;
import com.cinema.model.SuatChieu;
import com.cinema.model.Ghe;
import com.cinema.model.PhuongThucThanhToan;
import com.cinema.util.SessionManager;
import com.cinema.util.PasswordChangeDialog;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class StaffController {

    @FXML private Label welcomeLabel;
    @FXML private TextField searchField;
    @FXML private VBox resultContainer;
    @FXML private javafx.scene.layout.StackPane contentArea;

    private NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private UserDAO userDAO = new UserDAO();
    private VeDAO veDAO = new VeDAO();
    private CaLamViecDAO caLamViecDAO = new CaLamViecDAO();
    private PhimDAO phimDAO = new PhimDAO();
    private SuatChieuDAO suatChieuDAO = new SuatChieuDAO();
    private GheDAO gheDAO = new GheDAO();
    private PhuongThucThanhToanDAO phuongThucThanhToanDAO = new PhuongThucThanhToanDAO();
    
    private TableView<CaLamViec> shiftTable;

    @FXML
    public void initialize() {
        String userName = SessionManager.getInstance().getUserName();
        welcomeLabel.setText("Xin chào, " + userName);
    }

    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().trim();
        
        if (searchText.isEmpty()) {
            showMessage("Vui lòng nhập thông tin tìm kiếm!");
            return;
        }
        
        List<KhachHang> customers = nhanVienDAO.searchCustomers(searchText);
        
        resultContainer.getChildren().clear();
        
        if (customers.isEmpty()) {
            showMessage("Không tìm thấy khách hàng nào!");
            return;
        }
        
        for (KhachHang kh : customers) {
            VBox card = createCustomerCard(kh);
            resultContainer.getChildren().add(card);
        }
    }

    private VBox createCustomerCard(KhachHang kh) {
        VBox card = new VBox(8);
        card.getStyleClass().add("info-card");
        card.setPadding(new Insets(15));
        
        Label name = new Label("Họ tên: " + kh.getHoTen());
        name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        Label phone = new Label("SĐT: " + kh.getSdt());
        Label email = new Label("Email: " + kh.getEmail());
        Label id = new Label("Mã KH: " + kh.getIdKhachHang());
        
        Button viewTicketsBtn = new Button("🎫 Xem vé đã đặt");
        viewTicketsBtn.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-padding: 8 16; -fx-background-radius: 5; -fx-cursor: hand;");
        viewTicketsBtn.setOnAction(e -> showCustomerTickets(kh));
        
        card.getChildren().addAll(name, phone, email, id, viewTicketsBtn);
        return card;
    }

    private void showMessage(String message) {
        resultContainer.getChildren().clear();
        Label label = new Label(message);
        label.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
        resultContainer.getChildren().add(label);
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().clearSession();
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cinema/view/login.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("Đăng nhập");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleChangePassword() {
        PasswordChangeDialog.showChangePasswordDialog(
            SessionManager.getInstance().getUserId(),
            SessionManager.getInstance().getUserRole()
        );
    }

    @FXML
    private void showProfile() {
        NhanVien staff = nhanVienDAO.findById(SessionManager.getInstance().getUserId());
        if (staff == null) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không tìm thấy thông tin nhân viên!");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Chỉnh sửa thông tin cá nhân");
        dialog.setHeaderText("Cập nhật thông tin của bạn");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(staff.getHoTen());
        TextField phoneField = new TextField(staff.getSdt());
        TextField emailField = new TextField(staff.getEmail());

        grid.add(new Label("Họ và tên:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Số điện thoại:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Vui lòng điền đầy đủ thông tin!");
                return;
            }

            staff.setHoTen(name);
            staff.setSdt(phone);
            staff.setEmail(email);

            if (nhanVienDAO.update(staff)) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Cập nhật thông tin thành công!");
                welcomeLabel.setText("Xin chào, " + name);
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Cập nhật thông tin thất bại!");
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void showCustomerSearch() {
        // Create customer search view programmatically to avoid FXML controller conflict
        VBox searchView = new VBox(20);
        searchView.setStyle("-fx-padding: 0;");
        
        Label titleLabel = new Label("Tìm kiếm khách hàng");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        // Search Section
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        searchField = new TextField();
        searchField.setPromptText("Nhập tên, SĐT hoặc email khách hàng");
        searchField.setStyle("-fx-pref-width: 400;");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(400);
        
        Button searchButton = new Button("Tìm kiếm");
        searchButton.setOnAction(e -> handleSearch());
        searchButton.getStyleClass().add("search-button");
        
        searchBox.getChildren().addAll(searchField, searchButton);
        
        // Result Section
        resultContainer = new VBox(15);
        Label placeholderLabel = new Label("Kết quả tìm kiếm sẽ hiển thị ở đây");
        placeholderLabel.setStyle("-fx-text-fill: #999; -fx-font-size: 14px;");
        resultContainer.getChildren().add(placeholderLabel);
        
        searchView.getChildren().addAll(titleLabel, searchBox, resultContainer);
        
        contentArea.getChildren().clear();
        contentArea.getChildren().add(searchView);
    }

    @FXML
    private void showShiftManagement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cinema/view/manage-shifts.fxml"));
            loader.setController(this);
            VBox shiftView = loader.load();
            
            shiftTable = (TableView<CaLamViec>) shiftView.lookup("#shiftTable");
            setupShiftTable();
            loadShifts();
            
            contentArea.getChildren().clear();
            contentArea.getChildren().add(shiftView);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tải giao diện quản lý ca làm việc!");
        }
    }

    private void setupShiftTable() {
        TableColumn<CaLamViec, Integer> idCol = new TableColumn<>("Mã ca");
        idCol.setCellValueFactory(new PropertyValueFactory<>("idCaLamViec"));
        idCol.setPrefWidth(80);
        
        TableColumn<CaLamViec, String> contentCol = new TableColumn<>("Nội dung");
        contentCol.setCellValueFactory(new PropertyValueFactory<>("noiDung"));
        contentCol.setPrefWidth(150);
        
        TableColumn<CaLamViec, LocalTime> startCol = new TableColumn<>("Giờ bắt đầu");
        startCol.setCellValueFactory(new PropertyValueFactory<>("gioBatDau"));
        startCol.setPrefWidth(120);
        
        TableColumn<CaLamViec, LocalTime> endCol = new TableColumn<>("Giờ kết thúc");
        endCol.setCellValueFactory(new PropertyValueFactory<>("gioKetThuc"));
        endCol.setPrefWidth(120);
        
        TableColumn<CaLamViec, Void> actionCol = new TableColumn<>("Thao tác");
        actionCol.setPrefWidth(200);
        actionCol.setCellFactory(column -> new TableCell<CaLamViec, Void>() {
            private final Button editBtn = new Button("Sửa");
            private final Button deleteBtn = new Button("Xóa");
            
            {
                editBtn.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand;");
                
                editBtn.setOnAction(e -> {
                    CaLamViec shift = getTableView().getItems().get(getIndex());
                    handleEditShift(shift);
                });
                
                deleteBtn.setOnAction(e -> {
                    CaLamViec shift = getTableView().getItems().get(getIndex());
                    handleDeleteShift(shift);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(10, editBtn, deleteBtn);
                    setGraphic(buttons);
                }
            }
        });
        
        shiftTable.getColumns().addAll(idCol, contentCol, startCol, endCol, actionCol);
    }

    private void loadShifts() {
        List<CaLamViec> shifts = caLamViecDAO.getAllShifts();
        shiftTable.setItems(FXCollections.observableArrayList(shifts));
    }

    @FXML
    private void handleAddShift() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Thêm ca làm việc mới");
        dialog.setHeaderText("Nhập thông tin ca làm việc");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> contentCombo = new ComboBox<>();
        contentCombo.getItems().addAll("CASANG", "CACHIEU", "CATOI");
        contentCombo.setValue("CASANG");
        
        Spinner<Integer> startHour = new Spinner<>(0, 23, 8);
        Spinner<Integer> startMinute = new Spinner<>(0, 59, 0);
        Spinner<Integer> endHour = new Spinner<>(0, 23, 17);
        Spinner<Integer> endMinute = new Spinner<>(0, 59, 0);

        grid.add(new Label("Nội dung:"), 0, 0);
        grid.add(contentCombo, 1, 0);
        grid.add(new Label("Giờ bắt đầu:"), 0, 1);
        HBox startTime = new HBox(5, startHour, new Label(":"), startMinute);
        grid.add(startTime, 1, 1);
        grid.add(new Label("Giờ kết thúc:"), 0, 2);
        HBox endTime = new HBox(5, endHour, new Label(":"), endMinute);
        grid.add(endTime, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            CaLamViec shift = new CaLamViec();
            shift.setNoiDung(contentCombo.getValue());
            shift.setGioBatDau(LocalTime.of(startHour.getValue(), startMinute.getValue()));
            shift.setGioKetThuc(LocalTime.of(endHour.getValue(), endMinute.getValue()));

            if (caLamViecDAO.addShift(shift)) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Thêm ca làm việc thành công!");
                loadShifts();
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Thêm ca làm việc thất bại!");
            }
        }
    }

    private void handleEditShift(CaLamViec shift) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Sửa ca làm việc");
        dialog.setHeaderText("Cập nhật thông tin ca làm việc");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> contentCombo = new ComboBox<>();
        contentCombo.getItems().addAll("CASANG", "CACHIEU", "CATOI");
        contentCombo.setValue(shift.getNoiDung());
        
        Spinner<Integer> startHour = new Spinner<>(0, 23, shift.getGioBatDau().getHour());
        Spinner<Integer> startMinute = new Spinner<>(0, 59, shift.getGioBatDau().getMinute());
        Spinner<Integer> endHour = new Spinner<>(0, 23, shift.getGioKetThuc().getHour());
        Spinner<Integer> endMinute = new Spinner<>(0, 59, shift.getGioKetThuc().getMinute());

        grid.add(new Label("Nội dung:"), 0, 0);
        grid.add(contentCombo, 1, 0);
        grid.add(new Label("Giờ bắt đầu:"), 0, 1);
        HBox startTime = new HBox(5, startHour, new Label(":"), startMinute);
        grid.add(startTime, 1, 1);
        grid.add(new Label("Giờ kết thúc:"), 0, 2);
        HBox endTime = new HBox(5, endHour, new Label(":"), endMinute);
        grid.add(endTime, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            shift.setNoiDung(contentCombo.getValue());
            shift.setGioBatDau(LocalTime.of(startHour.getValue(), startMinute.getValue()));
            shift.setGioKetThuc(LocalTime.of(endHour.getValue(), endMinute.getValue()));

            if (caLamViecDAO.updateShift(shift)) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Cập nhật ca làm việc thành công!");
                loadShifts();
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Cập nhật ca làm việc thất bại!");
            }
        }
    }

    private void handleDeleteShift(CaLamViec shift) {
        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Xác nhận xóa");
            confirm.setHeaderText("Bạn có chắc muốn xóa ca làm việc này?");
            confirm.setContentText("Ca: " + shift.getNoiDung());

            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (caLamViecDAO.deleteShift(shift.getIdCaLamViec())) {
                    showAlert(Alert.AlertType.INFORMATION, "Thành công", "Xóa ca làm việc thành công!");
                    loadShifts();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Xóa ca làm việc thất bại! Ca làm việc có thể đang được sử dụng.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Đã xảy ra lỗi khi xóa ca làm việc: " + e.getMessage());
        }
    }

    private void showCustomerTickets(KhachHang customer) {
        List<TicketInfo> tickets = veDAO.getDetailedTicketsByCustomerId(customer.getIdKhachHang());
        
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Danh sách vé của " + customer.getHoTen());
        dialog.setHeaderText("Tất cả vé đã đặt của khách hàng");
        
        TableView<TicketInfo> table = new TableView<>();
        table.setPrefWidth(1200);
        table.setPrefHeight(400);
        
        TableColumn<TicketInfo, Integer> idCol = new TableColumn<>("Mã vé");
        idCol.setCellValueFactory(new PropertyValueFactory<>("ticketId"));
        idCol.setPrefWidth(60);
        
        TableColumn<TicketInfo, Integer> invoiceCol = new TableColumn<>("Mã HĐ");
        invoiceCol.setCellValueFactory(new PropertyValueFactory<>("invoiceId"));
        invoiceCol.setPrefWidth(70);
        
        TableColumn<TicketInfo, String> movieCol = new TableColumn<>("Phim");
        movieCol.setCellValueFactory(new PropertyValueFactory<>("movieName"));
        movieCol.setPrefWidth(150);
        
        TableColumn<TicketInfo, LocalDateTime> showtimeCol = new TableColumn<>("Suất chiếu");
        showtimeCol.setCellValueFactory(new PropertyValueFactory<>("showtime"));
        showtimeCol.setPrefWidth(150);
        showtimeCol.setCellFactory(column -> new TableCell<TicketInfo, LocalDateTime>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatter.format(item));
                }
            }
        });
        
        TableColumn<TicketInfo, String> roomCol = new TableColumn<>("Phòng");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomName"));
        roomCol.setPrefWidth(100);
        
        TableColumn<TicketInfo, String> seatCol = new TableColumn<>("Ghế");
        seatCol.setCellValueFactory(new PropertyValueFactory<>("seatName"));
        seatCol.setPrefWidth(80);
        
        TableColumn<TicketInfo, Double> priceCol = new TableColumn<>("Giá");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(100);
        priceCol.setCellFactory(column -> new TableCell<TicketInfo, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.0f VNĐ", item));
                }
            }
        });
        
        TableColumn<TicketInfo, String> statusCol = new TableColumn<>("Trạng thái");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        
        TableColumn<TicketInfo, LocalDateTime> purchaseCol = new TableColumn<>("Ngày mua");
        purchaseCol.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));
        purchaseCol.setPrefWidth(120);
        purchaseCol.setCellFactory(column -> new TableCell<TicketInfo, LocalDateTime>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatter.format(item));
                }
            }
        });
        
        // Action column with multiple action buttons
        TableColumn<TicketInfo, Void> actionCol = new TableColumn<>("Thao tác");
        actionCol.setPrefWidth(220);
        actionCol.setCellFactory(param -> new TableCell<TicketInfo, Void>() {
            private final Button confirmBtn = new Button("Xác nhận TT");
            private final Button editBtn = new Button("Sửa");
            private final Button deleteBtn = new Button("Xóa");
            private final HBox container = new HBox(5);
            
            {
                confirmBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                editBtn.setStyle("-fx-background-color: #2196f3; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
                
                confirmBtn.setOnAction(event -> {
                    TicketInfo ticket = getTableView().getItems().get(getIndex());
                    handleConfirmPayment(ticket, customer);
                });
                
                editBtn.setOnAction(event -> {
                    TicketInfo ticket = getTableView().getItems().get(getIndex());
                    handleEditTicket(ticket, customer);
                });
                
                deleteBtn.setOnAction(event -> {
                    TicketInfo ticket = getTableView().getItems().get(getIndex());
                    handleDeleteTicket(ticket, customer);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    TicketInfo ticket = getTableView().getItems().get(getIndex());
                    container.getChildren().clear();
                    
                    // Show confirm button only for unpaid tickets
                    if ("CHUATHANHTOAN".equals(ticket.getStatus())) {
                        container.getChildren().add(confirmBtn);
                    }
                    
                    // Always show edit and delete buttons
                    container.getChildren().addAll(editBtn, deleteBtn);
                    setGraphic(container);
                }
            }
        });
        
        table.getColumns().addAll(idCol, invoiceCol, movieCol, showtimeCol, roomCol, seatCol, priceCol, statusCol, purchaseCol, actionCol);
        table.setItems(FXCollections.observableArrayList(tickets));
        
        // Create toolbar with Add and Refresh buttons
        Button addBtn = new Button("Thêm vé");
        addBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 8 15; -fx-cursor: hand;");
        addBtn.setOnAction(e -> handleAddTicket(customer));
        
        Button refreshBtn = new Button("Làm mới");
        refreshBtn.setStyle("-fx-background-color: #607d8b; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 8 15; -fx-cursor: hand;");
        refreshBtn.setOnAction(e -> {
            // Reload tickets from database
            List<TicketInfo> refreshedTickets = veDAO.getDetailedTicketsByCustomerId(customer.getIdKhachHang());
            table.setItems(FXCollections.observableArrayList(refreshedTickets));
            table.refresh();
        });
        
        HBox toolbar = new HBox(10);
        toolbar.getChildren().addAll(addBtn, refreshBtn);
        toolbar.setStyle("-fx-padding: 10 0;");
        
        VBox content = new VBox(10);
        content.getChildren().addAll(toolbar, table);
        
        if (tickets.isEmpty()) {
            Label emptyLabel = new Label("Khách hàng chưa đặt vé nào.");
            emptyLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
            VBox emptyContent = new VBox(10);
            emptyContent.getChildren().addAll(toolbar, emptyLabel);
            dialog.getDialogPane().setContent(emptyContent);
        } else {
            dialog.getDialogPane().setContent(content);
        }
        
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }
    
    private void handleConfirmPayment(TicketInfo ticket, KhachHang customer) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận thanh toán");
        confirm.setHeaderText("Xác nhận thanh toán vé?");
        confirm.setContentText("Mã vé: " + ticket.getTicketId() + 
                             "\nMã hóa đơn: " + ticket.getInvoiceId() +
                             "\nPhim: " + ticket.getMovieName() +
                             "\nGhế: " + ticket.getSeatName() +
                             "\nGiá: " + String.format("%,.0f VNĐ", ticket.getPrice()));
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (veDAO.updateTicketStatus(ticket.getTicketId(), "CONHIEULUC")) {
                    showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xác nhận thanh toán vé!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể cập nhật trạng thái vé!");
                }
            }
        });
    }
    
    private void handleAddTicket(KhachHang customer) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Thêm vé cho khách hàng");
        dialog.setHeaderText("Tạo vé mới cho: " + customer.getHoTen());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");
        
        // Movie selection
        Label movieLabel = new Label("Chọn phim:");
        ComboBox<Phim> movieCombo = new ComboBox<>();
        List<Phim> movies = phimDAO.getAllPhims();
        movieCombo.setItems(FXCollections.observableArrayList(movies));
        movieCombo.setPrefWidth(300);
        
        // Showtime selection
        Label showtimeLabel = new Label("Chọn suất chiếu:");
        ComboBox<SuatChieu> showtimeCombo = new ComboBox<>();
        showtimeCombo.setPrefWidth(300);
        showtimeCombo.setDisable(true);
        
        // Seat selection
        Label seatLabel = new Label("Chọn ghế:");
        ComboBox<Ghe> seatCombo = new ComboBox<>();
        seatCombo.setPrefWidth(300);
        seatCombo.setDisable(true);
        
        // Payment method selection
        Label paymentLabel = new Label("Phương thức thanh toán:");
        ComboBox<PhuongThucThanhToan> paymentCombo = new ComboBox<>();
        List<PhuongThucThanhToan> paymentMethods = phuongThucThanhToanDAO.getAllPaymentMethods();
        paymentCombo.setItems(FXCollections.observableArrayList(paymentMethods));
        if (!paymentMethods.isEmpty()) {
            paymentCombo.getSelectionModel().selectFirst();
        }
        paymentCombo.setPrefWidth(300);
        
        // Price display
        Label priceLabel = new Label("Giá vé:");
        Label priceValue = new Label("-");
        priceValue.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        
        // When movie is selected, load showtimes
        movieCombo.setOnAction(e -> {
            Phim selectedMovie = movieCombo.getValue();
            if (selectedMovie != null) {
                List<SuatChieu> showtimes = suatChieuDAO.getSuatChieusByPhimId(selectedMovie.getIdPhim());
                showtimeCombo.setItems(FXCollections.observableArrayList(showtimes));
                showtimeCombo.setDisable(showtimes.isEmpty());
                seatCombo.getItems().clear();
                seatCombo.setDisable(true);
                priceValue.setText("-");
            }
        });
        
        // When showtime is selected, load available seats
        showtimeCombo.setOnAction(e -> {
            SuatChieu selectedShowtime = showtimeCombo.getValue();
            if (selectedShowtime != null) {
                List<Ghe> allSeats = gheDAO.getSeatsByRoomId(selectedShowtime.getPhongChieuId());
                // Filter out already booked seats
                List<Ghe> availableSeats = allSeats.stream()
                    .filter(seat -> !veDAO.isSeatBooked(selectedShowtime.getIdSuatChieu(), seat.getIdGhe()))
                    .toList();
                seatCombo.setItems(FXCollections.observableArrayList(availableSeats));
                seatCombo.setDisable(availableSeats.isEmpty());
                priceValue.setText(String.format("%,d VNĐ", selectedShowtime.getGiaVe()));
                
                if (availableSeats.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Thông báo", "Suất chiếu này đã hết ghế!");
                }
            }
        });
        
        grid.add(movieLabel, 0, 0);
        grid.add(movieCombo, 1, 0);
        grid.add(showtimeLabel, 0, 1);
        grid.add(showtimeCombo, 1, 1);
        grid.add(seatLabel, 0, 2);
        grid.add(seatCombo, 1, 2);
        grid.add(paymentLabel, 0, 3);
        grid.add(paymentCombo, 1, 3);
        grid.add(priceLabel, 0, 4);
        grid.add(priceValue, 1, 4);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Disable OK button until all selections are made
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.setDisable(true);
        
        // Enable OK button when all fields are filled
        seatCombo.setOnAction(e -> {
            okButton.setDisable(movieCombo.getValue() == null || 
                              showtimeCombo.getValue() == null || 
                              seatCombo.getValue() == null ||
                              paymentCombo.getValue() == null);
        });
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Phim selectedMovie = movieCombo.getValue();
                SuatChieu selectedShowtime = showtimeCombo.getValue();
                Ghe selectedSeat = seatCombo.getValue();
                PhuongThucThanhToan selectedPayment = paymentCombo.getValue();
                
                if (selectedMovie != null && selectedShowtime != null && 
                    selectedSeat != null && selectedPayment != null) {
                    
                    // Create invoice first
                    int invoiceId = veDAO.createHoaDon(customer.getIdKhachHang(), 
                                                       selectedPayment.getIdPhuongThucThanhToan());
                    
                    if (invoiceId > 0) {
                        // Create ticket
                        boolean success = veDAO.createVe(invoiceId, 
                                                        selectedShowtime.getIdSuatChieu(), 
                                                        selectedSeat.getIdGhe());
                        
                        if (success) {
                            showAlert(Alert.AlertType.INFORMATION, "Thành công", 
                                    "Đã tạo vé thành công!\n" +
                                    "Mã hóa đơn: " + invoiceId + "\n" +
                                    "Phim: " + selectedMovie.getTen() + "\n" +
                                    "Ghế: " + selectedSeat.getHang() + selectedSeat.getCot() + "\n" +
                                    "Giá: " + String.format("%,d VNĐ", selectedShowtime.getGiaVe()));
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tạo vé! Ghế có thể đã được đặt.");
                        }
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tạo hóa đơn!");
                    }
                }
            }
        });
    }
    
    private void handleEditTicket(TicketInfo ticket, KhachHang customer) {
        // Create dialog for editing ticket status
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Chỉnh sửa vé");
        dialog.setHeaderText("Cập nhật trạng thái vé #" + ticket.getTicketId());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");
        
        Label statusLabel = new Label("Trạng thái:");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll("CHUATHANHTOAN", "CONHIEULUC", "HETHAN");
        statusCombo.setValue(ticket.getStatus());
        statusCombo.setPrefWidth(200);
        
        grid.add(statusLabel, 0, 0);
        grid.add(statusCombo, 1, 0);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String newStatus = statusCombo.getValue();
                if (veDAO.updateTicketStatus(ticket.getTicketId(), newStatus)) {
                    showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật trạng thái vé!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể cập nhật trạng thái vé!");
                }
            }
        });
    }
    
    private void handleDeleteTicket(TicketInfo ticket, KhachHang customer) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xóa vé");
        confirm.setHeaderText("Xác nhận xóa vé?");
        confirm.setContentText("Bạn có chắc chắn muốn xóa vé #" + ticket.getTicketId() + "?\n" +
                             "Phim: " + ticket.getMovieName() + "\n" +
                             "Ghế: " + ticket.getSeatName());
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (veDAO.deleteTicket(ticket.getTicketId())) {
                    showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã xóa vé!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể xóa vé!");
                }
            }
        });
    }
}

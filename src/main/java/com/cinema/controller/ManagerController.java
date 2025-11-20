package com.cinema.controller;

import com.cinema.dao.PhimDAO;
import com.cinema.dao.NhanVienDAO;
import com.cinema.dao.SuatChieuDAO;
import com.cinema.dao.PhongChieuDAO;
import com.cinema.dao.ReportDAO;
import com.cinema.dao.LichCuTheDAO;
import com.cinema.dao.CaLamViecDAO;
import com.cinema.model.Phim;
import com.cinema.model.NhanVien;
import com.cinema.model.SuatChieu;
import com.cinema.model.PhongChieu;
import com.cinema.model.LichCuThe;
import com.cinema.model.CaLamViec;
import com.cinema.util.SessionManager;
import com.cinema.util.PasswordChangeDialog;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class ManagerController {

    @FXML private Label welcomeLabel;
    @FXML private TableView<Phim> movieTable;
    @FXML private StackPane contentArea;

    private PhimDAO phimDAO = new PhimDAO();
    private NhanVienDAO nhanVienDAO = new NhanVienDAO();
    private SuatChieuDAO suatChieuDAO = new SuatChieuDAO();
    private PhongChieuDAO phongChieuDAO = new PhongChieuDAO();
    private ReportDAO reportDAO = new ReportDAO();
    private LichCuTheDAO lichCuTheDAO = new LichCuTheDAO();
    private CaLamViecDAO caLamViecDAO = new CaLamViecDAO();
    
    private String currentView = "movies"; // Track current view
    private TableView<SuatChieu> showtimeTable;
    private TableView<NhanVien> staffTable;

    @FXML
    public void initialize() {
        String userName = SessionManager.getInstance().getUserName();
        welcomeLabel.setText("Xin chào, " + userName);
        
        setupMovieTable();
        loadMovies();
    }

    private void setupMovieTable() {
        movieTable.getColumns().clear(); // Xóa tất cả cột cũ để tránh hiển thị 2 lần
        
        TableColumn<Phim, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("idPhim"));
        idCol.setPrefWidth(50);

        TableColumn<Phim, String> nameCol = new TableColumn<>("Tên phim");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("ten"));
        nameCol.setPrefWidth(250);

        TableColumn<Phim, Float> durationCol = new TableColumn<>("Thời lượng");
        durationCol.setCellValueFactory(new PropertyValueFactory<>("thoiLuong"));
        durationCol.setPrefWidth(100);

        TableColumn<Phim, String> langCol = new TableColumn<>("Ngôn ngữ");
        langCol.setCellValueFactory(new PropertyValueFactory<>("ngonNguChinh"));
        langCol.setPrefWidth(100);

        TableColumn<Phim, LocalDate> dateCol = new TableColumn<>("Ngày phát hành");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("ngayPhatHanh"));
        dateCol.setPrefWidth(120);

        TableColumn<Phim, Void> actionCol = new TableColumn<>("Thao tác");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Sửa");
            private final Button deleteBtn = new Button("Xóa");
            private final HBox pane = new HBox(5);
            
            {
                editBtn.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-cursor: hand;");
                
                editBtn.setOnAction(event -> {
                    Phim phim = getTableView().getItems().get(getIndex());
                    handleEditMovie(phim);
                });
                
                deleteBtn.setOnAction(event -> {
                    Phim phim = getTableView().getItems().get(getIndex());
                    handleDeleteMovie(phim);
                });
                
                pane.getChildren().addAll(editBtn, deleteBtn);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(pane);
                }
            }
        });

        movieTable.getColumns().addAll(idCol, nameCol, durationCol, langCol, dateCol, actionCol);
    }

    @FXML
    private void loadMovies() {
        List<Phim> phims = phimDAO.getAllPhims();
        ObservableList<Phim> data = FXCollections.observableArrayList(phims);
        movieTable.setItems(data);
    }

    private void handleDeleteMovie(Phim phim) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Xóa phim: " + phim.getTen());
        confirm.setContentText("Bạn có chắc chắn muốn xóa phim này?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (phimDAO.deletePhim(phim.getIdPhim())) {
                showAlert("Thành công", "Đã xóa phim!", Alert.AlertType.INFORMATION);
                loadMovies();
            } else {
                showAlert("Lỗi", "Không thể xóa phim!", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void showReports() {
        contentArea.getChildren().clear();
        
        VBox reportView = new VBox(20);
        reportView.setStyle("-fx-padding: 30; -fx-background-color: #f5f5f5;");
        
        Label title = new Label("📊 HỆ THỐNG BÁO CÁO");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #1976d2;");
        
        // Filter panel
        VBox filterPanel = new VBox(15);
        filterPanel.setStyle("-fx-background-color: white; -fx-padding: 25; -fx-border-color: #ddd; -fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;");
        
        Label filterTitle = new Label("⚙️ Tham số báo cáo");
        filterTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(15);
        filterGrid.setVgap(15);
        
        Label fromLabel = new Label("Từ ngày:");
        fromLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        DatePicker fromDate = new DatePicker(LocalDate.now().minusMonths(1));
        fromDate.setPrefWidth(180);
        
        Label toLabel = new Label("Đến ngày:");
        toLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        DatePicker toDate = new DatePicker(LocalDate.now());
        toDate.setPrefWidth(180);
        
        Button generateBtn = new Button("📄 Tạo báo cáo");
        generateBtn.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-padding: 10 25; -fx-cursor: hand; -fx-font-size: 14px; -fx-font-weight: bold;");
        
        filterGrid.add(fromLabel, 0, 0);
        filterGrid.add(fromDate, 1, 0);
        filterGrid.add(toLabel, 2, 0);
        filterGrid.add(toDate, 3, 0);
        filterGrid.add(generateBtn, 0, 1);
        
        filterPanel.getChildren().addAll(filterTitle, filterGrid);
        
        // Report preview panel
        ScrollPane reportScroll = new ScrollPane();
        reportScroll.setFitToWidth(true);
        reportScroll.setPrefHeight(600);
        reportScroll.setStyle("-fx-background-color: transparent;");
        
        VBox reportContent = new VBox();
        reportContent.setStyle("-fx-background-color: white;");
        reportScroll.setContent(reportContent);
        
        // Generate report action
        generateBtn.setOnAction(e -> {
            LocalDate from = fromDate.getValue();
            LocalDate to = toDate.getValue();
            
            if (from == null || to == null) {
                showAlert("Lỗi", "Vui lòng chọn khoảng thời gian!", Alert.AlertType.WARNING);
                return;
            }
            
            if (from.isAfter(to)) {
                showAlert("Lỗi", "Ngày bắt đầu phải trước ngày kết thúc!", Alert.AlertType.WARNING);
                return;
            }
            
            // Get data
            double revenue = reportDAO.getTotalRevenue(from, to);
            int tickets = reportDAO.getTotalTicketsSold(from, to);
            int customers = reportDAO.getTotalCustomers(from, to);
            java.util.Map<String, Object> popular = reportDAO.getMostPopularMovie(from, to);
            
            // Generate professional report
            reportContent.getChildren().clear();
            reportContent.getChildren().add(createReportPreview(from, to, revenue, tickets, customers, popular));
        });
        
        reportView.getChildren().addAll(title, filterPanel, reportScroll);
        contentArea.getChildren().add(reportView);
    }
    
    private VBox createReportPreview(LocalDate from, LocalDate to, double revenue, int tickets, int customers, java.util.Map<String, Object> popular) {
        VBox preview = new VBox(20);
        preview.setStyle("-fx-padding: 40; -fx-background-color: white;");
        preview.setPrefWidth(800);
        
        // Header with logo
        VBox header = new VBox(10);
        header.setStyle("-fx-alignment: center;");
        
        Label cinemaName = new Label("🎬 RẠP CHIẾU PHIM CINEMA");
        cinemaName.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #d32f2f;");
        
        Label address = new Label("Địa chỉ: 123 Đường ABC, Quận XYZ, TP. Hà Nội");
        address.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        Label contact = new Label("Điện thoại: (024) 1234 5678 | Email: cinema@example.com");
        contact.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
        
        Separator sep1 = new Separator();
        sep1.setPrefWidth(700);
        
        Label reportTitle = new Label("BÁO CÁO DOANH THU THEO PHIM");
        reportTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1976d2; -fx-underline: true;");
        
        header.getChildren().addAll(cinemaName, address, contact, sep1, reportTitle);
        
        // Report info
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(20);
        infoGrid.setVgap(10);
        infoGrid.setStyle("-fx-padding: 20 0;");
        
        LocalDateTime now = LocalDateTime.now();
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        
        addInfoRow(infoGrid, 0, "Phạm vi ngày:", from.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + 
                                               " đến " + to.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        addInfoRow(infoGrid, 1, "Ngày xuất báo cáo:", now.format(dtf));
        addInfoRow(infoGrid, 2, "Người xuất:", SessionManager.getInstance().getUserName() + 
                                              " (" + SessionManager.getInstance().getUserId() + ")");
        addInfoRow(infoGrid, 3, "Chức vụ:", "Quản lý");
        
        Separator sep2 = new Separator();
        
        // Content
        Label contentTitle = new Label("📊 KẾT QUẢ KINH DOANH");
        contentTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1976d2;");
        
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(30);
        statsGrid.setVgap(15);
        statsGrid.setStyle("-fx-padding: 20; -fx-background-color: #f9f9f9; -fx-border-color: #ddd; -fx-border-width: 1;");
        
        addStatRow(statsGrid, 0, "💰 Tổng doanh thu:", String.format("%,.0f VNĐ", revenue), "#4caf50");
        addStatRow(statsGrid, 1, "🎫 Tổng số vé bán ra:", tickets + " vé", "#2196f3");
        addStatRow(statsGrid, 2, "👥 Số lượng khách hàng:", String.valueOf(customers), "#ff9800");
        
        if (popular.containsKey("movieName")) {
            addStatRow(statsGrid, 3, "🏆 Phim bán chạy nhất:", (String) popular.get("movieName"), "#9c27b0");
            addStatRow(statsGrid, 4, "   ↳ Số vé bán ra:", popular.get("ticketCount") + " vé", "#666");
            addStatRow(statsGrid, 5, "   ↳ Doanh thu:", String.format("%,.0f VNĐ", popular.get("revenue")), "#666");
        } else {
            addStatRow(statsGrid, 3, "🏆 Phim bán chạy nhất:", "Chưa có dữ liệu", "#999");
        }
        
        Separator sep3 = new Separator();
        
        // Footer
        VBox footer = new VBox(10);
        footer.setStyle("-fx-alignment: center; -fx-padding: 30 0 0 0;");
        
        Label footerDate = new Label("Ngày " + now.getDayOfMonth() + " tháng " + now.getMonthValue() + " năm " + now.getYear());
        footerDate.setStyle("-fx-font-size: 12px; -fx-font-style: italic;");
        
        HBox signatures = new HBox(200);
        signatures.setStyle("-fx-alignment: center; -fx-padding: 20 0 0 0;");
        
        VBox managerSign = new VBox(5);
        managerSign.setStyle("-fx-alignment: center;");
        Label managerLabel = new Label("NGƯỜI LẬP BÁO CÁO");
        managerLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        Label managerName = new Label("(Ký, ghi rõ họ tên)");
        managerName.setStyle("-fx-font-size: 11px; -fx-font-style: italic; -fx-text-fill: #666;");
        managerSign.getChildren().addAll(managerLabel, managerName);
        
        VBox directorSign = new VBox(5);
        directorSign.setStyle("-fx-alignment: center;");
        Label directorLabel = new Label("GIÁM ĐỐC");
        directorLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        Label directorName = new Label("(Ký, ghi rõ họ tên)");
        directorName.setStyle("-fx-font-size: 11px; -fx-font-style: italic; -fx-text-fill: #666;");
        directorSign.getChildren().addAll(directorLabel, directorName);
        
        signatures.getChildren().addAll(managerSign, directorSign);
        footer.getChildren().addAll(footerDate, signatures);
        
        preview.getChildren().addAll(header, infoGrid, sep2, contentTitle, statsGrid, sep3, footer);
        return preview;
    }
    
    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-font-size: 13px;");
        grid.add(labelNode, 0, row);
        grid.add(valueNode, 1, row);
    }
    
    private void addStatRow(GridPane grid, int row, String label, String value, String color) {
        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-font-size: 14px; -fx-min-width: 250px;");
        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        grid.add(labelNode, 0, row);
        grid.add(valueNode, 1, row);
    }

    @FXML
    private void showMovies() {
        currentView = "movies";
        try {
            // Recreate the movie view
            VBox movieView = new VBox(20);
            movieView.setStyle("-fx-padding: 30;");
            
            HBox toolbar = new HBox(15);
            toolbar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            
            Label title = new Label("Quản lý phim");
            title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
            
            javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            
            Button addBtn = new Button("+ Thêm");
            addBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5; -fx-cursor: hand;");
            addBtn.setOnAction(e -> handleAddMovie());
            
            Button refreshBtn = new Button("🔄 Làm mới");
            refreshBtn.setStyle("-fx-background-color: #2196f3; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5; -fx-cursor: hand;");
            refreshBtn.setOnAction(e -> loadMovies());
            
            toolbar.getChildren().addAll(title, spacer, addBtn, refreshBtn);
            
            movieTable = new TableView<>();
            movieTable.setStyle("-fx-background-color: white;");
            VBox.setVgrow(movieTable, javafx.scene.layout.Priority.ALWAYS);
            
            movieView.getChildren().addAll(toolbar, movieTable);
            
            contentArea.getChildren().clear();
            contentArea.getChildren().add(movieView);
            
            setupMovieTable();
            loadMovies();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showShowtimes() {
        currentView = "showtimes";
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cinema/view/manage-showtimes.fxml"));
            Parent showtimeView = loader.load();
            
            // Get controls from loaded FXML
            showtimeTable = (TableView<SuatChieu>) showtimeView.lookup("#showtimeTable");
            Button addBtn = (Button) showtimeView.lookup("#addShowtimeBtn");
            Button refreshBtn = (Button) showtimeView.lookup("#refreshShowtimeBtn");
            
            // Set button actions
            addBtn.setOnAction(e -> handleAddShowtime());
            refreshBtn.setOnAction(e -> loadShowtimes());
            
            // Setup and load data
            setupShowtimeTable();
            loadShowtimes();
            
            // Replace content
            contentArea.getChildren().clear();
            contentArea.getChildren().add(showtimeView);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể tải giao diện quản lý suất chiếu!", Alert.AlertType.ERROR);
        }
    }
    
    private void handleAddShowtime() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Thêm suất chiếu mới");
        dialog.setHeaderText("Nhập thông tin suất chiếu");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));
        
        ComboBox<Phim> phimCombo = new ComboBox<>();
        phimCombo.setItems(FXCollections.observableArrayList(phimDAO.getAllPhims()));
        phimCombo.setPromptText("Chọn phim");
        
        ComboBox<PhongChieu> phongCombo = new ComboBox<>();
        phongCombo.setItems(FXCollections.observableArrayList(phongChieuDAO.getAllRooms()));
        phongCombo.setPromptText("Chọn phòng");
        
        DatePicker datePicker = new DatePicker(LocalDate.now());
        
        ComboBox<String> hourCombo = new ComboBox<>();
        for (int i = 0; i < 24; i++) {
            hourCombo.getItems().add(String.format("%02d", i));
        }
        hourCombo.setValue("09");
        
        ComboBox<String> minuteCombo = new ComboBox<>();
        minuteCombo.getItems().addAll("00", "15", "30", "45");
        minuteCombo.setValue("00");
        
        TextField priceField = new TextField("80000");
        priceField.setPromptText("Giá vé");
        
        HBox timeBox = new HBox(5, hourCombo, new Label(":"), minuteCombo);
        
        grid.add(new Label("Phim:"), 0, 0);
        grid.add(phimCombo, 1, 0);
        grid.add(new Label("Phòng chiếu:"), 0, 1);
        grid.add(phongCombo, 1, 1);
        grid.add(new Label("Ngày chiếu:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Giờ chiếu:"), 0, 3);
        grid.add(timeBox, 1, 3);
        grid.add(new Label("Giá vé:"), 0, 4);
        grid.add(priceField, 1, 4);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Phim selectedPhim = phimCombo.getValue();
                    PhongChieu selectedPhong = phongCombo.getValue();
                    LocalDate date = datePicker.getValue();
                    int hour = Integer.parseInt(hourCombo.getValue());
                    int minute = Integer.parseInt(minuteCombo.getValue());
                    int price = Integer.parseInt(priceField.getText());
                    
                    if (selectedPhim == null || selectedPhong == null || date == null) {
                        showAlert("Lỗi", "Vui lòng điền đầy đủ thông tin!", Alert.AlertType.ERROR);
                        return;
                    }
                    
                    LocalDateTime startTime = LocalDateTime.of(date, LocalTime.of(hour, minute));
                    // Calculate end time based on movie duration (assuming duration in minutes)
                    LocalDateTime endTime = startTime.plusMinutes((long) selectedPhim.getThoiLuong());
                    
                    SuatChieu suatChieu = new SuatChieu();
                    suatChieu.setPhimId(selectedPhim.getIdPhim());
                    suatChieu.setPhongChieuId(selectedPhong.getIdPhongChieu());
                    suatChieu.setThoiGianBatDau(startTime);
                    suatChieu.setThoiGianKetThuc(endTime);
                    suatChieu.setGiaVe(price);
                    suatChieu.setBanQuanLyId(SessionManager.getInstance().getUserId());
                    
                    if (suatChieuDAO.addSuatChieu(suatChieu)) {
                        showAlert("Thành công", "Thêm suất chiếu thành công!", Alert.AlertType.INFORMATION);
                        loadShowtimes();
                    } else {
                        showAlert("Lỗi", "Không thể thêm suất chiếu!", Alert.AlertType.ERROR);
                    }
                } catch (NumberFormatException e) {
                    showAlert("Lỗi", "Giá vé phải là số!", Alert.AlertType.ERROR);
                } catch (Exception e) {
                    showAlert("Lỗi", "Lỗi: " + e.getMessage(), Alert.AlertType.ERROR);
                    e.printStackTrace();
                }
            }
        });
    }
    
    private void setupShowtimeTable() {
        if (showtimeTable == null) return;
        
        showtimeTable.getColumns().clear();
        
        TableColumn<SuatChieu, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("idSuatChieu"));
        idCol.setPrefWidth(50);
        
        TableColumn<SuatChieu, Integer> phimCol = new TableColumn<>("ID Phim");
        phimCol.setCellValueFactory(new PropertyValueFactory<>("phimId"));
        phimCol.setPrefWidth(80);
        
        TableColumn<SuatChieu, Integer> phongCol = new TableColumn<>("Phòng");
        phongCol.setCellValueFactory(new PropertyValueFactory<>("phongChieuId"));
        phongCol.setPrefWidth(80);
        
        TableColumn<SuatChieu, LocalDateTime> startCol = new TableColumn<>("Thời gian bắt đầu");
        startCol.setCellValueFactory(new PropertyValueFactory<>("thoiGianBatDau"));
        startCol.setPrefWidth(150);
        
        TableColumn<SuatChieu, Integer> priceCol = new TableColumn<>("Giá vé");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("giaVe"));
        priceCol.setPrefWidth(100);
        
        TableColumn<SuatChieu, Void> actionCol = new TableColumn<>("Thao tác");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Sửa");
            private final Button deleteBtn = new Button("Xóa");
            private final HBox pane = new HBox(5);
            
            {
                editBtn.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-cursor: hand;");
                
                editBtn.setOnAction(event -> {
                    SuatChieu sc = getTableView().getItems().get(getIndex());
                    handleEditShowtime(sc);
                });
                
                deleteBtn.setOnAction(event -> {
                    SuatChieu sc = getTableView().getItems().get(getIndex());
                    handleDeleteShowtime(sc);
                });
                
                pane.getChildren().addAll(editBtn, deleteBtn);
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
        
        showtimeTable.getColumns().addAll(idCol, phimCol, phongCol, startCol, priceCol, actionCol);
    }
    
    private void loadShowtimes() {
        if (showtimeTable == null) return;
        List<SuatChieu> suatChieus = suatChieuDAO.getAllSuatChieus();
        ObservableList<SuatChieu> data = FXCollections.observableArrayList(suatChieus);
        showtimeTable.setItems(data);
    }
    
    private void handleEditShowtime(SuatChieu sc) {
        Dialog<SuatChieu> dialog = new Dialog<>();
        dialog.setTitle("Sửa suất chiếu");
        dialog.setHeaderText("Cập nhật thông tin suất chiếu ID: " + sc.getIdSuatChieu());

        ButtonType updateButtonType = new ButtonType("Cập nhật", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<Phim> phimCombo = new ComboBox<>();
        phimCombo.getItems().addAll(phimDAO.getAllPhims());
        phimCombo.getSelectionModel().select(phimDAO.getPhimById(sc.getPhimId()));
        phimCombo.setConverter(new javafx.util.StringConverter<Phim>() {
            public String toString(Phim p) { return p != null ? p.getTen() : ""; }
            public Phim fromString(String s) { return null; }
        });

        ComboBox<PhongChieu> phongCombo = new ComboBox<>();
        phongCombo.getItems().addAll(phongChieuDAO.getAllPhongChieu());
        phongCombo.getSelectionModel().select(phongChieuDAO.getPhongChieuById(sc.getPhongChieuId()));
        phongCombo.setConverter(new javafx.util.StringConverter<PhongChieu>() {
            public String toString(PhongChieu p) { return p != null ? "Phòng " + p.getIdPhongChieu() : ""; }
            public PhongChieu fromString(String s) { return null; }
        });

        DatePicker datePicker = new DatePicker(sc.getThoiGianBatDau().toLocalDate());
        TextField hourField = new TextField(String.valueOf(sc.getThoiGianBatDau().getHour()));
        TextField minuteField = new TextField(String.valueOf(sc.getThoiGianBatDau().getMinute()));
        TextField giaVeField = new TextField(String.valueOf(sc.getGiaVe()));

        grid.add(new Label("Phim:"), 0, 0);
        grid.add(phimCombo, 1, 0);
        grid.add(new Label("Phòng chiếu:"), 0, 1);
        grid.add(phongCombo, 1, 1);
        grid.add(new Label("Ngày chiếu:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Giờ:"), 0, 3);
        HBox timeBox = new HBox(5, hourField, new Label(":"), minuteField);
        grid.add(timeBox, 1, 3);
        grid.add(new Label("Giá vé:"), 0, 4);
        grid.add(giaVeField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType) {
                try {
                    Phim selectedPhim = phimCombo.getValue();
                    PhongChieu selectedPhong = phongCombo.getValue();
                    int hour = Integer.parseInt(hourField.getText());
                    int minute = Integer.parseInt(minuteField.getText());
                    
                    sc.setPhimId(selectedPhim.getIdPhim());
                    sc.setPhongChieuId(selectedPhong.getIdPhongChieu());
                    sc.setThoiGianBatDau(datePicker.getValue().atTime(hour, minute));
                    sc.setThoiGianKetThuc(sc.getThoiGianBatDau().plusMinutes((long)(selectedPhim.getThoiLuong())));
                    sc.setGiaVe(Integer.parseInt(giaVeField.getText()));
                    return sc;
                } catch (Exception e) {
                    showAlert("Lỗi", "Dữ liệu không hợp lệ!", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        Optional<SuatChieu> result = dialog.showAndWait();
        result.ifPresent(updatedSc -> {
            if (updatedSc != null) {
                if (suatChieuDAO.updateSuatChieu(updatedSc)) {
                    showAlert("Thành công", "Đã cập nhật suất chiếu!", Alert.AlertType.INFORMATION);
                    loadShowtimes();
                } else {
                    showAlert("Lỗi", "Không thể cập nhật suất chiếu!", Alert.AlertType.ERROR);
                }
            }
        });
    }
    
    private void handleDeleteShowtime(SuatChieu sc) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Xóa suất chiếu ID: " + sc.getIdSuatChieu());
        confirm.setContentText("Bạn có chắc chắn muốn xóa suất chiếu này?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (suatChieuDAO.deleteSuatChieu(sc.getIdSuatChieu())) {
                showAlert("Thành công", "Đã xóa suất chiếu!", Alert.AlertType.INFORMATION);
                loadShowtimes();
            } else {
                showAlert("Lỗi", "Không thể xóa suất chiếu!", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void showStaff() {
        currentView = "staff";
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cinema/view/manage-staff.fxml"));
            Parent staffView = loader.load();
            
            // Get controls from loaded FXML
            staffTable = (TableView<NhanVien>) staffView.lookup("#staffTable");
            Button refreshBtn = (Button) staffView.lookup("#refreshStaffBtn");
            
            // Set button actions
            refreshBtn.setOnAction(e -> loadStaff());
            
            // Setup and load data
            setupStaffTable();
            loadStaff();
            
            // Replace content
            contentArea.getChildren().clear();
            contentArea.getChildren().add(staffView);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể tải giao diện quản lý nhân viên!", Alert.AlertType.ERROR);
        }
    }
    
    private void setupStaffTable() {
        if (staffTable == null) return;
        
        staffTable.getColumns().clear();
        
        TableColumn<NhanVien, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("idNhanVien"));
        idCol.setPrefWidth(100);
        
        TableColumn<NhanVien, String> nameCol = new TableColumn<>("Họ tên");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("hoTen"));
        nameCol.setPrefWidth(200);
        
        TableColumn<NhanVien, String> phoneCol = new TableColumn<>("SĐT");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("sdt"));
        phoneCol.setPrefWidth(120);
        
        TableColumn<NhanVien, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(180);
        
        TableColumn<NhanVien, String> statusCol = new TableColumn<>("Trạng thái");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("trangThai"));
        statusCol.setPrefWidth(120);
        
        TableColumn<NhanVien, Void> actionCol = new TableColumn<>("Thao tác");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Sửa");
            private final Button deleteBtn = new Button("Xóa");
            private final HBox pane = new HBox(5);
            
            {
                editBtn.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-cursor: hand;");
                
                editBtn.setOnAction(event -> {
                    NhanVien nv = getTableView().getItems().get(getIndex());
                    handleEditStaff(nv);
                });
                
                deleteBtn.setOnAction(event -> {
                    NhanVien nv = getTableView().getItems().get(getIndex());
                    handleDeleteStaff(nv);
                });
                
                pane.getChildren().addAll(editBtn, deleteBtn);
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
        
        staffTable.getColumns().addAll(idCol, nameCol, phoneCol, emailCol, statusCol, actionCol);
    }
    
    private void loadStaff() {
        if (staffTable == null) return;
        List<NhanVien> staffList = nhanVienDAO.getAllStaff();
        ObservableList<NhanVien> data = FXCollections.observableArrayList(staffList);
        staffTable.setItems(data);
    }
    
    private void handleEditStaff(NhanVien nv) {
        Dialog<NhanVien> dialog = new Dialog<>();
        dialog.setTitle("Sửa thông tin nhân viên");
        dialog.setHeaderText("Cập nhật thông tin: " + nv.getHoTen());

        ButtonType updateButtonType = new ButtonType("Cập nhật", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField hoTenField = new TextField(nv.getHoTen());
        TextField sdtField = new TextField(nv.getSdt());
        TextField emailField = new TextField(nv.getEmail());
        ComboBox<String> trangThaiCombo = new ComboBox<>();
        trangThaiCombo.getItems().addAll("DANGLAM", "NGHIPHEP");
        trangThaiCombo.setValue(nv.getTrangThai());

        grid.add(new Label("Họ tên:"), 0, 0);
        grid.add(hoTenField, 1, 0);
        grid.add(new Label("SĐT:"), 0, 1);
        grid.add(sdtField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Trạng thái:"), 0, 3);
        grid.add(trangThaiCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType) {
                nv.setHoTen(hoTenField.getText());
                nv.setSdt(sdtField.getText());
                nv.setEmail(emailField.getText());
                nv.setTrangThai(trangThaiCombo.getValue());
                return nv;
            }
            return null;
        });

        Optional<NhanVien> result = dialog.showAndWait();
        result.ifPresent(updatedNv -> {
            if (updatedNv != null) {
                if (nhanVienDAO.updateStaff(updatedNv)) {
                    showAlert("Thành công", "Đã cập nhật thông tin nhân viên!", Alert.AlertType.INFORMATION);
                    loadStaff();
                } else {
                    showAlert("Lỗi", "Không thể cập nhật nhân viên!", Alert.AlertType.ERROR);
                }
            }
        });
    }
    
    private void handleDeleteStaff(NhanVien nv) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Xóa nhân viên: " + nv.getHoTen());
        confirm.setContentText("Bạn có chắc chắn muốn xóa nhân viên này?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (nhanVienDAO.deleteStaff(nv.getIdNhanVien())) {
                showAlert("Thành công", "Đã xóa nhân viên!", Alert.AlertType.INFORMATION);
                loadStaff();
            } else {
                showAlert("Lỗi", "Không thể xóa nhân viên!", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleAddMovie() {
        Dialog<Phim> dialog = new Dialog<>();
        dialog.setTitle("Thêm phim mới");
        dialog.setHeaderText("Nhập thông tin phim");

        ButtonType addButtonType = new ButtonType("Thêm", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField tenField = new TextField();
        tenField.setPromptText("Tên phim");
        
        DatePicker ngayPhatHanhPicker = new DatePicker();
        ngayPhatHanhPicker.setPromptText("Ngày phát hành");
        
        TextField thoiLuongField = new TextField();
        thoiLuongField.setPromptText("Thời lượng (phút)");
        
        TextField ngonNguField = new TextField();
        ngonNguField.setPromptText("Ngôn ngữ chính");
        ngonNguField.setText("Tiếng Việt");
        
        TextArea noiDungArea = new TextArea();
        noiDungArea.setPromptText("Nội dung phim");
        noiDungArea.setPrefRowCount(3);

        grid.add(new Label("Tên phim:"), 0, 0);
        grid.add(tenField, 1, 0);
        grid.add(new Label("Ngày phát hành:"), 0, 1);
        grid.add(ngayPhatHanhPicker, 1, 1);
        grid.add(new Label("Thời lượng (phút):"), 0, 2);
        grid.add(thoiLuongField, 1, 2);
        grid.add(new Label("Ngôn ngữ:"), 0, 3);
        grid.add(ngonNguField, 1, 3);
        grid.add(new Label("Nội dung:"), 0, 4);
        grid.add(noiDungArea, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    Phim phim = new Phim();
                    phim.setTen(tenField.getText());
                    phim.setNgayPhatHanh(ngayPhatHanhPicker.getValue());
                    phim.setThoiLuong(Float.parseFloat(thoiLuongField.getText()));
                    phim.setNgonNguChinh(ngonNguField.getText());
                    phim.setNoiDung(noiDungArea.getText());
                    phim.setBanQuanLyId(SessionManager.getInstance().getUserId());
                    return phim;
                } catch (NumberFormatException e) {
                    showAlert("Lỗi", "Thời lượng phải là số!", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        Optional<Phim> result = dialog.showAndWait();
        result.ifPresent(phim -> {
            if (phim != null && phim.getTen() != null && !phim.getTen().isEmpty()) {
                if (phimDAO.addPhim(phim)) {
                    showAlert("Thành công", "Đã thêm phim mới!", Alert.AlertType.INFORMATION);
                    loadMovies();
                } else {
                    showAlert("Lỗi", "Không thể thêm phim!", Alert.AlertType.ERROR);
                }
            }
        });
    }

    private void handleEditMovie(Phim phim) {
        Dialog<Phim> dialog = new Dialog<>();
        dialog.setTitle("Sửa thông tin phim");
        dialog.setHeaderText("Cập nhật thông tin phim: " + phim.getTen());

        ButtonType updateButtonType = new ButtonType("Cập nhật", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField tenField = new TextField(phim.getTen());
        DatePicker ngayPhatHanhPicker = new DatePicker(phim.getNgayPhatHanh());
        TextField thoiLuongField = new TextField(String.valueOf(phim.getThoiLuong()));
        TextField ngonNguField = new TextField(phim.getNgonNguChinh());
        TextArea noiDungArea = new TextArea(phim.getNoiDung());
        noiDungArea.setPrefRowCount(3);

        grid.add(new Label("Tên phim:"), 0, 0);
        grid.add(tenField, 1, 0);
        grid.add(new Label("Ngày phát hành:"), 0, 1);
        grid.add(ngayPhatHanhPicker, 1, 1);
        grid.add(new Label("Thời lượng (phút):"), 0, 2);
        grid.add(thoiLuongField, 1, 2);
        grid.add(new Label("Ngôn ngữ:"), 0, 3);
        grid.add(ngonNguField, 1, 3);
        grid.add(new Label("Nội dung:"), 0, 4);
        grid.add(noiDungArea, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType) {
                try {
                    phim.setTen(tenField.getText());
                    phim.setNgayPhatHanh(ngayPhatHanhPicker.getValue());
                    phim.setThoiLuong(Float.parseFloat(thoiLuongField.getText()));
                    phim.setNgonNguChinh(ngonNguField.getText());
                    phim.setNoiDung(noiDungArea.getText());
                    return phim;
                } catch (NumberFormatException e) {
                    showAlert("Lỗi", "Thời lượng phải là số!", Alert.AlertType.ERROR);
                    return null;
                }
            }
            return null;
        });

        Optional<Phim> result = dialog.showAndWait();
        result.ifPresent(updatedPhim -> {
            if (updatedPhim != null) {
                if (phimDAO.updatePhim(updatedPhim)) {
                    showAlert("Thành công", "Đã cập nhật thông tin phim!", Alert.AlertType.INFORMATION);
                    loadMovies();
                } else {
                    showAlert("Lỗi", "Không thể cập nhật phim!", Alert.AlertType.ERROR);
                }
            }
        });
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
    private void showWorkSchedule() {
        contentArea.getChildren().clear();
        
        VBox scheduleView = new VBox(20);
        scheduleView.setStyle("-fx-padding: 30;");
        
        Label title = new Label("📅 Quản lý ca làm việc");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        // Toolbar
        HBox toolbar = new HBox(10);
        Button addBtn = new Button("Thêm lịch");
        addBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-padding: 8 15; -fx-cursor: hand;");
        
        Button refreshBtn = new Button("Làm mới");
        refreshBtn.setStyle("-fx-background-color: #607d8b; -fx-text-fill: white; -fx-padding: 8 15; -fx-cursor: hand;");
        
        toolbar.getChildren().addAll(addBtn, refreshBtn);
        
        // Table
        TableView<LichCuThe> scheduleTable = new TableView<>();
        scheduleTable.setPrefHeight(500);
        
        TableColumn<LichCuThe, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("idLichCuThe"));
        idCol.setPrefWidth(60);
        
        TableColumn<LichCuThe, String> staffCol = new TableColumn<>("Nhân viên");
        staffCol.setCellValueFactory(new PropertyValueFactory<>("nhanVienName"));
        staffCol.setPrefWidth(200);
        
        TableColumn<LichCuThe, LocalDate> dateCol = new TableColumn<>("Ngày làm");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("ngayLamViec"));
        dateCol.setPrefWidth(150);
        
        TableColumn<LichCuThe, String> shiftCol = new TableColumn<>("Ca làm");
        shiftCol.setCellValueFactory(new PropertyValueFactory<>("caLamViecNoiDung"));
        shiftCol.setPrefWidth(150);
        
        TableColumn<LichCuThe, Void> actionCol = new TableColumn<>("Thao tác");
        actionCol.setPrefWidth(200);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Sửa");
            private final Button deleteBtn = new Button("Xóa");
            private final HBox pane = new HBox(5);
            
            {
                editBtn.setStyle("-fx-background-color: #2196f3; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 5 10;");
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 5 10;");
                
                editBtn.setOnAction(event -> {
                    LichCuThe schedule = getTableView().getItems().get(getIndex());
                    handleEditSchedule(schedule, scheduleTable);
                });
                
                deleteBtn.setOnAction(event -> {
                    LichCuThe schedule = getTableView().getItems().get(getIndex());
                    handleDeleteSchedule(schedule, scheduleTable);
                });
                
                pane.getChildren().addAll(editBtn, deleteBtn);
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
        
        scheduleTable.getColumns().addAll(idCol, staffCol, dateCol, shiftCol, actionCol);
        
        // Load data
        loadScheduleData(scheduleTable);
        
        // Button actions
        addBtn.setOnAction(e -> handleAddSchedule(scheduleTable));
        refreshBtn.setOnAction(e -> loadScheduleData(scheduleTable));
        
        scheduleView.getChildren().addAll(title, toolbar, scheduleTable);
        contentArea.getChildren().add(scheduleView);
    }
    
    private void loadScheduleData(TableView<LichCuThe> table) {
        List<LichCuThe> schedules = lichCuTheDAO.getAllSchedules();
        table.setItems(FXCollections.observableArrayList(schedules));
    }
    
    private void handleAddSchedule(TableView<LichCuThe> table) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Thêm lịch làm việc");
        dialog.setHeaderText("Tạo lịch làm việc mới");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");
        
        Label staffLabel = new Label("Nhân viên:");
        ComboBox<NhanVien> staffCombo = new ComboBox<>();
        List<NhanVien> staffList = nhanVienDAO.getAllStaff();
        staffCombo.setItems(FXCollections.observableArrayList(staffList));
        staffCombo.setPrefWidth(250);
        
        Label dateLabel = new Label("Ngày làm:");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(250);
        
        Label shiftLabel = new Label("Ca làm:");
        ComboBox<CaLamViec> shiftCombo = new ComboBox<>();
        List<CaLamViec> shifts = caLamViecDAO.getAllShifts();
        shiftCombo.setItems(FXCollections.observableArrayList(shifts));
        shiftCombo.setPrefWidth(250);
        
        grid.add(staffLabel, 0, 0);
        grid.add(staffCombo, 1, 0);
        grid.add(dateLabel, 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(shiftLabel, 0, 2);
        grid.add(shiftCombo, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                NhanVien staff = staffCombo.getValue();
                LocalDate date = datePicker.getValue();
                CaLamViec shift = shiftCombo.getValue();
                
                if (staff != null && date != null && shift != null) {
                    LichCuThe schedule = new LichCuThe();
                    schedule.setNhanVienId(staff.getIdNhanVien());
                    schedule.setNgayLamViec(date);
                    schedule.setCaLamViecId(shift.getIdCaLamViec());
                    
                    if (lichCuTheDAO.addSchedule(schedule)) {
                        showAlert("Thành công", "Đã thêm lịch làm việc!", Alert.AlertType.INFORMATION);
                        loadScheduleData(table);
                    } else {
                        showAlert("Lỗi", "Không thể thêm lịch làm việc!", Alert.AlertType.ERROR);
                    }
                } else {
                    showAlert("Lỗi", "Vui lòng điền đầy đủ thông tin!", Alert.AlertType.WARNING);
                }
            }
        });
    }
    
    private void handleEditSchedule(LichCuThe schedule, TableView<LichCuThe> table) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Sửa lịch làm việc");
        dialog.setHeaderText("Cập nhật lịch làm việc #" + schedule.getIdLichCuThe());
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");
        
        Label staffLabel = new Label("Nhân viên:");
        ComboBox<NhanVien> staffCombo = new ComboBox<>();
        List<NhanVien> staffList = nhanVienDAO.getAllStaff();
        staffCombo.setItems(FXCollections.observableArrayList(staffList));
        staffCombo.setPrefWidth(250);
        // Set current value
        for (NhanVien nv : staffList) {
            if (nv.getIdNhanVien().equals(schedule.getNhanVienId())) {
                staffCombo.setValue(nv);
                break;
            }
        }
        
        Label dateLabel = new Label("Ngày làm:");
        DatePicker datePicker = new DatePicker(schedule.getNgayLamViec());
        datePicker.setPrefWidth(250);
        
        Label shiftLabel = new Label("Ca làm:");
        ComboBox<CaLamViec> shiftCombo = new ComboBox<>();
        List<CaLamViec> shifts = caLamViecDAO.getAllShifts();
        shiftCombo.setItems(FXCollections.observableArrayList(shifts));
        shiftCombo.setPrefWidth(250);
        // Set current value
        for (CaLamViec ca : shifts) {
            if (ca.getIdCaLamViec() == schedule.getCaLamViecId()) {
                shiftCombo.setValue(ca);
                break;
            }
        }
        
        grid.add(staffLabel, 0, 0);
        grid.add(staffCombo, 1, 0);
        grid.add(dateLabel, 0, 1);
        grid.add(datePicker, 1, 1);
        grid.add(shiftLabel, 0, 2);
        grid.add(shiftCombo, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                NhanVien staff = staffCombo.getValue();
                LocalDate date = datePicker.getValue();
                CaLamViec shift = shiftCombo.getValue();
                
                if (staff != null && date != null && shift != null) {
                    schedule.setNhanVienId(staff.getIdNhanVien());
                    schedule.setNgayLamViec(date);
                    schedule.setCaLamViecId(shift.getIdCaLamViec());
                    
                    if (lichCuTheDAO.updateSchedule(schedule)) {
                        showAlert("Thành công", "Đã cập nhật lịch làm việc!", Alert.AlertType.INFORMATION);
                        loadScheduleData(table);
                    } else {
                        showAlert("Lỗi", "Không thể cập nhật lịch làm việc!", Alert.AlertType.ERROR);
                    }
                }
            }
        });
    }
    
    private void handleDeleteSchedule(LichCuThe schedule, TableView<LichCuThe> table) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Xóa lịch làm việc?");
        confirm.setContentText("Bạn có chắc chắn muốn xóa lịch làm việc của " + schedule.getNhanVienName() + 
                             " ngày " + schedule.getNgayLamViec() + "?");
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (lichCuTheDAO.deleteSchedule(schedule.getIdLichCuThe())) {
                    showAlert("Thành công", "Đã xóa lịch làm việc!", Alert.AlertType.INFORMATION);
                    loadScheduleData(table);
                } else {
                    showAlert("Lỗi", "Không thể xóa lịch làm việc!", Alert.AlertType.ERROR);
                }
            }
        });
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

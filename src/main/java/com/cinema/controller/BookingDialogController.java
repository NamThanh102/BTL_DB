package com.cinema.controller;

import com.cinema.dao.SuatChieuDAO;
import com.cinema.dao.GheDAO;
import com.cinema.dao.VeDAO;
import com.cinema.dao.PhongChieuDAO;
import com.cinema.dao.PhuongThucThanhToanDAO;
import com.cinema.model.Phim;
import com.cinema.model.SuatChieu;
import com.cinema.model.Ghe;
import com.cinema.model.PhongChieu;
import com.cinema.model.PhuongThucThanhToan;
import com.cinema.util.SessionManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BookingDialogController {

    @FXML private Label movieTitleLabel;
    @FXML private ComboBox<SuatChieu> showtimeCombo;
    @FXML private ComboBox<PhuongThucThanhToan> paymentMethodCombo;
    @FXML private GridPane seatGrid;
    @FXML private Label selectedSeatsLabel;
    @FXML private Label totalPriceLabel;
    @FXML private Button confirmButton;
    @FXML private VBox seatContainer;

    private Phim phim;
    private SuatChieuDAO suatChieuDAO = new SuatChieuDAO();
    private GheDAO gheDAO = new GheDAO();
    private VeDAO veDAO = new VeDAO();
    private PhongChieuDAO phongChieuDAO = new PhongChieuDAO();
    private PhuongThucThanhToanDAO paymentMethodDAO = new PhuongThucThanhToanDAO();
    
    private List<Ghe> selectedSeats = new ArrayList<>();
    private List<ToggleButton> seatButtons = new ArrayList<>();

    public BookingDialogController(Phim phim) {
        this.phim = phim;
    }

    @FXML
    public void initialize() {
        movieTitleLabel.setText(phim.getTen());
        loadShowtimes();
        loadPaymentMethods();
        
        // Listen for showtime selection changes
        showtimeCombo.setOnAction(e -> loadSeats());
        
        confirmButton.setDisable(true);
    }

    private void loadShowtimes() {
        List<SuatChieu> showtimes = suatChieuDAO.getSuatChieusByPhimId(phim.getIdPhim());
        
        if (showtimes.isEmpty()) {
            showtimeCombo.setPromptText("Không có suất chiếu");
            showtimeCombo.setDisable(true);
            return;
        }
        
        showtimeCombo.getItems().addAll(showtimes);
        showtimeCombo.setPromptText("Chọn suất chiếu");
        
        // Custom cell factory to display showtime info
        showtimeCombo.setCellFactory(lv -> new ListCell<SuatChieu>() {
            @Override
            protected void updateItem(SuatChieu item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    PhongChieu phong = phongChieuDAO.getPhongChieuById(item.getPhongChieuId());
                    String phongName = phong != null ? "Phòng " + phong.getIdPhongChieu() : "Phòng ?";
                    setText(formatter.format(item.getThoiGianBatDau()) + " - " + phongName + " - " + item.getGiaVe() + " VNĐ");
                }
            }
        });
        
        showtimeCombo.setButtonCell(new ListCell<SuatChieu>() {
            @Override
            protected void updateItem(SuatChieu item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    PhongChieu phong = phongChieuDAO.getPhongChieuById(item.getPhongChieuId());
                    String phongName = phong != null ? "Phòng " + phong.getIdPhongChieu() : "Phòng ?";
                    setText(formatter.format(item.getThoiGianBatDau()) + " - " + phongName + " - " + item.getGiaVe() + " VNĐ");
                }
            }
        });
    }
    
    private void loadPaymentMethods() {
        List<PhuongThucThanhToan> methods = paymentMethodDAO.getAllPaymentMethods();
        
        if (methods.isEmpty()) {
            paymentMethodCombo.setPromptText("Không có phương thức thanh toán");
            paymentMethodCombo.setDisable(true);
            return;
        }
        
        paymentMethodCombo.getItems().addAll(methods);
        paymentMethodCombo.setPromptText("Chọn phương thức thanh toán");
        
        // Select first payment method by default
        if (!methods.isEmpty()) {
            paymentMethodCombo.getSelectionModel().selectFirst();
        }
    }

    private void loadSeats() {
        SuatChieu selectedShowtime = showtimeCombo.getValue();
        if (selectedShowtime == null) return;
        
        selectedSeats.clear();
        seatButtons.clear();
        seatGrid.getChildren().clear();
        
        List<Ghe> seats = gheDAO.getSeatsByRoomId(selectedShowtime.getPhongChieuId());
        
        if (seats.isEmpty()) {
            Label noSeats = new Label("Không có ghế trong phòng này");
            seatGrid.add(noSeats, 0, 0);
            return;
        }
        
        // Organize seats by row and column
        int maxRow = 0;
        int maxCol = 0;
        for (Ghe seat : seats) {
            int rowNum = getRowNumber(seat.getHang());
            if (rowNum > maxRow) maxRow = rowNum;
            if (seat.getCot() > maxCol) maxCol = seat.getCot();
        }
        
        // Create seat buttons
        for (Ghe seat : seats) {
            ToggleButton btn = new ToggleButton(seat.getHang() + seat.getCot());
            btn.setPrefSize(50, 50);
            btn.setUserData(seat);
            
            // Check if seat is available
            boolean isBooked = veDAO.isSeatBooked(selectedShowtime.getIdSuatChieu(), seat.getIdGhe());
            boolean isMaintenance = "BAOTRI".equals(seat.getTrangThai());
            
            if (isBooked) {
                btn.setDisable(true);
                btn.setStyle("-fx-background-color: #e53935; -fx-text-fill: white;");
            } else if (isMaintenance) {
                btn.setDisable(true);
                btn.setStyle("-fx-background-color: #999; -fx-text-fill: white;");
            } else {
                btn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white;");
            }
            
            btn.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    selectedSeats.add(seat);
                    btn.setStyle("-fx-background-color: #2196f3; -fx-text-fill: white;");
                } else {
                    selectedSeats.remove(seat);
                    btn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white;");
                }
                updateSummary();
            });
            
            seatButtons.add(btn);
            
            int row = getRowNumber(seat.getHang());
            int col = seat.getCot() - 1;
            seatGrid.add(btn, col, row);
        }
        
        // Add legend
        Label legend = new Label("🟢 Còn trống  🔵 Đã chọn  🔴 Đã đặt  ⚫ Bảo trì");
        legend.setStyle("-fx-font-size: 12px; -fx-padding: 10 0 0 0;");
        seatGrid.add(legend, 0, maxRow + 1, maxCol, 1);
        
        updateSummary();
    }
    
    private int getRowNumber(String hang) {
        return hang.charAt(0) - 'A';
    }

    private void updateSummary() {
        SuatChieu showtime = showtimeCombo.getValue();
        
        if (selectedSeats.isEmpty()) {
            selectedSeatsLabel.setText("Chưa chọn ghế");
            totalPriceLabel.setText("Tổng: 0 VNĐ");
            confirmButton.setDisable(true);
        } else {
            StringBuilder seats = new StringBuilder();
            for (Ghe seat : selectedSeats) {
                if (seats.length() > 0) seats.append(", ");
                seats.append(seat.getHang()).append(seat.getCot());
            }
            selectedSeatsLabel.setText("Ghế đã chọn: " + seats.toString());
            
            int total = showtime.getGiaVe() * selectedSeats.size();
            totalPriceLabel.setText("Tổng: " + total + " VNĐ");
            confirmButton.setDisable(false);
        }
    }

    @FXML
    private void handleConfirm() {
        if (selectedSeats.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn ít nhất một ghế!");
            return;
        }
        
        SuatChieu showtime = showtimeCombo.getValue();
        if (showtime == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn suất chiếu!");
            return;
        }
        
        PhuongThucThanhToan paymentMethod = paymentMethodCombo.getValue();
        if (paymentMethod == null) {
            showAlert(Alert.AlertType.WARNING, "Cảnh báo", "Vui lòng chọn phương thức thanh toán!");
            return;
        }
        
        // Confirm booking
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận đặt vé");
        confirm.setHeaderText("Bạn có chắc muốn đặt vé?");
        confirm.setContentText("Số ghế: " + selectedSeats.size() + 
                             "\nTổng tiền: " + (showtime.getGiaVe() * selectedSeats.size()) + " VNĐ" +
                             "\nPhương thức: " + paymentMethod.getNoiDung());
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    String customerId = SessionManager.getInstance().getUserId();
                    
                    // Create invoice with selected payment method
                    int hoaDonId = veDAO.createHoaDon(customerId, paymentMethod.getIdPhuongThucThanhToan());
                    
                    if (hoaDonId <= 0) {
                        showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể tạo hóa đơn!");
                        return;
                    }
                    
                    // Create tickets for each seat
                    boolean allSuccess = true;
                    for (Ghe seat : selectedSeats) {
                        boolean success = veDAO.createVe(hoaDonId, showtime.getIdSuatChieu(), seat.getIdGhe());
                        if (!success) {
                            allSuccess = false;
                            break;
                        }
                    }
                    
                    if (allSuccess) {
                        showAlert(Alert.AlertType.INFORMATION, "Thành công", 
                            "Đặt vé thành công!\nMã hóa đơn: " + hoaDonId);
                        closeDialog();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Lỗi", "Có lỗi khi đặt vé. Một số ghế có thể đã được đặt!");
                        loadSeats(); // Reload seats to show updated status
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Đã xảy ra lỗi: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) confirmButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

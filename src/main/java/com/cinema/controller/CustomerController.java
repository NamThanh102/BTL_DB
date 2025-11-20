package com.cinema.controller;

import com.cinema.dao.PhimDAO;
import com.cinema.dao.UserDAO;
import com.cinema.dao.KhachHangDAO;
import com.cinema.dao.VeDAO;
import com.cinema.model.Phim;
import com.cinema.model.KhachHang;
import com.cinema.model.TicketInfo;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class CustomerController {

    @FXML private Label welcomeLabel;
    @FXML private StackPane contentArea;
    @FXML private VBox movieListContainer;

    private PhimDAO phimDAO = new PhimDAO();
    private UserDAO userDAO = new UserDAO();
    private KhachHangDAO khachHangDAO = new KhachHangDAO();
    private VeDAO veDAO = new VeDAO();

    @FXML
    public void initialize() {
        // Set welcome message
        String userName = SessionManager.getInstance().getUserName();
        welcomeLabel.setText("Xin chào, " + userName);
        
        // Load movies
        loadMovies();
    }

    private void loadMovies() {
        List<Phim> phims = phimDAO.getAllPhims();
        movieListContainer.getChildren().clear();
        
        for (Phim phim : phims) {
            VBox movieCard = createMovieCard(phim);
            movieListContainer.getChildren().add(movieCard);
        }
    }

    private VBox createMovieCard(Phim phim) {
        VBox card = new VBox(10);
        card.getStyleClass().add("movie-card");
        card.setPadding(new Insets(15));
        
        Label title = new Label(phim.getTen());
        title.getStyleClass().add("movie-title");
        
        Label info = new Label(String.format("Thời lượng: %.0f phút | Ngôn ngữ: %s", 
                                              phim.getThoiLuong(), phim.getNgonNguChinh()));
        info.getStyleClass().add("movie-info");
        
        Label description = new Label(phim.getNoiDung());
        description.getStyleClass().add("movie-info");
        description.setWrapText(true);
        description.setMaxWidth(700);
        
        Button bookButton = new Button("Đặt vé");
        bookButton.getStyleClass().add("book-button");
        bookButton.setOnAction(e -> showBookingForMovie(phim));
        
        HBox buttonBox = new HBox(bookButton);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));
        
        card.getChildren().addAll(title, info, description, buttonBox);
        return card;
    }

    private void showBookingForMovie(Phim phim) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cinema/view/booking-dialog.fxml"));
            loader.setControllerFactory(c -> new BookingDialogController(phim));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setTitle("Đặt vé - " + phim.getTen());
            stage.setScene(new Scene(root));
            stage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể mở giao diện đặt vé!");
        }
    }

    @FXML
    private void showMovies() {
        contentArea.getChildren().clear();
        
        VBox movieView = new VBox(20);
        movieView.setPadding(new Insets(20));
        
        Label title = new Label("Danh sách phim");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        VBox moviesContainer = new VBox(15);
        List<Phim> phims = phimDAO.getAllPhims();
        
        if (phims.isEmpty()) {
            Label emptyLabel = new Label("Chưa có phim nào.");
            emptyLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666; -fx-padding: 20;");
            moviesContainer.getChildren().add(emptyLabel);
        } else {
            for (Phim phim : phims) {
                VBox movieCard = createMovieCard(phim);
                moviesContainer.getChildren().add(movieCard);
            }
        }
        
        scrollPane.setContent(moviesContainer);
        movieView.getChildren().addAll(title, scrollPane);
        
        contentArea.getChildren().add(movieView);
    }

    @FXML
    private void showBooking() {
        contentArea.getChildren().clear();
        
        List<TicketInfo> tickets = veDAO.getDetailedTicketsByCustomerId(SessionManager.getInstance().getUserId());
        
        VBox bookingView = new VBox(20);
        bookingView.setPadding(new Insets(20));
        
        Label title = new Label("Vé đã đặt");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        if (tickets.isEmpty()) {
            Label emptyLabel = new Label("Bạn chưa đặt vé nào.");
            emptyLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666; -fx-padding: 20;");
            bookingView.getChildren().addAll(title, emptyLabel);
        } else {
            TableView<TicketInfo> table = new TableView<>();
            table.setPrefHeight(500);
            
            TableColumn<TicketInfo, Integer> idCol = new TableColumn<>("Mã vé");
            idCol.setCellValueFactory(new PropertyValueFactory<>("ticketId"));
            idCol.setPrefWidth(80);
            
            TableColumn<TicketInfo, String> movieCol = new TableColumn<>("Phim");
            movieCol.setCellValueFactory(new PropertyValueFactory<>("movieName"));
            movieCol.setPrefWidth(200);
            
            TableColumn<TicketInfo, LocalDateTime> showtimeCol = new TableColumn<>("Suất chiếu");
            showtimeCol.setCellValueFactory(new PropertyValueFactory<>("showtime"));
            showtimeCol.setPrefWidth(150);
            showtimeCol.setCellFactory(column -> new TableCell<TicketInfo, LocalDateTime>() {
                private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                @Override
                protected void updateItem(LocalDateTime item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : formatter.format(item));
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
                    setText(empty || item == null ? null : String.format("%,.0f VNĐ", item));
                }
            });
            
            TableColumn<TicketInfo, String> statusCol = new TableColumn<>("Trạng thái");
            statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
            statusCol.setPrefWidth(120);
            
            table.getColumns().addAll(idCol, movieCol, showtimeCol, roomCol, seatCol, priceCol, statusCol);
            table.setItems(FXCollections.observableArrayList(tickets));
            
            bookingView.getChildren().addAll(title, table);
        }
        
        contentArea.getChildren().add(bookingView);
    }

    @FXML
    private void showHistory() {
        contentArea.getChildren().clear();
        
        VBox historyView = new VBox(20);
        historyView.setPadding(new Insets(20));
        
        Label title = new Label("Lịch sử giao dịch");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        Label info = new Label("Chức năng đang được phát triển. Bạn có thể xem lịch sử vé đã mua tại đây.");
        info.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
        
        historyView.getChildren().addAll(title, info);
        contentArea.getChildren().add(historyView);
    }

    @FXML
    private void showProfile() {
        KhachHang customer = khachHangDAO.findById(SessionManager.getInstance().getUserId());
        if (customer == null) {
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không tìm thấy thông tin khách hàng!");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Chỉnh sửa thông tin cá nhân");
        dialog.setHeaderText("Cập nhật thông tin của bạn");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(customer.getHoTen());
        TextField phoneField = new TextField(customer.getSdt());
        TextField emailField = new TextField(customer.getEmail());
        DatePicker birthDatePicker = new DatePicker(customer.getNgaySinh());

        grid.add(new Label("Họ và tên:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Số điện thoại:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Ngày sinh:"), 0, 3);
        grid.add(birthDatePicker, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            LocalDate birthDate = birthDatePicker.getValue();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || birthDate == null) {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Vui lòng điền đầy đủ thông tin!");
                return;
            }

            customer.setHoTen(name);
            customer.setSdt(phone);
            customer.setEmail(email);
            customer.setNgaySinh(birthDate);

            if (khachHangDAO.update(customer)) {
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
    private void handleChangePassword() {
        PasswordChangeDialog.showChangePasswordDialog(
            SessionManager.getInstance().getUserId(),
            SessionManager.getInstance().getUserRole()
        );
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
}

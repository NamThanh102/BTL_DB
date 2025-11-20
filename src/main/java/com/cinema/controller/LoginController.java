package com.cinema.controller;

import com.cinema.dao.UserDAO;
import com.cinema.model.KhachHang;
import com.cinema.model.NhanVien;
import com.cinema.model.BanQuanLy;
import com.cinema.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        errorLabel.setText("");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        // Authenticate
        String role = userDAO.authenticate(username, password);

        if (role == null) {
            errorLabel.setText("Tài khoản hoặc mật khẩu không đúng!");
            return;
        }

        // Set session
        switch (role) {
            case "KHACHHANG":
                KhachHang kh = userDAO.getCustomerByUsername(username);
                SessionManager.getInstance().setUser(kh.getIdKhachHang(), role, kh.getHoTen());
                loadDashboard("/com/cinema/view/customer-dashboard.fxml", "Trang khách hàng");
                break;
            case "NHANVIEN":
                NhanVien nv = userDAO.getStaffByUsername(username);
                SessionManager.getInstance().setUser(nv.getIdNhanVien(), role, nv.getHoTen());
                loadDashboard("/com/cinema/view/staff-dashboard.fxml", "Trang nhân viên");
                break;
            case "QUANLY":
                BanQuanLy bql = userDAO.getManagerByUsername(username);
                SessionManager.getInstance().setUser(bql.getIdBanQuanLy(), role, bql.getHoTen());
                loadDashboard("/com/cinema/view/manager-dashboard.fxml", "Trang quản lý");
                break;
        }
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cinema/view/register.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Đăng ký tài khoản");
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Không thể mở trang đăng ký!");
        }
    }

    private void loadDashboard(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 700));
            stage.setTitle(title);
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Không thể tải giao diện!");
        }
    }
}

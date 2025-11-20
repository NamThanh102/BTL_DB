package com.cinema.controller;

import com.cinema.dao.UserDAO;
import com.cinema.model.KhachHang;
import com.cinema.util.PasswordUtil;
import com.cinema.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField fullNameField;
    @FXML private DatePicker birthDatePicker;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private Label errorLabel;

    private UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        errorLabel.setText("");
    }

    @FXML
    private void handleRegister() {
        // Get values
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String fullName = fullNameField.getText().trim();
        LocalDate birthDate = birthDatePicker.getValue();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        // Validate
        if (!ValidationUtil.isNotEmpty(username) || !ValidationUtil.isNotEmpty(password) ||
            !ValidationUtil.isNotEmpty(fullName) || birthDate == null ||
            !ValidationUtil.isNotEmpty(phone) || !ValidationUtil.isNotEmpty(email)) {
            errorLabel.setText("Vui lòng điền đầy đủ tất cả thông tin!");
            return;
        }

        if (!ValidationUtil.isValidUsername(username)) {
            errorLabel.setText("Tài khoản phải từ 8-20 ký tự, không có dấu cách!");
            return;
        }

        if (!PasswordUtil.isValidPassword(password)) {
            errorLabel.setText("Mật khẩu phải tối thiểu 8 ký tự, có chữ hoa và ký tự đặc biệt!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Mật khẩu xác nhận không khớp!");
            return;
        }

        if (!ValidationUtil.isValidBirthDate(birthDate)) {
            errorLabel.setText("Ngày sinh không hợp lệ!");
            return;
        }

        if (!ValidationUtil.isValidPhone(phone)) {
            errorLabel.setText("Số điện thoại phải có 10-11 chữ số!");
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            errorLabel.setText("Email không hợp lệ!");
            return;
        }

        if (userDAO.usernameExists(username)) {
            errorLabel.setText("Tài khoản đã tồn tại!");
            return;
        }

        // Create customer
        KhachHang khachHang = new KhachHang();
        khachHang.setTaiKhoan(username);
        khachHang.setMatKhau(password); // Will be hashed in DAO
        khachHang.setHoTen(fullName);
        khachHang.setNgaySinh(birthDate);
        khachHang.setSdt(phone);
        khachHang.setEmail(email);

        // Register
        if (userDAO.registerCustomer(khachHang)) {
            showAlert("Thành công", "Đăng ký tài khoản thành công!", Alert.AlertType.INFORMATION);
            handleBackToLogin();
        } else {
            errorLabel.setText("Đăng ký thất bại! Vui lòng thử lại.");
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/cinema/view/login.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("Đăng nhập");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

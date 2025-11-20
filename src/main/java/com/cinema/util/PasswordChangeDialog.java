package com.cinema.util;

import com.cinema.dao.UserDAO;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.util.Optional;

public class PasswordChangeDialog {
    
    public static void showChangePasswordDialog(String userId, String userRole) {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Đổi mật khẩu");
        dialog.setHeaderText("Nhập mật khẩu mới");

        ButtonType changeButtonType = new ButtonType("Đổi mật khẩu", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(changeButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        PasswordField currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Mật khẩu hiện tại");
        
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Mật khẩu mới");
        
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Xác nhận mật khẩu mới");

        grid.add(new Label("Mật khẩu hiện tại:"), 0, 0);
        grid.add(currentPasswordField, 1, 0);
        grid.add(new Label("Mật khẩu mới:"), 0, 1);
        grid.add(newPasswordField, 1, 1);
        grid.add(new Label("Xác nhận mật khẩu:"), 0, 2);
        grid.add(confirmPasswordField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == changeButtonType) {
                return new String[]{
                    currentPasswordField.getText(),
                    newPasswordField.getText(),
                    confirmPasswordField.getText()
                };
            }
            return null;
        });

        Optional<String[]> result = dialog.showAndWait();
        result.ifPresent(passwords -> {
            String currentPassword = passwords[0];
            String newPassword = passwords[1];
            String confirmPassword = passwords[2];

            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                showAlert("Lỗi", "Vui lòng điền đầy đủ thông tin!", Alert.AlertType.ERROR);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                showAlert("Lỗi", "Mật khẩu xác nhận không khớp!", Alert.AlertType.ERROR);
                return;
            }

            if (newPassword.length() < 6) {
                showAlert("Lỗi", "Mật khẩu mới phải có ít nhất 6 ký tự!", Alert.AlertType.ERROR);
                return;
            }

            UserDAO userDAO = new UserDAO();
            if (userDAO.changePassword(userId, userRole, currentPassword, newPassword)) {
                showAlert("Thành công", "Đã đổi mật khẩu thành công!", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Lỗi", "Mật khẩu hiện tại không đúng hoặc không thể đổi mật khẩu!", Alert.AlertType.ERROR);
            }
        });
    }

    private static void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

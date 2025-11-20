package com.cinema.dao;

import com.cinema.model.PhuongThucThanhToan;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhuongThucThanhToanDAO {

    /**
     * Get all payment methods
     */
    public List<PhuongThucThanhToan> getAllPaymentMethods() {
        List<PhuongThucThanhToan> methods = new ArrayList<>();
        String sql = "SELECT * FROM PhuongThucThanhToan";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                PhuongThucThanhToan method = new PhuongThucThanhToan();
                method.setIdPhuongThucThanhToan(rs.getInt("idPhuongThucThanhToan"));
                method.setNoiDung(rs.getString("NoiDung"));
                methods.add(method);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return methods;
    }

    /**
     * Get payment method by ID
     */
    public PhuongThucThanhToan getPaymentMethodById(int id) {
        String sql = "SELECT * FROM PhuongThucThanhToan WHERE idPhuongThucThanhToan = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                PhuongThucThanhToan method = new PhuongThucThanhToan();
                method.setIdPhuongThucThanhToan(rs.getInt("idPhuongThucThanhToan"));
                method.setNoiDung(rs.getString("NoiDung"));
                return method;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

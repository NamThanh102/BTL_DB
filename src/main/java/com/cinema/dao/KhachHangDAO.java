package com.cinema.dao;

import com.cinema.model.KhachHang;
import com.cinema.util.DatabaseConnection;

import java.sql.*;

public class KhachHangDAO {

    /**
     * Find customer by ID
     */
    public KhachHang findById(String customerId) {
        String sql = "SELECT * FROM KhachHang WHERE idKhachHang = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                KhachHang kh = new KhachHang();
                kh.setIdKhachHang(rs.getString("idKhachHang"));
                kh.setTaiKhoan(rs.getString("TaiKhoan"));
                kh.setMatKhau(rs.getString("MatKhau"));
                kh.setHoTen(rs.getString("HoTen"));
                
                Date ngaySinh = rs.getDate("NgaySinh");
                if (ngaySinh != null) {
                    kh.setNgaySinh(ngaySinh.toLocalDate());
                }
                
                kh.setSdt(rs.getString("SĐT"));
                kh.setEmail(rs.getString("Email"));
                kh.setVaiTro(rs.getString("VaiTro"));
                
                return kh;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Update customer profile
     */
    public boolean update(KhachHang khachHang) {
        String sql = "UPDATE KhachHang SET HoTen = ?, NgaySinh = ?, SĐT = ?, Email = ? WHERE idKhachHang = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, khachHang.getHoTen());
            stmt.setDate(2, Date.valueOf(khachHang.getNgaySinh()));
            stmt.setString(3, khachHang.getSdt());
            stmt.setString(4, khachHang.getEmail());
            stmt.setString(5, khachHang.getIdKhachHang());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

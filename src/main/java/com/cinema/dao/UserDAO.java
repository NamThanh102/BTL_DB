package com.cinema.dao;

import com.cinema.model.KhachHang;
import com.cinema.model.NhanVien;
import com.cinema.model.BanQuanLy;
import com.cinema.util.DatabaseConnection;
import com.cinema.util.PasswordUtil;

import java.sql.*;
import java.time.LocalDate;

public class UserDAO {

    /**
     * Authenticate user by username and password
     * Returns user role if successful, null otherwise
     */
    public String authenticate(String username, String password) {
        // Try Customer
        KhachHang khachHang = getCustomerByUsername(username);
        if (khachHang != null && PasswordUtil.checkPassword(password, khachHang.getMatKhau())) {
            return "KHACHHANG";
        }

        // Try Staff
        NhanVien nhanVien = getStaffByUsername(username);
        if (nhanVien != null && PasswordUtil.checkPassword(password, nhanVien.getMatKhau())) {
            return "NHANVIEN";
        }

        // Try Manager
        BanQuanLy banQuanLy = getManagerByUsername(username);
        if (banQuanLy != null && PasswordUtil.checkPassword(password, banQuanLy.getMatKhau())) {
            return "QUANLY";
        }

        return null;
    }

    /**
     * Get Customer by username
     */
    public KhachHang getCustomerByUsername(String username) {
        String sql = "SELECT * FROM KhachHang WHERE TaiKhoan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                KhachHang kh = new KhachHang();
                kh.setIdKhachHang(rs.getString("idKhachHang"));
                kh.setTaiKhoan(rs.getString("TaiKhoan"));
                kh.setMatKhau(rs.getString("MatKhau"));
                kh.setHoTen(rs.getString("HoTen"));
                kh.setNgaySinh(rs.getDate("NgaySinh").toLocalDate());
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
     * Get Staff by username
     */
    public NhanVien getStaffByUsername(String username) {
        String sql = "SELECT * FROM NhanVien WHERE TaiKhoan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setIdNhanVien(rs.getString("idNhanVien"));
                nv.setTaiKhoan(rs.getString("TaiKhoan"));
                nv.setMatKhau(rs.getString("MatKhau"));
                nv.setHoTen(rs.getString("HoTen"));
                nv.setSdt(rs.getString("SĐT"));
                nv.setEmail(rs.getString("Email"));
                nv.setNgayBatDau(rs.getDate("NgayBatDau").toLocalDate());
                nv.setVaiTro(rs.getString("VaiTro"));
                nv.setTrangThai(rs.getString("TrangThai"));
                nv.setBanQuanLyId(rs.getString("BanQuanLy_idBanQuanLy"));
                return nv;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get Manager by username
     */
    public BanQuanLy getManagerByUsername(String username) {
        String sql = "SELECT * FROM BanQuanLy WHERE TaiKhoan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                BanQuanLy bql = new BanQuanLy();
                bql.setIdBanQuanLy(rs.getString("idBanQuanLy"));
                bql.setTaiKhoan(rs.getString("TaiKhoan"));
                bql.setMatKhau(rs.getString("MatKhau"));
                bql.setHoTen(rs.getString("HoTen"));
                bql.setNgaySinh(rs.getDate("NgaySinh").toLocalDate());
                bql.setSdt(rs.getString("SĐT"));
                bql.setEmail(rs.getString("Email"));
                bql.setVaiTro(rs.getString("VaiTro"));
                return bql;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Register new customer
     */
    public boolean registerCustomer(KhachHang khachHang) {
        // Generate ID first, before opening any connections
        String newId = generateCustomerId();
        
        String sql = "INSERT INTO KhachHang (idKhachHang, TaiKhoan, MatKhau, HoTen, NgaySinh, SĐT, Email, VaiTro) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newId);
            stmt.setString(2, khachHang.getTaiKhoan());
            stmt.setString(3, PasswordUtil.hashPassword(khachHang.getMatKhau()));
            stmt.setString(4, khachHang.getHoTen());
            stmt.setDate(5, Date.valueOf(khachHang.getNgaySinh()));
            stmt.setString(6, khachHang.getSdt());
            stmt.setString(7, khachHang.getEmail());
            stmt.setString(8, "KHACHHANG");
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Check if username exists
     */
    public boolean usernameExists(String username) {
        return getCustomerByUsername(username) != null ||
               getStaffByUsername(username) != null ||
               getManagerByUsername(username) != null;
    }

    /**
     * Generate new customer ID
     */
    private String generateCustomerId() {
        String sql = "SELECT COUNT(*) as count FROM KhachHang";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                int count = rs.getInt("count") + 1;
                return "KH" + String.format("%018d", count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return "KH" + String.format("%018d", 1);
    }

    /**
     * Change password for user
     */
    public boolean changePassword(String userId, String userRole, String currentPassword, String newPassword) {
        String sql = null;
        String tableName = null;
        String idColumn = null;

        // Determine table and column based on user role
        switch (userRole) {
            case "KHACHHANG":
                tableName = "KhachHang";
                idColumn = "idKhachHang";
                break;
            case "NHANVIEN":
                tableName = "NhanVien";
                idColumn = "idNhanVien";
                break;
            case "QUANLY":
                tableName = "BanQuanLy";
                idColumn = "idBanQuanLy";
                break;
            default:
                return false;
        }

        // First, verify current password
        sql = "SELECT MatKhau FROM " + tableName + " WHERE " + idColumn + " = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("MatKhau");
                if (!PasswordUtil.checkPassword(currentPassword, storedPassword)) {
                    return false; // Current password is incorrect
                }
            } else {
                return false; // User not found
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        // Update password
        sql = "UPDATE " + tableName + " SET MatKhau = ? WHERE " + idColumn + " = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, PasswordUtil.hashPassword(newPassword));
            stmt.setString(2, userId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

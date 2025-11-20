package com.cinema.dao;

import com.cinema.model.NhanVien;
import com.cinema.util.DatabaseConnection;
import com.cinema.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {

    /**
     * Get all staff
     */
    public List<NhanVien> getAllStaff() {
        List<NhanVien> staffList = new ArrayList<>();
        String sql = "SELECT * FROM NhanVien ORDER BY HoTen";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                NhanVien nv = createStaffFromResultSet(rs);
                staffList.add(nv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return staffList;
    }

    /**
     * Add new staff
     */
    public boolean addStaff(NhanVien nhanVien) {
        String sql = "INSERT INTO NhanVien (idNhanVien, TaiKhoan, MatKhau, HoTen, SĐT, Email, " +
                     "NgayBatDau, VaiTro, TrangThai, BanQuanLy_idBanQuanLy) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, 'NHANVIEN', ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String newId = generateStaffId();
            
            stmt.setString(1, newId);
            stmt.setString(2, nhanVien.getTaiKhoan());
            stmt.setString(3, PasswordUtil.hashPassword(nhanVien.getMatKhau()));
            stmt.setString(4, nhanVien.getHoTen());
            stmt.setString(5, nhanVien.getSdt());
            stmt.setString(6, nhanVien.getEmail());
            stmt.setDate(7, Date.valueOf(nhanVien.getNgayBatDau()));
            stmt.setString(8, nhanVien.getTrangThai());
            stmt.setString(9, nhanVien.getBanQuanLyId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update staff
     */
    public boolean updateStaff(NhanVien nhanVien) {
        String sql = "UPDATE NhanVien SET HoTen = ?, SĐT = ?, Email = ?, TrangThai = ? WHERE idNhanVien = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nhanVien.getHoTen());
            stmt.setString(2, nhanVien.getSdt());
            stmt.setString(3, nhanVien.getEmail());
            stmt.setString(4, nhanVien.getTrangThai());
            stmt.setString(5, nhanVien.getIdNhanVien());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete staff
     */
    public boolean deleteStaff(String id) {
        String sql = "DELETE FROM NhanVien WHERE idNhanVien = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Search customers
     */
    public List<com.cinema.model.KhachHang> searchCustomers(String keyword) {
        List<com.cinema.model.KhachHang> customers = new ArrayList<>();
        String sql = "SELECT * FROM KhachHang WHERE HoTen LIKE ? OR SĐT LIKE ? OR Email LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                com.cinema.model.KhachHang kh = new com.cinema.model.KhachHang();
                kh.setIdKhachHang(rs.getString("idKhachHang"));
                kh.setTaiKhoan(rs.getString("TaiKhoan"));
                kh.setHoTen(rs.getString("HoTen"));
                kh.setNgaySinh(rs.getDate("NgaySinh").toLocalDate());
                kh.setSdt(rs.getString("SĐT"));
                kh.setEmail(rs.getString("Email"));
                customers.add(kh);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }

    private NhanVien createStaffFromResultSet(ResultSet rs) throws SQLException {
        NhanVien nv = new NhanVien();
        nv.setIdNhanVien(rs.getString("idNhanVien"));
        nv.setTaiKhoan(rs.getString("TaiKhoan"));
        nv.setHoTen(rs.getString("HoTen"));
        nv.setSdt(rs.getString("SĐT"));
        nv.setEmail(rs.getString("Email"));
        nv.setNgayBatDau(rs.getDate("NgayBatDau").toLocalDate());
        nv.setTrangThai(rs.getString("TrangThai"));
        nv.setBanQuanLyId(rs.getString("BanQuanLy_idBanQuanLy"));
        return nv;
    }

    private String generateStaffId() {
        String sql = "SELECT COUNT(*) as count FROM NhanVien";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int count = rs.getInt("count") + 1;
                return "NV" + String.format("%018d", count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "NV" + String.format("%018d", 1);
    }

    /**
     * Find staff by ID
     */
    public NhanVien findById(String staffId) {
        String sql = "SELECT * FROM NhanVien WHERE idNhanVien = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, staffId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createStaffFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Update staff profile
     */
    public boolean update(NhanVien nhanVien) {
        String sql = "UPDATE NhanVien SET HoTen = ?, SĐT = ?, Email = ? WHERE idNhanVien = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nhanVien.getHoTen());
            stmt.setString(2, nhanVien.getSdt());
            stmt.setString(3, nhanVien.getEmail());
            stmt.setString(4, nhanVien.getIdNhanVien());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

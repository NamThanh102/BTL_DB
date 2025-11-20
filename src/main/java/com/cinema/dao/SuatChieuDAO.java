package com.cinema.dao;

import com.cinema.model.SuatChieu;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SuatChieuDAO {

    /**
     * Get all showtimes
     */
    public List<SuatChieu> getAllSuatChieus() {
        List<SuatChieu> suatChieus = new ArrayList<>();
        String sql = "SELECT * FROM SuatChieu ORDER BY ThoiGianBatDau DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                SuatChieu sc = createSuatChieuFromResultSet(rs);
                suatChieus.add(sc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suatChieus;
    }

    /**
     * Get showtimes by movie ID
     */
    public List<SuatChieu> getSuatChieusByPhimId(int phimId) {
        List<SuatChieu> suatChieus = new ArrayList<>();
        String sql = "SELECT * FROM SuatChieu WHERE Phim_idPhim = ? ORDER BY ThoiGianBatDau";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, phimId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                SuatChieu sc = createSuatChieuFromResultSet(rs);
                suatChieus.add(sc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return suatChieus;
    }

    /**
     * Add new showtime
     */
    public boolean addSuatChieu(SuatChieu suatChieu) {
        String sql = "INSERT INTO SuatChieu (GiaVe, ThoiGianBatDau, ThoiGianKetThuc, " +
                     "PhongChieu_idPhongChieu, Phim_idPhim, BanQuanLy_idBanQuanLy) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, suatChieu.getGiaVe());
            stmt.setTimestamp(2, Timestamp.valueOf(suatChieu.getThoiGianBatDau()));
            stmt.setTimestamp(3, Timestamp.valueOf(suatChieu.getThoiGianKetThuc()));
            stmt.setInt(4, suatChieu.getPhongChieuId());
            stmt.setInt(5, suatChieu.getPhimId());
            stmt.setString(6, suatChieu.getBanQuanLyId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update existing showtime
     */
    public boolean updateSuatChieu(SuatChieu suatChieu) {
        String sql = "UPDATE SuatChieu SET GiaVe = ?, ThoiGianBatDau = ?, ThoiGianKetThuc = ?, " +
                     "PhongChieu_idPhongChieu = ?, Phim_idPhim = ? WHERE idSuatChieu = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, suatChieu.getGiaVe());
            stmt.setTimestamp(2, Timestamp.valueOf(suatChieu.getThoiGianBatDau()));
            stmt.setTimestamp(3, Timestamp.valueOf(suatChieu.getThoiGianKetThuc()));
            stmt.setInt(4, suatChieu.getPhongChieuId());
            stmt.setInt(5, suatChieu.getPhimId());
            stmt.setInt(6, suatChieu.getIdSuatChieu());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete showtime by ID
     */
    public boolean deleteSuatChieu(int id) {
        String sql = "DELETE FROM SuatChieu WHERE idSuatChieu = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Helper method to create SuatChieu from ResultSet
     */
    private SuatChieu createSuatChieuFromResultSet(ResultSet rs) throws SQLException {
        SuatChieu sc = new SuatChieu();
        sc.setIdSuatChieu(rs.getInt("idSuatChieu"));
        sc.setGiaVe(rs.getInt("GiaVe"));
        sc.setThoiGianBatDau(rs.getTimestamp("ThoiGianBatDau").toLocalDateTime());
        sc.setThoiGianKetThuc(rs.getTimestamp("ThoiGianKetThuc").toLocalDateTime());
        sc.setPhongChieuId(rs.getInt("PhongChieu_idPhongChieu"));
        sc.setPhimId(rs.getInt("Phim_idPhim"));
        sc.setBanQuanLyId(rs.getString("BanQuanLy_idBanQuanLy"));
        return sc;
    }
}

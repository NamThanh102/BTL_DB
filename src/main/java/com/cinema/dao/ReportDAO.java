package com.cinema.dao;

import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ReportDAO {

    /**
     * Get total revenue between dates
     */
    public double getTotalRevenue(LocalDate fromDate, LocalDate toDate) {
        String sql = "SELECT SUM(sc.GiaVe) as total " +
                     "FROM VeXemPhim v " +
                     "JOIN SuatChieu sc ON v.SuatChieu_idSuatChieu = sc.idSuatChieu " +
                     "JOIN HoaDon h ON v.HoaDon_idHoaDon = h.idHoaDon " +
                     "WHERE DATE(h.NgayThanhToan) BETWEEN ? AND ? " +
                     "AND v.TrangThai IN ('CONHIEULUC', 'HETHAN')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(fromDate));
            stmt.setDate(2, Date.valueOf(toDate));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Get total tickets sold between dates
     */
    public int getTotalTicketsSold(LocalDate fromDate, LocalDate toDate) {
        String sql = "SELECT COUNT(*) as total " +
                     "FROM VeXemPhim v " +
                     "JOIN HoaDon h ON v.HoaDon_idHoaDon = h.idHoaDon " +
                     "WHERE DATE(h.NgayThanhToan) BETWEEN ? AND ? " +
                     "AND v.TrangThai IN ('CONHIEULUC', 'HETHAN')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(fromDate));
            stmt.setDate(2, Date.valueOf(toDate));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Get most popular movie (most tickets sold)
     */
    public Map<String, Object> getMostPopularMovie(LocalDate fromDate, LocalDate toDate) {
        String sql = "SELECT p.Ten, COUNT(v.idVeXemPhim) as ticketCount, SUM(sc.GiaVe) as revenue " +
                     "FROM VeXemPhim v " +
                     "JOIN SuatChieu sc ON v.SuatChieu_idSuatChieu = sc.idSuatChieu " +
                     "JOIN Phim p ON sc.Phim_idPhim = p.idPhim " +
                     "JOIN HoaDon h ON v.HoaDon_idHoaDon = h.idHoaDon " +
                     "WHERE DATE(h.NgayThanhToan) BETWEEN ? AND ? " +
                     "AND v.TrangThai IN ('CONHIEULUC', 'HETHAN') " +
                     "GROUP BY p.idPhim " +
                     "ORDER BY ticketCount DESC " +
                     "LIMIT 1";
        
        Map<String, Object> result = new HashMap<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(fromDate));
            stmt.setDate(2, Date.valueOf(toDate));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                result.put("movieName", rs.getString("Ten"));
                result.put("ticketCount", rs.getInt("ticketCount"));
                result.put("revenue", rs.getDouble("revenue"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * Get total customers
     */
    public int getTotalCustomers(LocalDate fromDate, LocalDate toDate) {
        String sql = "SELECT COUNT(DISTINCT h.KhachHang_idKhachHang) as total " +
                     "FROM HoaDon h " +
                     "WHERE DATE(h.NgayThanhToan) BETWEEN ? AND ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(fromDate));
            stmt.setDate(2, Date.valueOf(toDate));
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}

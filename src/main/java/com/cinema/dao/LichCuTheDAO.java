package com.cinema.dao;

import com.cinema.model.LichCuThe;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LichCuTheDAO {

    /**
     * Get all schedules with staff and shift details
     */
    public List<LichCuThe> getAllSchedules() {
        List<LichCuThe> schedules = new ArrayList<>();
        String sql = "SELECT l.*, n.HoTen, c.NoiDung " +
                     "FROM LichCuThe l " +
                     "JOIN NhanVien n ON l.NhanVien_idNhanVien = n.idNhanVien " +
                     "JOIN CaLamViec c ON l.CaLamViec_idCaLamViec = c.idCaLamViec " +
                     "ORDER BY l.NgayLamViec DESC, c.GioBatDau";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                LichCuThe lich = new LichCuThe();
                lich.setIdLichCuThe(rs.getInt("idLichCuThe"));
                lich.setNgayLamViec(rs.getDate("NgayLamViec").toLocalDate());
                lich.setCaLamViecId(rs.getInt("CaLamViec_idCaLamViec"));
                lich.setNhanVienId(rs.getString("NhanVien_idNhanVien"));
                lich.setNhanVienName(rs.getString("HoTen"));
                lich.setCaLamViecNoiDung(rs.getString("NoiDung"));
                schedules.add(lich);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return schedules;
    }

    /**
     * Add new schedule
     */
    public boolean addSchedule(LichCuThe schedule) {
        String sql = "INSERT INTO LichCuThe (NgayLamViec, CaLamViec_idCaLamViec, NhanVien_idNhanVien) " +
                     "VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(schedule.getNgayLamViec()));
            stmt.setInt(2, schedule.getCaLamViecId());
            stmt.setString(3, schedule.getNhanVienId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update schedule
     */
    public boolean updateSchedule(LichCuThe schedule) {
        String sql = "UPDATE LichCuThe SET NgayLamViec = ?, CaLamViec_idCaLamViec = ?, " +
                     "NhanVien_idNhanVien = ? WHERE idLichCuThe = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDate(1, Date.valueOf(schedule.getNgayLamViec()));
            stmt.setInt(2, schedule.getCaLamViecId());
            stmt.setString(3, schedule.getNhanVienId());
            stmt.setInt(4, schedule.getIdLichCuThe());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete schedule
     */
    public boolean deleteSchedule(int id) {
        String sql = "DELETE FROM LichCuThe WHERE idLichCuThe = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

package com.cinema.dao;

import com.cinema.model.CaLamViec;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CaLamViecDAO {

    public List<CaLamViec> getAllShifts() {
        List<CaLamViec> shifts = new ArrayList<>();
        String sql = "SELECT * FROM CaLamViec ORDER BY GioBatDau";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                CaLamViec ca = new CaLamViec();
                ca.setIdCaLamViec(rs.getInt("idCaLamViec"));
                ca.setNoiDung(rs.getString("NoiDung"));
                ca.setGioBatDau(rs.getTime("GioBatDau").toLocalTime());
                ca.setGioKetThuc(rs.getTime("GioKetThuc").toLocalTime());
                shifts.add(ca);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shifts;
    }

    public boolean addShift(CaLamViec shift) {
        String sql = "INSERT INTO CaLamViec (NoiDung, GioBatDau, GioKetThuc) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, shift.getNoiDung());
            stmt.setTime(2, Time.valueOf(shift.getGioBatDau()));
            stmt.setTime(3, Time.valueOf(shift.getGioKetThuc()));
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateShift(CaLamViec shift) {
        String sql = "UPDATE CaLamViec SET NoiDung = ?, GioBatDau = ?, GioKetThuc = ? WHERE idCaLamViec = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, shift.getNoiDung());
            stmt.setTime(2, Time.valueOf(shift.getGioBatDau()));
            stmt.setTime(3, Time.valueOf(shift.getGioKetThuc()));
            stmt.setInt(4, shift.getIdCaLamViec());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteShift(int id) {
        String sql = "DELETE FROM CaLamViec WHERE idCaLamViec = ?";
        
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

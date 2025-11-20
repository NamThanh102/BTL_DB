package com.cinema.dao;

import com.cinema.model.Ghe;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GheDAO {

    /**
     * Get all seats in a room
     */
    public List<Ghe> getSeatsByRoomId(int roomId) {
        List<Ghe> seats = new ArrayList<>();
        String sql = "SELECT * FROM Ghe WHERE PhongChieu_idPhongChieu = ? ORDER BY Hang, Cot";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Ghe ghe = new Ghe();
                ghe.setIdGhe(rs.getInt("idGhe"));
                ghe.setTrangThai(rs.getString("TrangThai"));
                ghe.setPhongChieuId(rs.getInt("PhongChieu_idPhongChieu"));
                ghe.setHang(rs.getString("Hang"));
                ghe.setCot(rs.getInt("Cot"));
                seats.add(ghe);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seats;
    }

    /**
     * Get seat by ID
     */
    public Ghe getSeatById(int id) {
        String sql = "SELECT * FROM Ghe WHERE idGhe = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Ghe ghe = new Ghe();
                ghe.setIdGhe(rs.getInt("idGhe"));
                ghe.setTrangThai(rs.getString("TrangThai"));
                ghe.setPhongChieuId(rs.getInt("PhongChieu_idPhongChieu"));
                ghe.setHang(rs.getString("Hang"));
                ghe.setCot(rs.getInt("Cot"));
                return ghe;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

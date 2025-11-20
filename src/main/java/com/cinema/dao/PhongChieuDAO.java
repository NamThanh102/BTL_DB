package com.cinema.dao;

import com.cinema.model.PhongChieu;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhongChieuDAO {
    
    public List<PhongChieu> getAllPhongChieu() {
        List<PhongChieu> phongChieus = new ArrayList<>();
        String query = "SELECT * FROM PhongChieu";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                PhongChieu pc = new PhongChieu(
                    rs.getInt("idPhongChieu"),
                    rs.getInt("SucChua"),
                    rs.getString("TrangThai")
                );
                phongChieus.add(pc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return phongChieus;
    }
    
    public List<PhongChieu> getAllRooms() {
        return getAllPhongChieu();
    }
    
    public PhongChieu getPhongChieuById(int id) {
        String query = "SELECT * FROM PhongChieu WHERE idPhongChieu = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new PhongChieu(
                    rs.getInt("idPhongChieu"),
                    rs.getInt("SucChua"),
                    rs.getString("TrangThai")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
}

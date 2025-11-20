package com.cinema.dao;

import com.cinema.model.Phim;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PhimDAO {

    /**
     * Get all movies
     */
    public List<Phim> getAllPhims() {
        List<Phim> phims = new ArrayList<>();
        String sql = "SELECT * FROM Phim ORDER BY NgayPhatHanh DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Phim phim = new Phim();
                phim.setIdPhim(rs.getInt("idPhim"));
                phim.setTen(rs.getString("Ten"));
                phim.setNgayPhatHanh(rs.getDate("NgayPhatHanh").toLocalDate());
                phim.setThoiLuong(rs.getFloat("ThoiLuong"));
                phim.setNgonNguChinh(rs.getString("NgonNguChinh"));
                phim.setNoiDung(rs.getString("NoiDung"));
                phim.setBanQuanLyId(rs.getString("BanQuanLy_idBanQuanLy"));
                phims.add(phim);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return phims;
    }

    /**
     * Get movie by ID
     */
    public Phim getPhimById(int id) {
        String sql = "SELECT * FROM Phim WHERE idPhim = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Phim phim = new Phim();
                phim.setIdPhim(rs.getInt("idPhim"));
                phim.setTen(rs.getString("Ten"));
                phim.setNgayPhatHanh(rs.getDate("NgayPhatHanh").toLocalDate());
                phim.setThoiLuong(rs.getFloat("ThoiLuong"));
                phim.setNgonNguChinh(rs.getString("NgonNguChinh"));
                phim.setNoiDung(rs.getString("NoiDung"));
                phim.setBanQuanLyId(rs.getString("BanQuanLy_idBanQuanLy"));
                return phim;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Add new movie
     */
    public boolean addPhim(Phim phim) {
        String sql = "INSERT INTO Phim (Ten, NgayPhatHanh, ThoiLuong, NgonNguChinh, NoiDung, BanQuanLy_idBanQuanLy) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, phim.getTen());
            stmt.setDate(2, Date.valueOf(phim.getNgayPhatHanh()));
            stmt.setFloat(3, phim.getThoiLuong());
            stmt.setString(4, phim.getNgonNguChinh());
            stmt.setString(5, phim.getNoiDung());
            stmt.setString(6, phim.getBanQuanLyId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update movie
     */
    public boolean updatePhim(Phim phim) {
        String sql = "UPDATE Phim SET Ten = ?, NgayPhatHanh = ?, ThoiLuong = ?, " +
                     "NgonNguChinh = ?, NoiDung = ? WHERE idPhim = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, phim.getTen());
            stmt.setDate(2, Date.valueOf(phim.getNgayPhatHanh()));
            stmt.setFloat(3, phim.getThoiLuong());
            stmt.setString(4, phim.getNgonNguChinh());
            stmt.setString(5, phim.getNoiDung());
            stmt.setInt(6, phim.getIdPhim());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Delete movie
     */
    public boolean deletePhim(int id) {
        String sql = "DELETE FROM Phim WHERE idPhim = ?";
        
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

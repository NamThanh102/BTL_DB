package com.cinema.dao;

import com.cinema.model.VeXemPhim;
import com.cinema.model.HoaDon;
import com.cinema.model.TicketInfo;
import com.cinema.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VeDAO {

    /**
     * Create invoice for customer
     */
    public int createHoaDon(String khachHangId, int phuongThucThanhToanId) {
        String sql = "INSERT INTO HoaDon (NgayThanhToan, PhuongThucThanhToan_idPhuongThucThanhToan, KhachHang_idKhachHang) " +
                     "VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, phuongThucThanhToanId);
            stmt.setString(3, khachHangId);
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Create ticket
     */
    public boolean createVe(int hoaDonId, int suatChieuId, int gheId) {
        // Check if seat is already booked for this showtime
        if (isSeatBooked(suatChieuId, gheId)) {
            return false;
        }
        
        String sql = "INSERT INTO VeXemPhim (TrangThai, SuatChieu_idSuatChieu, HoaDon_idHoaDon, Ghe_idGhe) " +
                     "VALUES ('CHUATHANHTOAN', ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, suatChieuId);
            stmt.setInt(2, hoaDonId);
            stmt.setInt(3, gheId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Check if seat is already booked for a showtime
     */
    public boolean isSeatBooked(int suatChieuId, int gheId) {
        String sql = "SELECT COUNT(*) FROM VeXemPhim WHERE SuatChieu_idSuatChieu = ? AND Ghe_idGhe = ? " +
                     "AND TrangThai IN ('CONHIEULUC', 'CHUATHANHTOAN')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, suatChieuId);
            stmt.setInt(2, gheId);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get tickets by customer ID
     */
    public List<VeXemPhim> getTicketsByCustomerId(String khachHangId) {
        List<VeXemPhim> tickets = new ArrayList<>();
        String sql = "SELECT v.* FROM VeXemPhim v " +
                     "JOIN HoaDon h ON v.HoaDon_idHoaDon = h.idHoaDon " +
                     "WHERE h.KhachHang_idKhachHang = ? " +
                     "ORDER BY v.idVeXemPhim DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, khachHangId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                VeXemPhim ve = new VeXemPhim();
                ve.setIdVeXemPhim(rs.getInt("idVeXemPhim"));
                ve.setTrangThai(rs.getString("TrangThai"));
                ve.setSuatChieuId(rs.getInt("SuatChieu_idSuatChieu"));
                ve.setHoaDonId(rs.getInt("HoaDon_idHoaDon"));
                ve.setGheId(rs.getInt("Ghe_idGhe"));
                tickets.add(ve);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tickets;
    }

    /**
     * Get invoice by ID
     */
    public HoaDon getHoaDonById(int id) {
        String sql = "SELECT * FROM HoaDon WHERE idHoaDon = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setIdHoaDon(rs.getInt("idHoaDon"));
                hd.setNgayThanhToan(rs.getTimestamp("NgayThanhToan").toLocalDateTime());
                hd.setPhuongThucThanhToanId(rs.getInt("PhuongThucThanhToan_idPhuongThucThanhToan"));
                hd.setKhachHangId(rs.getString("KhachHang_idKhachHang"));
                return hd;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get total price for invoice
     */
    public int getTotalPriceForInvoice(int hoaDonId) {
        String sql = "SELECT SUM(sc.GiaVe) as total FROM VeXemPhim v " +
                     "JOIN SuatChieu sc ON v.SuatChieu_idSuatChieu = sc.idSuatChieu " +
                     "WHERE v.HoaDon_idHoaDon = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hoaDonId);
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
     * Get detailed ticket information for staff to display
     */
    public List<TicketInfo> getDetailedTicketsByCustomerId(String khachHangId) {
        List<TicketInfo> tickets = new ArrayList<>();
        
        // Debug: First check if customer has any invoices
        String debugSql = "SELECT COUNT(*) as count FROM HoaDon WHERE KhachHang_idKhachHang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(debugSql)) {
            stmt.setString(1, khachHangId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("DEBUG: Customer " + khachHangId + " has " + rs.getInt("count") + " invoices");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        String sql = "SELECT v.idVeXemPhim, hd.idHoaDon, p.Ten, pc.idPhongChieu, sc.ThoiGianBatDau, " +
                     "CONCAT(g.Hang, g.Cot) AS SeatName, sc.GiaVe, v.TrangThai, hd.NgayThanhToan " +
                     "FROM VeXemPhim v " +
                     "JOIN HoaDon hd ON v.HoaDon_idHoaDon = hd.idHoaDon " +
                     "JOIN SuatChieu sc ON v.SuatChieu_idSuatChieu = sc.idSuatChieu " +
                     "JOIN Phim p ON sc.Phim_idPhim = p.idPhim " +
                     "JOIN PhongChieu pc ON sc.PhongChieu_idPhongChieu = pc.idPhongChieu " +
                     "JOIN Ghe g ON v.Ghe_idGhe = g.idGhe " +
                     "WHERE hd.KhachHang_idKhachHang = ? " +
                     "ORDER BY hd.NgayThanhToan DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, khachHangId);
            System.out.println("DEBUG: Executing query for customer: " + khachHangId);
            ResultSet rs = stmt.executeQuery();
            
            int count = 0;
            while (rs.next()) {
                count++;
                TicketInfo ticket = new TicketInfo();
                ticket.setTicketId(rs.getInt("idVeXemPhim"));
                ticket.setInvoiceId(rs.getInt("idHoaDon"));
                ticket.setMovieName(rs.getString("Ten"));
                ticket.setRoomName("Phòng " + rs.getInt("idPhongChieu"));
                ticket.setShowtime(rs.getTimestamp("ThoiGianBatDau").toLocalDateTime());
                ticket.setSeatName(rs.getString("SeatName"));
                ticket.setPrice(rs.getDouble("GiaVe"));
                ticket.setStatus(rs.getString("TrangThai"));
                
                Timestamp purchaseDate = rs.getTimestamp("NgayThanhToan");
                if (purchaseDate != null) {
                    ticket.setPurchaseDate(purchaseDate.toLocalDateTime());
                }
                
                tickets.add(ticket);
            }
            System.out.println("DEBUG: Found " + count + " tickets for customer " + khachHangId);
        } catch (SQLException e) {
            System.err.println("ERROR in getDetailedTicketsByCustomerId: " + e.getMessage());
            e.printStackTrace();
        }
        return tickets;
    }
    
    /**
     * Update ticket status (e.g., from CHUATHANHTOAN to CONHIEULUC)
     */
    public boolean updateTicketStatus(int ticketId, String newStatus) {
        String sql = "UPDATE VeXemPhim SET TrangThai = ? WHERE idVeXemPhim = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, newStatus);
            stmt.setInt(2, ticketId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Delete ticket by ID
     */
    public boolean deleteTicket(int ticketId) {
        String sql = "DELETE FROM VeXemPhim WHERE idVeXemPhim = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ticketId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get ticket by ID
     */
    public VeXemPhim getTicketById(int ticketId) {
        String sql = "SELECT * FROM VeXemPhim WHERE idVeXemPhim = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ticketId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                VeXemPhim ve = new VeXemPhim();
                ve.setIdVeXemPhim(rs.getInt("idVeXemPhim"));
                ve.setTrangThai(rs.getString("TrangThai"));
                ve.setSuatChieuId(rs.getInt("SuatChieu_idSuatChieu"));
                ve.setHoaDonId(rs.getInt("HoaDon_idHoaDon"));
                ve.setGheId(rs.getInt("Ghe_idGhe"));
                return ve;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

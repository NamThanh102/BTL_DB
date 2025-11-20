package com.cinema.model;

import java.time.LocalDateTime;

public class HoaDon {
    private int idHoaDon;
    private LocalDateTime ngayThanhToan;
    private int phuongThucThanhToanId;
    private String khachHangId;

    public HoaDon() {}

    public HoaDon(int idHoaDon, LocalDateTime ngayThanhToan, int phuongThucThanhToanId, String khachHangId) {
        this.idHoaDon = idHoaDon;
        this.ngayThanhToan = ngayThanhToan;
        this.phuongThucThanhToanId = phuongThucThanhToanId;
        this.khachHangId = khachHangId;
    }

    // Getters and Setters
    public int getIdHoaDon() {
        return idHoaDon;
    }

    public void setIdHoaDon(int idHoaDon) {
        this.idHoaDon = idHoaDon;
    }

    public LocalDateTime getNgayThanhToan() {
        return ngayThanhToan;
    }

    public void setNgayThanhToan(LocalDateTime ngayThanhToan) {
        this.ngayThanhToan = ngayThanhToan;
    }

    public int getPhuongThucThanhToanId() {
        return phuongThucThanhToanId;
    }

    public void setPhuongThucThanhToanId(int phuongThucThanhToanId) {
        this.phuongThucThanhToanId = phuongThucThanhToanId;
    }

    public String getKhachHangId() {
        return khachHangId;
    }

    public void setKhachHangId(String khachHangId) {
        this.khachHangId = khachHangId;
    }
}

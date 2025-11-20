package com.cinema.model;

import java.time.LocalDate;

public class Phim {
    private int idPhim;
    private String ten;
    private LocalDate ngayPhatHanh;
    private float thoiLuong;
    private String ngonNguChinh;
    private String noiDung;
    private String banQuanLyId;

    public Phim() {}

    public Phim(int idPhim, String ten, LocalDate ngayPhatHanh, float thoiLuong,
                String ngonNguChinh, String noiDung, String banQuanLyId) {
        this.idPhim = idPhim;
        this.ten = ten;
        this.ngayPhatHanh = ngayPhatHanh;
        this.thoiLuong = thoiLuong;
        this.ngonNguChinh = ngonNguChinh;
        this.noiDung = noiDung;
        this.banQuanLyId = banQuanLyId;
    }

    // Getters and Setters
    public int getIdPhim() {
        return idPhim;
    }

    public void setIdPhim(int idPhim) {
        this.idPhim = idPhim;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public LocalDate getNgayPhatHanh() {
        return ngayPhatHanh;
    }

    public void setNgayPhatHanh(LocalDate ngayPhatHanh) {
        this.ngayPhatHanh = ngayPhatHanh;
    }

    public float getThoiLuong() {
        return thoiLuong;
    }

    public void setThoiLuong(float thoiLuong) {
        this.thoiLuong = thoiLuong;
    }

    public String getNgonNguChinh() {
        return ngonNguChinh;
    }

    public void setNgonNguChinh(String ngonNguChinh) {
        this.ngonNguChinh = ngonNguChinh;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String getBanQuanLyId() {
        return banQuanLyId;
    }

    public void setBanQuanLyId(String banQuanLyId) {
        this.banQuanLyId = banQuanLyId;
    }
    
    @Override
    public String toString() {
        return ten + " (" + thoiLuong + " phút)";
    }
}

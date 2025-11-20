package com.cinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SuatChieu {
    private int idSuatChieu;
    private int giaVe;
    private LocalDateTime thoiGianBatDau;
    private LocalDateTime thoiGianKetThuc;
    private int phongChieuId;
    private int phimId;
    private String banQuanLyId;

    public SuatChieu() {}

    public SuatChieu(int idSuatChieu, int giaVe, LocalDateTime thoiGianBatDau,
                     LocalDateTime thoiGianKetThuc, int phongChieuId, int phimId, String banQuanLyId) {
        this.idSuatChieu = idSuatChieu;
        this.giaVe = giaVe;
        this.thoiGianBatDau = thoiGianBatDau;
        this.thoiGianKetThuc = thoiGianKetThuc;
        this.phongChieuId = phongChieuId;
        this.phimId = phimId;
        this.banQuanLyId = banQuanLyId;
    }

    // Getters and Setters
    public int getIdSuatChieu() {
        return idSuatChieu;
    }

    public void setIdSuatChieu(int idSuatChieu) {
        this.idSuatChieu = idSuatChieu;
    }

    public int getGiaVe() {
        return giaVe;
    }

    public void setGiaVe(int giaVe) {
        this.giaVe = giaVe;
    }

    public LocalDateTime getThoiGianBatDau() {
        return thoiGianBatDau;
    }

    public void setThoiGianBatDau(LocalDateTime thoiGianBatDau) {
        this.thoiGianBatDau = thoiGianBatDau;
    }

    public LocalDateTime getThoiGianKetThuc() {
        return thoiGianKetThuc;
    }

    public void setThoiGianKetThuc(LocalDateTime thoiGianKetThuc) {
        this.thoiGianKetThuc = thoiGianKetThuc;
    }

    public int getPhongChieuId() {
        return phongChieuId;
    }

    public void setPhongChieuId(int phongChieuId) {
        this.phongChieuId = phongChieuId;
    }

    public int getPhimId() {
        return phimId;
    }

    public void setPhimId(int phimId) {
        this.phimId = phimId;
    }

    public String getBanQuanLyId() {
        return banQuanLyId;
    }

    public void setBanQuanLyId(String banQuanLyId) {
        this.banQuanLyId = banQuanLyId;
    }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return "Phòng " + phongChieuId + " - " + thoiGianBatDau.format(formatter) + 
               " (" + String.format("%,d", giaVe) + " VNĐ)";
    }
}

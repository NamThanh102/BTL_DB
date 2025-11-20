package com.cinema.model;

import java.time.LocalDate;

public class NhanVien {
    private String idNhanVien;
    private String taiKhoan;
    private String matKhau;
    private String hoTen;
    private String sdt;
    private String email;
    private LocalDate ngayBatDau;
    private String vaiTro;
    private String trangThai;
    private String banQuanLyId;

    public NhanVien() {
        this.vaiTro = "NHANVIEN";
        this.trangThai = "DANGLAM";
    }

    public NhanVien(String idNhanVien, String taiKhoan, String matKhau, String hoTen,
                    String sdt, String email, LocalDate ngayBatDau, String trangThai, String banQuanLyId) {
        this.idNhanVien = idNhanVien;
        this.taiKhoan = taiKhoan;
        this.matKhau = matKhau;
        this.hoTen = hoTen;
        this.sdt = sdt;
        this.email = email;
        this.ngayBatDau = ngayBatDau;
        this.vaiTro = "NHANVIEN";
        this.trangThai = trangThai;
        this.banQuanLyId = banQuanLyId;
    }

    // Getters and Setters
    public String getIdNhanVien() {
        return idNhanVien;
    }

    public void setIdNhanVien(String idNhanVien) {
        this.idNhanVien = idNhanVien;
    }

    public String getTaiKhoan() {
        return taiKhoan;
    }

    public void setTaiKhoan(String taiKhoan) {
        this.taiKhoan = taiKhoan;
    }

    public String getMatKhau() {
        return matKhau;
    }

    public void setMatKhau(String matKhau) {
        this.matKhau = matKhau;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getNgayBatDau() {
        return ngayBatDau;
    }

    public void setNgayBatDau(LocalDate ngayBatDau) {
        this.ngayBatDau = ngayBatDau;
    }

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getBanQuanLyId() {
        return banQuanLyId;
    }

    public void setBanQuanLyId(String banQuanLyId) {
        this.banQuanLyId = banQuanLyId;
    }
    
    @Override
    public String toString() {
        return hoTen + " (" + idNhanVien + ")";
    }
}

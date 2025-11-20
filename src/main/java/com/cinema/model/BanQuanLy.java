package com.cinema.model;

import java.time.LocalDate;

public class BanQuanLy {
    private String idBanQuanLy;
    private String taiKhoan;
    private String matKhau;
    private String hoTen;
    private LocalDate ngaySinh;
    private String sdt;
    private String email;
    private String vaiTro;

    public BanQuanLy() {
        this.vaiTro = "QUANLY";
    }

    public BanQuanLy(String idBanQuanLy, String taiKhoan, String matKhau, String hoTen,
                     LocalDate ngaySinh, String sdt, String email) {
        this.idBanQuanLy = idBanQuanLy;
        this.taiKhoan = taiKhoan;
        this.matKhau = matKhau;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.sdt = sdt;
        this.email = email;
        this.vaiTro = "QUANLY";
    }

    // Getters and Setters
    public String getIdBanQuanLy() {
        return idBanQuanLy;
    }

    public void setIdBanQuanLy(String idBanQuanLy) {
        this.idBanQuanLy = idBanQuanLy;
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

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(LocalDate ngaySinh) {
        this.ngaySinh = ngaySinh;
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

    public String getVaiTro() {
        return vaiTro;
    }

    public void setVaiTro(String vaiTro) {
        this.vaiTro = vaiTro;
    }
}

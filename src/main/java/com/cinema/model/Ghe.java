package com.cinema.model;

public class Ghe {
    private int idGhe;
    private String trangThai;
    private int phongChieuId;
    private String hang;
    private int cot;

    public Ghe() {
        this.trangThai = "TOT";
    }

    public Ghe(int idGhe, String trangThai, int phongChieuId, String hang, int cot) {
        this.idGhe = idGhe;
        this.trangThai = trangThai;
        this.phongChieuId = phongChieuId;
        this.hang = hang;
        this.cot = cot;
    }

    // Getters and Setters
    public int getIdGhe() {
        return idGhe;
    }

    public void setIdGhe(int idGhe) {
        this.idGhe = idGhe;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public int getPhongChieuId() {
        return phongChieuId;
    }

    public void setPhongChieuId(int phongChieuId) {
        this.phongChieuId = phongChieuId;
    }

    public String getHang() {
        return hang;
    }

    public void setHang(String hang) {
        this.hang = hang;
    }

    public int getCot() {
        return cot;
    }

    public void setCot(int cot) {
        this.cot = cot;
    }
    
    @Override
    public String toString() {
        return hang + cot;
    }
}

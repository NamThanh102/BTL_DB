package com.cinema.model;

public class PhongChieu {
    private int idPhongChieu;
    private int sucChua;
    private String trangThai;

    public PhongChieu() {
        this.trangThai = "DANGHOATDONG";
    }

    public PhongChieu(int idPhongChieu, int sucChua, String trangThai) {
        this.idPhongChieu = idPhongChieu;
        this.sucChua = sucChua;
        this.trangThai = trangThai;
    }

    // Getters and Setters
    public int getIdPhongChieu() {
        return idPhongChieu;
    }

    public void setIdPhongChieu(int idPhongChieu) {
        this.idPhongChieu = idPhongChieu;
    }

    public int getSucChua() {
        return sucChua;
    }

    public void setSucChua(int sucChua) {
        this.sucChua = sucChua;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
    
    @Override
    public String toString() {
        return "Phòng " + idPhongChieu + " (Sức chứa: " + sucChua + ")";
    }
}

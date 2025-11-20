package com.cinema.model;

public class VeXemPhim {
    private int idVeXemPhim;
    private String trangThai;
    private int suatChieuId;
    private int hoaDonId;
    private int gheId;

    public VeXemPhim() {
        this.trangThai = "CHUATHANHTOAN";
    }

    public VeXemPhim(int idVeXemPhim, String trangThai, int suatChieuId, int hoaDonId, int gheId) {
        this.idVeXemPhim = idVeXemPhim;
        this.trangThai = trangThai;
        this.suatChieuId = suatChieuId;
        this.hoaDonId = hoaDonId;
        this.gheId = gheId;
    }

    // Getters and Setters
    public int getIdVeXemPhim() {
        return idVeXemPhim;
    }

    public void setIdVeXemPhim(int idVeXemPhim) {
        this.idVeXemPhim = idVeXemPhim;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public int getSuatChieuId() {
        return suatChieuId;
    }

    public void setSuatChieuId(int suatChieuId) {
        this.suatChieuId = suatChieuId;
    }

    public int getHoaDonId() {
        return hoaDonId;
    }

    public void setHoaDonId(int hoaDonId) {
        this.hoaDonId = hoaDonId;
    }

    public int getGheId() {
        return gheId;
    }

    public void setGheId(int gheId) {
        this.gheId = gheId;
    }
}

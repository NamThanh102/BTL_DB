package com.cinema.model;

public class PhuongThucThanhToan {
    private int idPhuongThucThanhToan;
    private String noiDung;

    public PhuongThucThanhToan() {}

    public PhuongThucThanhToan(int idPhuongThucThanhToan, String noiDung) {
        this.idPhuongThucThanhToan = idPhuongThucThanhToan;
        this.noiDung = noiDung;
    }

    public int getIdPhuongThucThanhToan() {
        return idPhuongThucThanhToan;
    }

    public void setIdPhuongThucThanhToan(int idPhuongThucThanhToan) {
        this.idPhuongThucThanhToan = idPhuongThucThanhToan;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    @Override
    public String toString() {
        return noiDung;
    }
}

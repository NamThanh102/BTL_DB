package com.cinema.model;

import java.time.LocalDate;

public class LichCuThe {
    private int idLichCuThe;
    private LocalDate ngayLamViec;
    private int caLamViecId;
    private String nhanVienId;
    
    // Additional fields for display
    private String nhanVienName;
    private String caLamViecNoiDung;

    public LichCuThe() {}

    public LichCuThe(int idLichCuThe, LocalDate ngayLamViec, int caLamViecId, String nhanVienId) {
        this.idLichCuThe = idLichCuThe;
        this.ngayLamViec = ngayLamViec;
        this.caLamViecId = caLamViecId;
        this.nhanVienId = nhanVienId;
    }

    // Getters and Setters
    public int getIdLichCuThe() {
        return idLichCuThe;
    }

    public void setIdLichCuThe(int idLichCuThe) {
        this.idLichCuThe = idLichCuThe;
    }

    public LocalDate getNgayLamViec() {
        return ngayLamViec;
    }

    public void setNgayLamViec(LocalDate ngayLamViec) {
        this.ngayLamViec = ngayLamViec;
    }

    public int getCaLamViecId() {
        return caLamViecId;
    }

    public void setCaLamViecId(int caLamViecId) {
        this.caLamViecId = caLamViecId;
    }

    public String getNhanVienId() {
        return nhanVienId;
    }

    public void setNhanVienId(String nhanVienId) {
        this.nhanVienId = nhanVienId;
    }

    public String getNhanVienName() {
        return nhanVienName;
    }

    public void setNhanVienName(String nhanVienName) {
        this.nhanVienName = nhanVienName;
    }

    public String getCaLamViecNoiDung() {
        return caLamViecNoiDung;
    }

    public void setCaLamViecNoiDung(String caLamViecNoiDung) {
        this.caLamViecNoiDung = caLamViecNoiDung;
    }
}

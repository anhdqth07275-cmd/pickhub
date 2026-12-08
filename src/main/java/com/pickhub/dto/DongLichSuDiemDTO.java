package com.pickhub.dto;

/** 1 dong sao ke diem. */
public class DongLichSuDiemDTO {

    private String ngay;
    private String loai;
    private int soDiem;
    private int diemSau;
    private String ghiChu;

    public DongLichSuDiemDTO() {
    }

    public String getNgay() {
        return ngay;
    }

    public void setNgay(String ngay) {
        this.ngay = ngay;
    }

    public String getLoai() {
        return loai;
    }

    public void setLoai(String loai) {
        this.loai = loai;
    }

    public int getSoDiem() {
        return soDiem;
    }

    public void setSoDiem(int soDiem) {
        this.soDiem = soDiem;
    }

    public int getDiemSau() {
        return diemSau;
    }

    public void setDiemSau(int diemSau) {
        this.diemSau = diemSau;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}

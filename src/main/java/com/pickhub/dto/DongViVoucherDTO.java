package com.pickhub.dto;

/** 1 voucher trong vi cua khach. */
public class DongViVoucherDTO {

    private String ma;
    private String ten;
    private String trangThai;
    private String ngayDoi;
    private int diem;

    public DongViVoucherDTO() {
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getNgayDoi() {
        return ngayDoi;
    }

    public void setNgayDoi(String ngayDoi) {
        this.ngayDoi = ngayDoi;
    }

    public int getDiem() {
        return diem;
    }

    public void setDiem(int diem) {
        this.diem = diem;
    }
}

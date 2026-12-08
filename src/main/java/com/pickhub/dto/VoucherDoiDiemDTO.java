package com.pickhub.dto;

import java.math.BigDecimal;

/** Voucher co the doi bang diem (popup Doi diem tren POS). */
public class VoucherDoiDiemDTO {

    private Long maPhieu;
    private String ma;
    private String ten;
    private String moTaGiam;
    private int diemCan;
    private boolean duDiem;
    private String hanDung;
    private BigDecimal donToiThieu;

    public VoucherDoiDiemDTO() {
    }

    public Long getMaPhieu() {
        return maPhieu;
    }

    public void setMaPhieu(Long maPhieu) {
        this.maPhieu = maPhieu;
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

    public String getMoTaGiam() {
        return moTaGiam;
    }

    public void setMoTaGiam(String moTaGiam) {
        this.moTaGiam = moTaGiam;
    }

    public int getDiemCan() {
        return diemCan;
    }

    public void setDiemCan(int diemCan) {
        this.diemCan = diemCan;
    }

    public boolean getDuDiem() {
        return duDiem;
    }

    public void setDuDiem(boolean duDiem) {
        this.duDiem = duDiem;
    }

    public String getHanDung() {
        return hanDung;
    }

    public void setHanDung(String hanDung) {
        this.hanDung = hanDung;
    }

    public BigDecimal getDonToiThieu() {
        return donToiThieu;
    }

    public void setDonToiThieu(BigDecimal donToiThieu) {
        this.donToiThieu = donToiThieu;
    }
}

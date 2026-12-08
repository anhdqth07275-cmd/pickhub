package com.pickhub.dto;

import java.math.BigDecimal;

/** 1 dong lich su thang hang. */
public class DongLichSuHangDTO {

    private String ngay;
    private String tuHang;
    private String denHang;
    private BigDecimal tongChiTieu;

    public DongLichSuHangDTO() {
    }

    public String getNgay() {
        return ngay;
    }

    public void setNgay(String ngay) {
        this.ngay = ngay;
    }

    public String getTuHang() {
        return tuHang;
    }

    public void setTuHang(String tuHang) {
        this.tuHang = tuHang;
    }

    public String getDenHang() {
        return denHang;
    }

    public void setDenHang(String denHang) {
        this.denHang = denHang;
    }

    public BigDecimal getTongChiTieu() {
        return tongChiTieu;
    }

    public void setTongChiTieu(BigDecimal tongChiTieu) {
        this.tongChiTieu = tongChiTieu;
    }
}

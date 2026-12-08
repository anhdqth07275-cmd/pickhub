package com.pickhub.dto;

import java.math.BigDecimal;

/** Thanh tien trinh len hang tiep theo. */
public class TienDoHangDTO {

    private String hang;
    private String tenHang;
    private BigDecimal tyLe;
    private String hangKe;
    private String tenHangKe;
    private BigDecimal canThem;
    private int phanTram;
    private boolean daToiDa;

    public TienDoHangDTO() {
    }

    public String getHang() {
        return hang;
    }

    public void setHang(String hang) {
        this.hang = hang;
    }

    public String getTenHang() {
        return tenHang;
    }

    public void setTenHang(String tenHang) {
        this.tenHang = tenHang;
    }

    public BigDecimal getTyLe() {
        return tyLe;
    }

    public void setTyLe(BigDecimal tyLe) {
        this.tyLe = tyLe;
    }

    public String getHangKe() {
        return hangKe;
    }

    public void setHangKe(String hangKe) {
        this.hangKe = hangKe;
    }

    public String getTenHangKe() {
        return tenHangKe;
    }

    public void setTenHangKe(String tenHangKe) {
        this.tenHangKe = tenHangKe;
    }

    public BigDecimal getCanThem() {
        return canThem;
    }

    public void setCanThem(BigDecimal canThem) {
        this.canThem = canThem;
    }

    public int getPhanTram() {
        return phanTram;
    }

    public void setPhanTram(int phanTram) {
        this.phanTram = phanTram;
    }

    public boolean getDaToiDa() {
        return daToiDa;
    }

    public void setDaToiDa(boolean daToiDa) {
        this.daToiDa = daToiDa;
    }
}

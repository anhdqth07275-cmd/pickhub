package com.pickhub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Cau hinh 1 hang thanh vien: moc chi tieu toi thieu + % tich diem (admin sua duoc). */
@Entity
@Table(name = "CauHinhHangThanhVien")
public class CauHinhHang {

    @Id
    private String hang;

    private String tenHang;

    private BigDecimal tongChiTieuTu;

    private BigDecimal tyLeTichDiem;

    private Integer thuTu;

    // ===== getter / setter viet tuong minh (khong dung Lombok) =====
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

    public BigDecimal getTongChiTieuTu() {
        return tongChiTieuTu;
    }

    public void setTongChiTieuTu(BigDecimal tongChiTieuTu) {
        this.tongChiTieuTu = tongChiTieuTu;
    }

    public BigDecimal getTyLeTichDiem() {
        return tyLeTichDiem;
    }

    public void setTyLeTichDiem(BigDecimal tyLeTichDiem) {
        this.tyLeTichDiem = tyLeTichDiem;
    }

    public Integer getThuTu() {
        return thuTu;
    }

    public void setThuTu(Integer thuTu) {
        this.thuTu = thuTu;
    }
}

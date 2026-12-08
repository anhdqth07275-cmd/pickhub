package com.pickhub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Lich su thang hang cua khach. */
@Entity
@Table(name = "LichSuHang")
public class LichSuHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maLichSuHang;

    private Long maKhachHang;

    private String tuHang;

    private String denHang;

    private BigDecimal tongChiTieuLucDo;

    private Long maHoaDon;

    private LocalDateTime ngayTao;

    // ===== getter / setter viet tuong minh (khong dung Lombok) =====
    public Long getMaLichSuHang() {
        return maLichSuHang;
    }

    public void setMaLichSuHang(Long maLichSuHang) {
        this.maLichSuHang = maLichSuHang;
    }

    public Long getMaKhachHang() {
        return maKhachHang;
    }

    public void setMaKhachHang(Long maKhachHang) {
        this.maKhachHang = maKhachHang;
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

    public BigDecimal getTongChiTieuLucDo() {
        return tongChiTieuLucDo;
    }

    public void setTongChiTieuLucDo(BigDecimal tongChiTieuLucDo) {
        this.tongChiTieuLucDo = tongChiTieuLucDo;
    }

    public Long getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(Long maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}

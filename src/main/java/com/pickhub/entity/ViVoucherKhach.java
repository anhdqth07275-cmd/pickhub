package com.pickhub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Vi voucher cua khach: voucher da doi bang diem (CHUA_DUNG / DA_DUNG). */
@Entity
@Table(name = "ViVoucherKhach")
public class ViVoucherKhach extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maViVoucher;

    private Long maKhachHang;

    @ManyToOne
    @JoinColumn(name = "maPhieuGiamGia")
    private PhieuGiamGia phieuGiamGia;

    private Integer diemDaDung;

    private String trangThai;

    private LocalDateTime ngayDoi;

    private LocalDateTime ngaySuDung;

    private Long maHoaDon;

    // ===== getter / setter viet tuong minh (khong dung Lombok) =====
    public Long getMaViVoucher() {
        return maViVoucher;
    }

    public void setMaViVoucher(Long maViVoucher) {
        this.maViVoucher = maViVoucher;
    }

    public Long getMaKhachHang() {
        return maKhachHang;
    }

    public void setMaKhachHang(Long maKhachHang) {
        this.maKhachHang = maKhachHang;
    }

    public PhieuGiamGia getPhieuGiamGia() {
        return phieuGiamGia;
    }

    public void setPhieuGiamGia(PhieuGiamGia phieuGiamGia) {
        this.phieuGiamGia = phieuGiamGia;
    }

    public Integer getDiemDaDung() {
        return diemDaDung;
    }

    public void setDiemDaDung(Integer diemDaDung) {
        this.diemDaDung = diemDaDung;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayDoi() {
        return ngayDoi;
    }

    public void setNgayDoi(LocalDateTime ngayDoi) {
        this.ngayDoi = ngayDoi;
    }

    public LocalDateTime getNgaySuDung() {
        return ngaySuDung;
    }

    public void setNgaySuDung(LocalDateTime ngaySuDung) {
        this.ngaySuDung = ngaySuDung;
    }

    public Long getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(Long maHoaDon) {
        this.maHoaDon = maHoaDon;
    }
}

package com.pickhub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Moi lan cong / tru diem cua khach (POINT_EARN, POINT_REDEEM_ORDER, POINT_EXCHANGE_VOUCHER). */
@Entity
@Table(name = "LichSuDiem")
public class LichSuDiem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maLichSuDiem;

    private Long maKhachHang;

    private String loai;

    private Integer soDiem;

    private Integer diemSauGiaoDich;

    private Long maHoaDon;

    private Long maPhieuGiamGia;

    private String ghiChu;

    private LocalDateTime ngayTao;

    // ===== getter / setter viet tuong minh (khong dung Lombok) =====
    public Long getMaLichSuDiem() {
        return maLichSuDiem;
    }

    public void setMaLichSuDiem(Long maLichSuDiem) {
        this.maLichSuDiem = maLichSuDiem;
    }

    public Long getMaKhachHang() {
        return maKhachHang;
    }

    public void setMaKhachHang(Long maKhachHang) {
        this.maKhachHang = maKhachHang;
    }

    public String getLoai() {
        return loai;
    }

    public void setLoai(String loai) {
        this.loai = loai;
    }

    public Integer getSoDiem() {
        return soDiem;
    }

    public void setSoDiem(Integer soDiem) {
        this.soDiem = soDiem;
    }

    public Integer getDiemSauGiaoDich() {
        return diemSauGiaoDich;
    }

    public void setDiemSauGiaoDich(Integer diemSauGiaoDich) {
        this.diemSauGiaoDich = diemSauGiaoDich;
    }

    public Long getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(Long maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public Long getMaPhieuGiamGia() {
        return maPhieuGiamGia;
    }

    public void setMaPhieuGiamGia(Long maPhieuGiamGia) {
        this.maPhieuGiamGia = maPhieuGiamGia;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }
}

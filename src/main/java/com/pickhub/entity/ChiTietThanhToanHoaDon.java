package com.pickhub.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * 1 dong thanh toan cua hoa don tai quay (them bang sql/03_Migration_ThanhToanChiaDoi.sql).
 * Hoa don tra chia doi (vd 500k tien mat + 1tr chuyen khoan) thi co nhieu dong, moi hinh thuc 1 dong.
 */
@Entity
@Table(name = "ChiTietThanhToanHoaDon")
public class ChiTietThanhToanHoaDon extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maChiTietThanhToan;

    private Long maHoaDon;

    private String phuongThuc;          // TIEN_MAT | CHUYEN_KHOAN | THE

    private BigDecimal soTien;          // so tien TINH VAO hoa don (tien mat: da tru tien thua)

    private BigDecimal tienKhachDua;    // chi co voi TIEN_MAT: khach dua thuc te

    private String maThamChieu;         // ma giao dich / 4 so cuoi the, co the null

    // ===== getter / setter viet tuong minh (khong dung Lombok) =====
    public Long getMaChiTietThanhToan() {
        return maChiTietThanhToan;
    }

    public void setMaChiTietThanhToan(Long maChiTietThanhToan) {
        this.maChiTietThanhToan = maChiTietThanhToan;
    }

    public Long getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(Long maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public void setPhuongThuc(String phuongThuc) {
        this.phuongThuc = phuongThuc;
    }

    public BigDecimal getSoTien() {
        return soTien;
    }

    public void setSoTien(BigDecimal soTien) {
        this.soTien = soTien;
    }

    public BigDecimal getTienKhachDua() {
        return tienKhachDua;
    }

    public void setTienKhachDua(BigDecimal tienKhachDua) {
        this.tienKhachDua = tienKhachDua;
    }

    public String getMaThamChieu() {
        return maThamChieu;
    }

    public void setMaThamChieu(String maThamChieu) {
        this.maThamChieu = maThamChieu;
    }
}

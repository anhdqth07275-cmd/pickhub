package com.pickhub.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// note code nhu nay nhe ban: KHONG ke thua BaseEntity vi bang chi co ngayTao, khong co ngayCapNhat (giong LichSuTrangThaiHoaDon)
@Entity
@Table(name = "PhieuThuChi")
public class PhieuThuChi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maPhieuThuChi;
    private Long maCaBanHang;
    private String loai;            // THU | CHI
    private BigDecimal soTien;
    private String lyDo;
    private Long maNguoiTao;
    private String phuongThuc = "TIEN_MAT";   // TIEN_MAT | CHUYEN_KHOAN | THE (phieu cu / POS mac dinh tien mat)
    private LocalDateTime ngayTao;

    @PrePersist
    protected void truocKhiThem() {
        if (ngayTao == null) {
            ngayTao = LocalDateTime.now();
        }
    }

    public Long getMaPhieuThuChi() { return maPhieuThuChi; }
    public void setMaPhieuThuChi(Long maPhieuThuChi) { this.maPhieuThuChi = maPhieuThuChi; }
    public Long getMaCaBanHang() { return maCaBanHang; }
    public void setMaCaBanHang(Long maCaBanHang) { this.maCaBanHang = maCaBanHang; }
    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }
    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }
    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
    public String getPhuongThuc() { return phuongThuc; }
    public void setPhuongThuc(String phuongThuc) { this.phuongThuc = phuongThuc; }
    public Long getMaNguoiTao() { return maNguoiTao; }
    public void setMaNguoiTao(Long maNguoiTao) { this.maNguoiTao = maNguoiTao; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
}
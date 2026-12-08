package com.pickhub.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "CaBanHang")
public class CaBanHang extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maCaBanHang;
    private Long maNhanVien;            // thu ngan mo ca
    private BigDecimal tienDauCa;
    private BigDecimal tongDoanhThu;
    private BigDecimal tongTienMat;
    private BigDecimal tongChuyenKhoan; // gom ca quet the
    private BigDecimal tongThu;
    private BigDecimal tongChi;
    private BigDecimal tienDuKien;
    private BigDecimal tienThucTe;
    private BigDecimal chenhLech;       // thuc te - du kien (am = thieu, duong = thua)
    private String trangThai;           // MO | DONG
    private String ghiChu;
    private Long maNguoiDong;           // khac maNhanVien neu quan ly dong cuong che
    private LocalDateTime ngayMoCa;
    private LocalDateTime ngayDongCa;

    public Long getMaCaBanHang() { return maCaBanHang; }
    public void setMaCaBanHang(Long maCaBanHang) { this.maCaBanHang = maCaBanHang; }
    public Long getMaNhanVien() { return maNhanVien; }
    public void setMaNhanVien(Long maNhanVien) { this.maNhanVien = maNhanVien; }
    public BigDecimal getTienDauCa() { return tienDauCa; }
    public void setTienDauCa(BigDecimal tienDauCa) { this.tienDauCa = tienDauCa; }
    public BigDecimal getTongDoanhThu() { return tongDoanhThu; }
    public void setTongDoanhThu(BigDecimal tongDoanhThu) { this.tongDoanhThu = tongDoanhThu; }
    public BigDecimal getTongTienMat() { return tongTienMat; }
    public void setTongTienMat(BigDecimal tongTienMat) { this.tongTienMat = tongTienMat; }
    public BigDecimal getTongChuyenKhoan() { return tongChuyenKhoan; }
    public void setTongChuyenKhoan(BigDecimal tongChuyenKhoan) { this.tongChuyenKhoan = tongChuyenKhoan; }
    public BigDecimal getTongThu() { return tongThu; }
    public void setTongThu(BigDecimal tongThu) { this.tongThu = tongThu; }
    public BigDecimal getTongChi() { return tongChi; }
    public void setTongChi(BigDecimal tongChi) { this.tongChi = tongChi; }
    public BigDecimal getTienDuKien() { return tienDuKien; }
    public void setTienDuKien(BigDecimal tienDuKien) { this.tienDuKien = tienDuKien; }
    public BigDecimal getTienThucTe() { return tienThucTe; }
    public void setTienThucTe(BigDecimal tienThucTe) { this.tienThucTe = tienThucTe; }
    public BigDecimal getChenhLech() { return chenhLech; }
    public void setChenhLech(BigDecimal chenhLech) { this.chenhLech = chenhLech; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
    public Long getMaNguoiDong() { return maNguoiDong; }
    public void setMaNguoiDong(Long maNguoiDong) { this.maNguoiDong = maNguoiDong; }
    public LocalDateTime getNgayMoCa() { return ngayMoCa; }
    public void setNgayMoCa(LocalDateTime ngayMoCa) { this.ngayMoCa = ngayMoCa; }
    public LocalDateTime getNgayDongCa() { return ngayDongCa; }
    public void setNgayDongCa(LocalDateTime ngayDongCa) { this.ngayDongCa = ngayDongCa; }
}
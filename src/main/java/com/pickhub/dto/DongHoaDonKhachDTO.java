package com.pickhub.dto;

import java.math.BigDecimal;

/** 1 dong lich su giao dich trong man hinh Customer 360. */
public class DongHoaDonKhachDTO {

    private Long maHoaDon;
    private String maTraCuu;
    private String ngay;
    private String sanPham;
    private BigDecimal tienHang;
    private BigDecimal giamVoucher;
    private BigDecimal tienTuDiem;
    private BigDecimal thucTra;
    private int diemDung;
    private int diemCong;

    public DongHoaDonKhachDTO() {
    }

    public Long getMaHoaDon() {
        return maHoaDon;
    }

    public void setMaHoaDon(Long maHoaDon) {
        this.maHoaDon = maHoaDon;
    }

    public String getMaTraCuu() {
        return maTraCuu;
    }

    public void setMaTraCuu(String maTraCuu) {
        this.maTraCuu = maTraCuu;
    }

    public String getNgay() {
        return ngay;
    }

    public void setNgay(String ngay) {
        this.ngay = ngay;
    }

    public String getSanPham() {
        return sanPham;
    }

    public void setSanPham(String sanPham) {
        this.sanPham = sanPham;
    }

    public BigDecimal getTienHang() {
        return tienHang;
    }

    public void setTienHang(BigDecimal tienHang) {
        this.tienHang = tienHang;
    }

    public BigDecimal getGiamVoucher() {
        return giamVoucher;
    }

    public void setGiamVoucher(BigDecimal giamVoucher) {
        this.giamVoucher = giamVoucher;
    }

    public BigDecimal getTienTuDiem() {
        return tienTuDiem;
    }

    public void setTienTuDiem(BigDecimal tienTuDiem) {
        this.tienTuDiem = tienTuDiem;
    }

    public BigDecimal getThucTra() {
        return thucTra;
    }

    public void setThucTra(BigDecimal thucTra) {
        this.thucTra = thucTra;
    }

    public int getDiemDung() {
        return diemDung;
    }

    public void setDiemDung(int diemDung) {
        this.diemDung = diemDung;
    }

    public int getDiemCong() {
        return diemCong;
    }

    public void setDiemCong(int diemCong) {
        this.diemCong = diemCong;
    }
}

package com.pickhub.dto;

import com.pickhub.util.JsonUtil;

import java.math.BigDecimal;

/** 1 dong trong popup "Hoa don cho" tren man hinh POS. */
public class HoaDonChoDTO {

    private Long maHoaDon;
    private String maTraCuu;
    private String thoiGian;
    private String nhanVien;
    private String tenKhach;        // rong neu thu ngan khong nhap (hoa don luu ten mac dinh "Khach le")
    private String soDienThoai;
    private String ghiChu;
    private long soMatHang;
    private long tongSoLuong;
    private BigDecimal tongTien;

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

    public String getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(String thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getNhanVien() {
        return nhanVien;
    }

    public void setNhanVien(String nhanVien) {
        this.nhanVien = nhanVien;
    }

    public String getTenKhach() {
        return tenKhach;
    }

    public void setTenKhach(String tenKhach) {
        this.tenKhach = tenKhach;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public long getSoMatHang() {
        return soMatHang;
    }

    public void setSoMatHang(long soMatHang) {
        this.soMatHang = soMatHang;
    }

    public long getTongSoLuong() {
        return tongSoLuong;
    }

    public void setTongSoLuong(long tongSoLuong) {
        this.tongSoLuong = tongSoLuong;
    }

    public BigDecimal getTongTien() {
        return tongTien;
    }

    public void setTongTien(BigDecimal tongTien) {
        this.tongTien = tongTien;
    }

    public String toJson() {
        return "{\"id\":" + maHoaDon
                + ",\"ma\":" + JsonUtil.chuoi(maTraCuu)
                + ",\"luc\":" + JsonUtil.chuoi(thoiGian)
                + ",\"nv\":" + JsonUtil.chuoi(nhanVien)
                + ",\"khach\":" + JsonUtil.chuoi(tenKhach)
                + ",\"sdt\":" + JsonUtil.chuoi(soDienThoai)
                + ",\"ghiChu\":" + JsonUtil.chuoi(ghiChu)
                + ",\"soMon\":" + soMatHang
                + ",\"soLuong\":" + tongSoLuong
                + ",\"tong\":" + JsonUtil.so(tongTien) + "}";
    }
}

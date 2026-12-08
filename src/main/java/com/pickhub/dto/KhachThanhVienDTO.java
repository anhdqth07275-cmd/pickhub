package com.pickhub.dto;

import com.pickhub.util.JsonUtil;

import java.math.BigDecimal;

/** Thong tin khach thanh vien gui len man hinh (POS / danh sach / chi tiet). */
public class KhachThanhVienDTO {

    private Long id;
    private boolean vangLai;
    private String hoTen;
    private String soDienThoai;
    private String maThe;
    private String hang;
    private String tenHang;
    private int diem;
    private BigDecimal tongChiTieu;
    private BigDecimal tyLe;
    private String ngaySinh;
    private String gioiTinh;
    private String ghiChu;
    private String ngayTao;

    public boolean isVangLai() {
        return vangLai;
    }

    public void setVangLai(boolean vangLai) {
        this.vangLai = vangLai;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getMaThe() {
        return maThe;
    }

    public void setMaThe(String maThe) {
        this.maThe = maThe;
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

    public int getDiem() {
        return diem;
    }

    public void setDiem(int diem) {
        this.diem = diem;
    }

    public BigDecimal getTongChiTieu() {
        return tongChiTieu;
    }

    public void setTongChiTieu(BigDecimal tongChiTieu) {
        this.tongChiTieu = tongChiTieu;
    }

    public BigDecimal getTyLe() {
        return tyLe;
    }

    public void setTyLe(BigDecimal tyLe) {
        this.tyLe = tyLe;
    }

    public String getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(String ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(String ngayTao) {
        this.ngayTao = ngayTao;
    }

    /** Dang JSON gui cho pos.js (cung cach ghep chuoi bang JsonUtil nhu cac API khac cua POS). */
    public String toJson() {
        return "{\"id\":" + id + ",\"vangLai\":" + vangLai + ",\"ten\":" + JsonUtil.chuoi(hoTen) + ",\"sdt\":" + JsonUtil.chuoi(soDienThoai)
                + ",\"maThe\":" + JsonUtil.chuoi(maThe) + ",\"hang\":" + JsonUtil.chuoi(hang) + ",\"tenHang\":" + JsonUtil.chuoi(tenHang)
                + ",\"diem\":" + diem + ",\"tongChiTieu\":" + JsonUtil.so(tongChiTieu) + ",\"tyLe\":" + JsonUtil.so(tyLe) + "}";
    }
}

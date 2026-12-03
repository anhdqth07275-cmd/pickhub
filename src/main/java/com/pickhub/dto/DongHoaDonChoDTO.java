package com.pickhub.dto;

import com.pickhub.util.JsonUtil;

import java.math.BigDecimal;

/**
 * 1 dong cua hoa don cho khi MO LAI len gio POS. Gia / ton la gia tri HIEN TAI (tinh lai luc mo, khong lay gia luc luu)
 * de dong gio khop voi dinh dang dong hoa don cua pos.js: {id, sku, ten, moTa, giaBan, giaGoc, ton, sl}.
 */
public class DongHoaDonChoDTO {

    private final Long maChiTietSanPham;
    private final String maHang;
    private final String tenSanPham;
    private final String moTa;
    private final BigDecimal giaBan;
    private final BigDecimal giaGoc;
    private final int soLuongTon;
    private final int soLuong;

    public DongHoaDonChoDTO(Long maChiTietSanPham, String maHang, String tenSanPham, String moTa, BigDecimal giaBan, BigDecimal giaGoc,
                            int soLuongTon, int soLuong) {
        this.maChiTietSanPham = maChiTietSanPham;
        this.maHang = maHang;
        this.tenSanPham = tenSanPham;
        this.moTa = moTa;
        this.giaBan = giaBan;
        this.giaGoc = giaGoc;
        this.soLuongTon = soLuongTon;
        this.soLuong = soLuong;
    }

    public Long getMaChiTietSanPham() {
        return maChiTietSanPham;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public String toJson() {
        return "{\"id\":" + maChiTietSanPham
                + ",\"sku\":" + JsonUtil.chuoi(maHang)
                + ",\"ten\":" + JsonUtil.chuoi(tenSanPham)
                + ",\"moTa\":" + JsonUtil.chuoi(moTa)
                + ",\"giaBan\":" + JsonUtil.so(giaBan)
                + ",\"giaGoc\":" + JsonUtil.so(giaGoc)
                + ",\"ton\":" + soLuongTon
                + ",\"sl\":" + soLuong + "}";
    }
}

package com.pickhub.dto;

import java.math.BigDecimal;

/** 1 hoa don da ban thuoc ca (admin xem chi tiet ca): tong tien, khach tra, tien thua. */
public class DongHoaDonCaDTO {

    private final Long maHoaDon;
    private final String maTraCuu;
    private final String thoiGian;
    private final String phuongThuc;        // nhan tieng Viet
    private final BigDecimal tongTien;      // tong tien don can thanh toan
    private final BigDecimal tienKhachDua;  // tien khach tra (snapshot luc thanh toan)
    private final BigDecimal tienThua;      // tien thua tra khach (snapshot luc thanh toan)

    public DongHoaDonCaDTO(Long maHoaDon, String maTraCuu, String thoiGian, String phuongThuc, BigDecimal tongTien, BigDecimal tienKhachDua, BigDecimal tienThua) {
        this.maHoaDon = maHoaDon;
        this.maTraCuu = maTraCuu;
        this.thoiGian = thoiGian;
        this.phuongThuc = phuongThuc;
        this.tongTien = tongTien;
        this.tienKhachDua = tienKhachDua;
        this.tienThua = tienThua;
    }

    public Long getMaHoaDon() { return maHoaDon; }
    public String getMaTraCuu() { return maTraCuu; }
    public String getThoiGian() { return thoiGian; }
    public String getPhuongThuc() { return phuongThuc; }
    public BigDecimal getTongTien() { return tongTien; }
    public BigDecimal getTienKhachDua() { return tienKhachDua; }
    public BigDecimal getTienThua() { return tienThua; }
}

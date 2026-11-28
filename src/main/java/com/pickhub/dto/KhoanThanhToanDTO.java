package com.pickhub.dto;

import java.math.BigDecimal;

/**
 * 1 khoan khach tra trong thanh toan chia doi: hinh thuc + so tien khach dua + ma tham chieu (khong bat buoc).
 * soTienTinhVaoHoaDon do ThanhToanUtil tinh: voi tien mat la phan thuc su dung de tra hoa don (khong gom tien thua).
 */
public class KhoanThanhToanDTO {

    private final String phuongThuc;                 // TIEN_MAT | CHUYEN_KHOAN | THE
    private final BigDecimal soTienKhachDua;
    private final String thamChieu;
    private BigDecimal soTienTinhVaoHoaDon;

    public KhoanThanhToanDTO(String phuongThuc, BigDecimal soTienKhachDua, String thamChieu) {
        this.phuongThuc = phuongThuc;
        this.soTienKhachDua = soTienKhachDua;
        this.thamChieu = thamChieu;
    }

    public String getPhuongThuc() {
        return phuongThuc;
    }

    public BigDecimal getSoTienKhachDua() {
        return soTienKhachDua;
    }

    public String getThamChieu() {
        return thamChieu;
    }

    public BigDecimal getSoTienTinhVaoHoaDon() {
        return soTienTinhVaoHoaDon;
    }

    public void setSoTienTinhVaoHoaDon(BigDecimal soTienTinhVaoHoaDon) {
        this.soTienTinhVaoHoaDon = soTienTinhVaoHoaDon;
    }
}

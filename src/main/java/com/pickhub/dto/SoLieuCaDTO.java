package com.pickhub.dto;

import java.math.BigDecimal;

public class SoLieuCaDTO {

    private final BigDecimal tongDoanhThu;
    private final BigDecimal tongTienMat;
    private final BigDecimal tongChuyenKhoan;   // chuyen khoan + the
    private final BigDecimal tongThu;
    private final BigDecimal tongChi;
    private final BigDecimal tienThuaTraKhach;     // tong tien thua da tra khach cua cac hoa don tai quay HOAN_THANH trong ca
    private final BigDecimal tienMatNhan;          // tong tien MAT khach dua = doanh thu tien mat + tien thua
    private final BigDecimal tongThe;              // doanh thu quet the (nam trong tongChuyenKhoan)
    private final BigDecimal tongThuKhac;          // phieu thu KHONG phai tien mat
    private final BigDecimal tongChiKhac;          // phieu chi KHONG phai tien mat

    // constructor cu giu nguyen (khong biet tien thua thi coi nhu 0)
    public SoLieuCaDTO(BigDecimal tongDoanhThu, BigDecimal tongTienMat, BigDecimal tongChuyenKhoan, BigDecimal tongThu, BigDecimal tongChi) {
        this(tongDoanhThu, tongTienMat, tongChuyenKhoan, tongThu, tongChi, BigDecimal.ZERO);
    }

    public SoLieuCaDTO(BigDecimal tongDoanhThu, BigDecimal tongTienMat, BigDecimal tongChuyenKhoan, BigDecimal tongThu, BigDecimal tongChi, BigDecimal tienThuaTraKhach) {
        this(tongDoanhThu, tongTienMat, tongChuyenKhoan, tongThu, tongChi, tienThuaTraKhach,
                tongTienMat.add(tienThuaTraKhach), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public SoLieuCaDTO(BigDecimal tongDoanhThu, BigDecimal tongTienMat, BigDecimal tongChuyenKhoan, BigDecimal tongThu, BigDecimal tongChi, BigDecimal tienThuaTraKhach,
                       BigDecimal tienMatNhan, BigDecimal tongThe, BigDecimal tongThuKhac, BigDecimal tongChiKhac) {
        this.tienMatNhan = tienMatNhan;
        this.tongThe = tongThe;
        this.tongThuKhac = tongThuKhac;
        this.tongChiKhac = tongChiKhac;
        this.tienThuaTraKhach = tienThuaTraKhach;
        this.tongDoanhThu = tongDoanhThu;
        this.tongTienMat = tongTienMat;
        this.tongChuyenKhoan = tongChuyenKhoan;
        this.tongThu = tongThu;
        this.tongChi = tongChi;
    }

    public BigDecimal getTongDoanhThu() { return tongDoanhThu; }
    public BigDecimal getTongTienMat() { return tongTienMat; }
    public BigDecimal getTongChuyenKhoan() { return tongChuyenKhoan; }
    public BigDecimal getTongThu() { return tongThu; }
    public BigDecimal getTongChi() { return tongChi; }
    public BigDecimal getTienThuaTraKhach() { return tienThuaTraKhach; }
    public BigDecimal getTienMatNhan() { return tienMatNhan; }
    public BigDecimal getTongThe() { return tongThe; }
    public BigDecimal getTongThuKhac() { return tongThuKhac; }
    public BigDecimal getTongChiKhac() { return tongChiKhac; }
}
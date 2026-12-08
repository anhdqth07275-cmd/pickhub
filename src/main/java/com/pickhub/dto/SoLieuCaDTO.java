package com.pickhub.dto;

import java.math.BigDecimal;

public class SoLieuCaDTO {

    private final BigDecimal tongDoanhThu;
    private final BigDecimal tongTienMat;
    private final BigDecimal tongChuyenKhoan;   // chuyen khoan + the
    private final BigDecimal tongThu;
    private final BigDecimal tongChi;

    public SoLieuCaDTO(BigDecimal tongDoanhThu, BigDecimal tongTienMat, BigDecimal tongChuyenKhoan, BigDecimal tongThu, BigDecimal tongChi) {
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
}
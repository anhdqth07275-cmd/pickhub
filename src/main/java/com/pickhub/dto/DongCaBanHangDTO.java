package com.pickhub.dto;

import com.pickhub.entity.CaBanHang;
import com.pickhub.util.DinhDangUtil;

import java.math.BigDecimal;

/** 1 dong trong bang lich su ca (admin). Ngay gio da dinh dang san de JSP in thang. */
public class DongCaBanHangDTO {

    private final Long maCaBanHang;
    private final String tenNhanVien;
    private final String moLuc;
    private final String dongLuc;
    private final String trangThai;
    private final String ghiChu;
    private final boolean dongCuongChe;         // quan ly dong ho (nguoi dong khac nguoi mo)
    private final BigDecimal tienDauCa;
    private final BigDecimal tienThucTe;
    private final BigDecimal chenhLech;
    private BigDecimal tongDoanhThu;
    private BigDecimal tongTienMat;
    private BigDecimal tongChuyenKhoan;
    private BigDecimal tongThu;
    private BigDecimal tongChi;
    private BigDecimal tienDuKien;

    public DongCaBanHangDTO(CaBanHang ca, String tenNhanVien) {
        this.maCaBanHang = ca.getMaCaBanHang();
        this.tenNhanVien = tenNhanVien;
        this.moLuc = DinhDangUtil.ngayGio(ca.getNgayMoCa());
        this.dongLuc = DinhDangUtil.ngayGio(ca.getNgayDongCa());
        this.trangThai = ca.getTrangThai();
        this.ghiChu = ca.getGhiChu();
        this.dongCuongChe = ca.getMaNguoiDong() != null && !ca.getMaNguoiDong().equals(ca.getMaNhanVien());
        this.tienDauCa = ca.getTienDauCa();
        this.tienThucTe = ca.getTienThucTe();
        this.chenhLech = ca.getChenhLech();
        this.tongDoanhThu = ca.getTongDoanhThu();
        this.tongTienMat = ca.getTongTienMat();
        this.tongChuyenKhoan = ca.getTongChuyenKhoan();
        this.tongThu = ca.getTongThu();
        this.tongChi = ca.getTongChi();
        this.tienDuKien = ca.getTienDuKien();
    }

    /** Ca dang mo chua luu so lieu vao DB, nen service tinh truc tiep roi gan vao day. */
    public void capNhatSoLieuTrucTiep(SoLieuCaDTO soLieu, BigDecimal tienDuKien) {
        this.tongDoanhThu = soLieu.getTongDoanhThu();
        this.tongTienMat = soLieu.getTongTienMat();
        this.tongChuyenKhoan = soLieu.getTongChuyenKhoan();
        this.tongThu = soLieu.getTongThu();
        this.tongChi = soLieu.getTongChi();
        this.tienDuKien = tienDuKien;
    }

    public Long getMaCaBanHang() { return maCaBanHang; }
    public String getTenNhanVien() { return tenNhanVien; }
    public String getMoLuc() { return moLuc; }
    public String getDongLuc() { return dongLuc; }
    public String getTrangThai() { return trangThai; }
    public String getGhiChu() { return ghiChu; }
    public boolean isDongCuongChe() { return dongCuongChe; }
    public BigDecimal getTienDauCa() { return tienDauCa; }
    public BigDecimal getTienThucTe() { return tienThucTe; }
    public BigDecimal getChenhLech() { return chenhLech; }
    public BigDecimal getTongDoanhThu() { return tongDoanhThu; }
    public BigDecimal getTongTienMat() { return tongTienMat; }
    public BigDecimal getTongChuyenKhoan() { return tongChuyenKhoan; }
    public BigDecimal getTongThu() { return tongThu; }
    public BigDecimal getTongChi() { return tongChi; }
    public BigDecimal getTienDuKien() { return tienDuKien; }
}
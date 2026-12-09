package com.pickhub.dto;

import com.pickhub.entity.CaBanHang;
import com.pickhub.util.DinhDangUtil;

import java.math.BigDecimal;
import java.util.List;

/** Toan bo thong tin man hinh "Xem chi tiet ca" (admin): so lieu ca + phieu thu/chi + hoa don da ban. */
public class ChiTietCaDTO {

    private final CaBanHang ca;
    private final String tenNhanVien;
    private final String tenNguoiDong;          // null neu ca dang mo
    private final SoLieuCaDTO soLieu;           // ca DONG: so da chup luc chot; ca MO: tinh truc tiep
    private final BigDecimal tienDuKien;
    private final List<DongPhieuThuChiDTO> dsPhieu;
    private final List<DongHoaDonCaDTO> dsHoaDon;

    public ChiTietCaDTO(CaBanHang ca, String tenNhanVien, String tenNguoiDong, SoLieuCaDTO soLieu, BigDecimal tienDuKien,
                        List<DongPhieuThuChiDTO> dsPhieu, List<DongHoaDonCaDTO> dsHoaDon) {
        this.ca = ca;
        this.tenNhanVien = tenNhanVien;
        this.tenNguoiDong = tenNguoiDong;
        this.soLieu = soLieu;
        this.tienDuKien = tienDuKien;
        this.dsPhieu = dsPhieu;
        this.dsHoaDon = dsHoaDon;
    }

    public CaBanHang getCa() { return ca; }
    public String getTenNhanVien() { return tenNhanVien; }
    public String getTenNguoiDong() { return tenNguoiDong; }
    public SoLieuCaDTO getSoLieu() { return soLieu; }
    public BigDecimal getTienDuKien() { return tienDuKien; }
    public List<DongPhieuThuChiDTO> getDsPhieu() { return dsPhieu; }
    public List<DongHoaDonCaDTO> getDsHoaDon() { return dsHoaDon; }
    public boolean isDaDong() { return "DONG".equals(ca.getTrangThai()); }
    public String getMoLuc() { return DinhDangUtil.ngayGio(ca.getNgayMoCa()); }
    public String getDongLuc() { return DinhDangUtil.ngayGio(ca.getNgayDongCa()); }
    /** Doanh thu QR / chuyen khoan (khong gom the) = tongChuyenKhoan - tongThe. */
    public BigDecimal getDoanhThuQr() { return soLieu.getTongChuyenKhoan().subtract(soLieu.getTongThe()); }
}

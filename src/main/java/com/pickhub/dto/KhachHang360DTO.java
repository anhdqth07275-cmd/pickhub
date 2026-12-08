package com.pickhub.dto;

import java.math.BigDecimal;
import java.util.List;

/** Du lieu man hinh xem chi tiet khach hang (Customer 360). */
public class KhachHang360DTO {

    private KhachThanhVienDTO khach;
    private TienDoHangDTO tienDo;
    private long tongHoaDon;
    private BigDecimal tongTienThucTe;
    private BigDecimal trungBinhDon;
    private String ngayMuaGanNhat;
    private List<DongHoaDonKhachDTO> dsHoaDon;
    private List<DongLichSuDiemDTO> dsDiem;
    private List<DongLichSuHangDTO> dsHang;
    private List<DongViVoucherDTO> dsVi;

    public KhachHang360DTO() {
    }

    public KhachThanhVienDTO getKhach() {
        return khach;
    }

    public void setKhach(KhachThanhVienDTO khach) {
        this.khach = khach;
    }

    public TienDoHangDTO getTienDo() {
        return tienDo;
    }

    public void setTienDo(TienDoHangDTO tienDo) {
        this.tienDo = tienDo;
    }

    public long getTongHoaDon() {
        return tongHoaDon;
    }

    public void setTongHoaDon(long tongHoaDon) {
        this.tongHoaDon = tongHoaDon;
    }

    public BigDecimal getTongTienThucTe() {
        return tongTienThucTe;
    }

    public void setTongTienThucTe(BigDecimal tongTienThucTe) {
        this.tongTienThucTe = tongTienThucTe;
    }

    public BigDecimal getTrungBinhDon() {
        return trungBinhDon;
    }

    public void setTrungBinhDon(BigDecimal trungBinhDon) {
        this.trungBinhDon = trungBinhDon;
    }

    public String getNgayMuaGanNhat() {
        return ngayMuaGanNhat;
    }

    public void setNgayMuaGanNhat(String ngayMuaGanNhat) {
        this.ngayMuaGanNhat = ngayMuaGanNhat;
    }

    public List<DongHoaDonKhachDTO> getDsHoaDon() {
        return dsHoaDon;
    }

    public void setDsHoaDon(List<DongHoaDonKhachDTO> dsHoaDon) {
        this.dsHoaDon = dsHoaDon;
    }

    public List<DongLichSuDiemDTO> getDsDiem() {
        return dsDiem;
    }

    public void setDsDiem(List<DongLichSuDiemDTO> dsDiem) {
        this.dsDiem = dsDiem;
    }

    public List<DongLichSuHangDTO> getDsHang() {
        return dsHang;
    }

    public void setDsHang(List<DongLichSuHangDTO> dsHang) {
        this.dsHang = dsHang;
    }

    public List<DongViVoucherDTO> getDsVi() {
        return dsVi;
    }

    public void setDsVi(List<DongViVoucherDTO> dsVi) {
        this.dsVi = dsVi;
    }
}

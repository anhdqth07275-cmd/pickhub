package com.pickhub.service;

import com.pickhub.dto.ChiTietCaDTO;
import com.pickhub.dto.CaLocDTO;
import com.pickhub.dto.DongCaBanHangDTO;
import com.pickhub.dto.ThongTinCaDTO;
import com.pickhub.entity.CaBanHang;

import java.math.BigDecimal;
import java.util.List;

public interface ICaBanHangService extends IBaseService {

    CaBanHang layCaDangMo(Long maNhanVien);

    /** Ma ca dang mo de gan vao hoa don. Chua mo ca -> NghiepVuException (dung de CHAN thanh toan). */
    Long layMaCaDeBan(Long maNhanVien);

    /** Thong tin + so lieu hien tai cua ca dang mo, null neu chua mo ca. */
    ThongTinCaDTO xemCaHienTai(Long maNhanVien);

    /**
     * Thong tin ca ma nguoi nay dang BAN duoi: ca cua chinh ho (neu co), khong thi ca dang mo cua cua hang
     * (do quan ly / quan tri mo). null neu cua hang chua mo ca. Dung cho man hinh POS.
     */
    ThongTinCaDTO xemCaDeBan(Long maNhanVien);

    CaBanHang moCa(Long maNhanVien, BigDecimal tienDauCa);

    /** loai = THU | CHI. */
    void themPhieuThuChi(Long maNhanVien, String loai, BigDecimal soTien, String lyDo);

    /** Thu ngan chot ca CUA MINH. */
    CaBanHang chotCa(Long maNhanVien, BigDecimal tienThucTe, String ghiChu);

    /** Quan ly / quan tri dong ca ho nhan vien quen chot. */
    CaBanHang dongCuongChe(Long maCa, Long maNguoiDong, String ghiChu);

    List<DongCaBanHangDTO> layDanhSach();

    /** Danh sach ca (cu nhat truoc) cho o loc o man hinh Hoa don POS. maNhanVien = null -> ca cua moi nhan vien. */
    List<CaLocDTO> layCaDeLoc(Long maNhanVien);

    /** Quan ly them phieu thu / chi (kem phuong thuc: TIEN_MAT | CHUYEN_KHOAN | THE) vao 1 ca DANG MO. */
    void themPhieuThuChiChoCa(Long maCa, Long maNguoiTao, String loai, String phuongThuc, BigDecimal soTien, String lyDo);

    /** Chi tiet 1 ca (so lieu chot ca + phieu thu chi + hoa don da ban), null neu khong co ca. */
    ChiTietCaDTO xemChiTietCa(Long maCa);
}
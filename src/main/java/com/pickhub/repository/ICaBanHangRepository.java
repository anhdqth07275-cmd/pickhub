package com.pickhub.repository;

import com.pickhub.dto.SoLieuCaDTO;
import com.pickhub.entity.CaBanHang;
import com.pickhub.entity.PhieuThuChi;

import java.util.List;

public interface ICaBanHangRepository extends IBaseRepository {

    CaBanHang timCaDangMo(Long maNhanVien);

    /** Ca DANG MO moi nhat cua CA CUA HANG (do quan ly / quan tri mo), khong phan biet ai mo. null neu chua co ca nao mo. */
    CaBanHang timCaDangMoCuaHang();

    CaBanHang timCaTheoId(Long maCa);

    /** Nhan vien da co ca MO roi (vi pham unique index) -> NghiepVuException. */
    CaBanHang themCa(CaBanHang ca);

    void themPhieuThuChi(PhieuThuChi phieu);

    SoLieuCaDTO tinhSoLieu(Long maCa);

    /** Tra false neu ca khong con o trang thai MO (da bi nguoi khac dong truoc). */
    boolean dongCa(CaBanHang ca);

    /** Moi phan tu = {CaBanHang, tenNhanVien}, ca moi nhat truoc. */
    List<Object[]> layDanhSachCa(int toiDa);

    /** {CaBanHang, tenNhanVien, tenNguoiDong (null neu chua dong)} hoac null neu khong co ca. */
    Object[] timCaKemTen(Long maCa);

    /** Moi phan tu = {PhieuThuChi, tenNguoiTao}, cu nhat truoc. */
    List<Object[]> layPhieuTheoCa(Long maCa);

    /** Moi phan tu = {maHoaDon, maTraCuu, ngayDatHang, tongTien, tienKhachDua, tienThua, phuongThucThanhToan}: hoa don tai quay HOAN_THANH cua ca. */
    List<Object[]> layHoaDonTheoCa(Long maCa);
}
package com.pickhub.repository;

import com.pickhub.entity.ChiTietThanhToanHoaDon;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;

import java.math.BigDecimal;
import java.util.List;

/** Luu hoa don POS cua KHACH THANH VIEN (co tru diem, ghi nhan voucher, cong doanh thu, nang hang, tich diem) trong 1 giao dich. */
public interface IHoaDonThanhVienRepository extends IBaseRepository {

    /**
     * 1 GIAO DICH DUY NHAT: doi chieu ton kho -> khoa khach -> kiem tra diem + voucher -> them hoa don + dong + thanh toan + lich su
     * -> tru diem -> ghi nhan luot dung voucher -> cong tongChiTieu -> xet nang hang -> tich diem moi.
     * Loi o bat ky buoc nao thi rollback het (khong bi tru diem / ton ma khong co hoa don).
     *
     * @param hoaDon da co: khachHang (chi can ma), tamTinh, soTienGiam, tienGiamVoucher, tienGiamDiem, tongTien, diemSuDung, phieuGiamGia (neu co)
     */
    HoaDon luuHoaDonThanhVien(HoaDon hoaDon, List<HoaDonChiTiet> danhSachDong, List<ChiTietThanhToanHoaDon> danhSachThanhToan,
                              Long maNhanVien, String khoaGioHang, BigDecimal giaTriMotDiem);
}

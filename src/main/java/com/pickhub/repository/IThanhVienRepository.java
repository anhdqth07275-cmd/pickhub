package com.pickhub.repository;

import com.pickhub.dto.QuyTacDiem;
import com.pickhub.entity.CauHinhHang;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;
import com.pickhub.entity.KhachHang;
import com.pickhub.entity.LichSuDiem;
import com.pickhub.entity.LichSuHang;
import com.pickhub.entity.PhieuGiamGia;
import com.pickhub.entity.ViVoucherKhach;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Repository cua phan he KHACH HANG THANH VIEN: tim / tao khach, cau hinh hang, lich su diem + hang, vi voucher, doi diem lay voucher. */
public interface IThanhVienRepository extends IBaseRepository {

    /** Tim theo SDT / ten / ma the (bo qua tai khoan "khach le"). tuKhoa rong thi tra cac khach moi nhat. */
    List<KhachHang> timKiem(String tuKhoa, int gioiHan);

    KhachHang timTheoId(Long maKhachHang);

    KhachHang timTheoSoDienThoai(String soDienThoai);

    /** Them khach moi + sinh ma the tich diem (PH + 8 chu so) trong 1 giao dich. */
    KhachHang taoKhachNhanh(KhachHang khachHang);

    // ---- cau hinh ----
    List<CauHinhHang> layCauHinhHang();

    BigDecimal layGiaTriMotDiem();

    /** Luu cac moc hang + gia tri 1 diem trong 1 giao dich. */
    void luuCauHinh(List<CauHinhHang> danhSachHang, QuyTacDiem quyTac);

    QuyTacDiem layQuyTacDiem();

    /** Lay khach vang lai, chua co thi tao. */
    KhachHang layHoacTaoVangLai();

    // ---- du lieu man hinh Customer 360 ----
    List<HoaDon> layHoaDonCuaKhach(Long maKhachHang);

    /** Nhu tren nhung chi lay don co ngay dat trong khoang [tu, den]; tu / den null = khong gioi han dau do. */
    List<HoaDon> layHoaDonCuaKhach(Long maKhachHang, LocalDateTime tu, LocalDateTime den);

    Map<Long, List<HoaDonChiTiet>> layDongTheoHoaDon(List<Long> danhSachMaHoaDon);

    /** {so hoa don, tong tien, ngay mua gan nhat} cua cac hoa don HOAN_THANH. */
    Object[] thongKeKhach(Long maKhachHang);

    /** Nhu tren nhung chi tinh trong khoang [tu, den]; tu / den null = khong gioi han dau do. */
    Object[] thongKeKhach(Long maKhachHang, LocalDateTime tu, LocalDateTime den);

    List<LichSuDiem> layLichSuDiem(Long maKhachHang);

    List<LichSuDiem> layLichSuDiem(Long maKhachHang, LocalDateTime tu, LocalDateTime den);

    List<LichSuHang> layLichSuHang(Long maKhachHang);

    List<LichSuHang> layLichSuHang(Long maKhachHang, LocalDateTime tu, LocalDateTime den);

    List<ViVoucherKhach> layToanBoVi(Long maKhachHang);

    List<ViVoucherKhach> layToanBoVi(Long maKhachHang, LocalDateTime tu, LocalDateTime den);

    // ---- voucher + vi ----
    List<ViVoucherKhach> layViChuaDung(Long maKhachHang);

    ViVoucherKhach timViChuaDung(Long maKhachHang, Long maPhieu);

    int demLuotDungPhieu(Long maPhieu, Long maKhachHang);

    List<PhieuGiamGia> layVoucherDoiDiem(LocalDateTime bayGio);

    /**
     * Doi diem lay voucher trong 1 GIAO DICH: khoa dong khach -> kiem tra du diem -> tru diem -> ghi LichSuDiem (POINT_EXCHANGE_VOUCHER) -> cap voucher vao vi.
     * Khong du diem / voucher het han -> NghiepVuException va huy toan bo.
     */
    ViVoucherKhach doiDiemLayVoucher(Long maKhachHang, Long maPhieu);
}

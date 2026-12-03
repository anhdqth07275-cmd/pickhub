package com.pickhub.repository;

import com.pickhub.dto.TrangHoaDonDTO;
import com.pickhub.entity.ChiTietThanhToanHoaDon;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;

import java.time.LocalDateTime;
import java.util.List;

/** Repository chuyen biet cho hoa don ban tai quay. */
public interface IHoaDonRepository extends IBaseRepository {

    /**
     * Luu 1 hoa don ban tai quay TRONG 1 GIAO DICH DUY NHAT: tru ton kho tung mat hang, them hoa don, cac dong chi tiet,
     * cac khoan thanh toan (chia doi tien mat / chuyen khoan / the), lich su trang thai.
     * Thieu hang o bat ky dong nao -> NghiepVuException va HUY TOAN BO (khong bi tru ton ma khong co hoa don).
     */
    HoaDon luuHoaDonTaiQuay(HoaDon hoaDon, List<HoaDonChiTiet> danhSachDong, List<ChiTietThanhToanHoaDon> danhSachThanhToan, Long maNhanVien);

    /**
     * Luu hoa don ban tai quay khi TON KHO DA DUOC TRU o buoc them vao gio POS (bang GiuHangPos), TRONG 1 GIAO DICH DUY NHAT:
     * doi chieu phan da giu cua gio `khoaGioHang` voi cac dong hoa don (chi tru / hoan phan CHENH LECH, thuong la 0) -> them hoa don
     * -> cac dong chi tiet -> cac khoan thanh toan -> lich su -> xoa dong giu. KHONG tru ton lan thu hai.
     * khoaGioHang rong (may POS cu chua giu hang) thi tru ton nhu truoc.
     */
    HoaDon luuHoaDonTaiQuayDaGiuTon(HoaDon hoaDon, List<HoaDonChiTiet> danhSachDong, List<ChiTietThanhToanHoaDon> danhSachThanhToan,
                                    Long maNhanVien, String khoaGioHang);

    List<HoaDonChiTiet> timDongTheoHoaDon(Long maHoaDon);

    /** Cac khoan thanh toan cua 1 hoa don (de in hoa don chia doi). */
    List<ChiTietThanhToanHoaDon> timThanhToanTheoHoaDon(Long maHoaDon);

    /** Danh sach hoa don ban tai quay: tim theo ma hoa don / ten khach, loc theo khoang thoi gian va nhan vien. */
    TrangHoaDonDTO timHoaDonTaiQuay(String tuKhoa, LocalDateTime tuNgay, LocalDateTime denNgay, Long maNhanVien, int trang, int kichThuoc);

    /** {soHoaDon, tongDoanhThu} cua cac hoa don HOAN_THANH ban tai quay trong khoang [tuNgay, denNgay). maNhanVien = null: moi nhan vien. */
    Object[] tongKetTaiQuay(LocalDateTime tuNgay, LocalDateTime denNgay, Long maNhanVien);
}

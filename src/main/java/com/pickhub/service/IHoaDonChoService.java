package com.pickhub.service;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.HoaDonChoDTO;
import com.pickhub.dto.HoaDonChoMoLaiDTO;
import com.pickhub.entity.HoaDon;

import java.util.List;

/**
 * Nghiep vu HOA DON CHO (luu hoa don xuong database voi trangThai = CHO_THANH_TOAN de thu ngan phuc vu khach khac, sau do mo lai / huy).
 * Ton kho cua hoa don cho van bi giu (da tru luc them vao gio POS) cho den khi thanh toan (giu nguyen) hoac huy (hoan lai).
 */
public interface IHoaDonChoService extends IBaseService {

    /**
     * Luu gio `khoaGioHang` thanh hoa don cho. Server TU TINH LAI gia tu database (khong tin gia tu trinh duyet).
     * ghiChu / tenKhach / soDienThoaiKhach: goi nho khach, khong bat buoc. maGiamGia: ma da ap tren gio (neu co).
     */
    HoaDon luuHoaDonCho(Long maNhanVien, String khoaGioHang, List<DongBanDTO> dong, String maGiamGia,
                        String tenKhach, String soDienThoaiKhach, String ghiChu);

    /** Danh sach hoa don cho cho popup. Nhan vien thuong chi thay cua minh; quan ly thay tat ca. */
    List<HoaDonChoDTO> layDanhSach(Long maNhanVien, boolean laQuanLy);

    /** Mo lai hoa don cho len gio `khoaMoi` (ton giu nguyen, hoa don cho bi xoa khoi bang). Tra ve cac dong kem gia / ton HIEN TAI. */
    HoaDonChoMoLaiDTO moLai(Long maNhanVien, boolean laQuanLy, Long maHoaDon, String khoaMoi);

    /** Huy hoa don cho: hoan lai ton kho dung so luong da giu. */
    void xoa(Long maNhanVien, boolean laQuanLy, Long maHoaDon);
}

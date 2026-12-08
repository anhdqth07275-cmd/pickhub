package com.pickhub.service;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.KhoanThanhToanDTO;
import com.pickhub.entity.HoaDon;

import java.util.List;

/** Thanh toan POS cho KHACH THANH VIEN: tinh tien (voucher + diem), tru diem, nang hang, tich diem moi - tat ca trong 1 transaction. */
public interface IThanhToanThanhVienService extends IBaseService {

    /**
     * Cong thuc (server tu tinh lai, khong tin so tu trinh duyet):
     *   tamTinh (subtotal) - tienGiamVoucher - tienGiamDiem (diemSuDung x gia tri 1 diem) = tongTien (final_amount, khong am)
     *   -> cong final_amount vao tongChiTieu -> nang hang -> tich diem moi tren final_amount x % cua hang hien tai.
     */
    HoaDon thanhToan(Long maNhanVien, Long maKhachHang, String khoaGioHang, List<DongBanDTO> danhSachDong, String maGiamGia, int diemSuDung,
                     List<KhoanThanhToanDTO> cacKhoanThanhToan, String ghiChu);
}

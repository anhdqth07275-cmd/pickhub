package com.pickhub.service;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.KhoanThanhToanDTO;
import com.pickhub.entity.HoaDon;

import java.util.List;

/** Nghiep vu BAN HANG TAI QUAY (POS): lap hoa don, tru ton kho, ap ma giam gia, tinh tien thua. */
public interface IBanHangTaiQuayService extends IBaseService {

    /**
     * Thanh toan 1 hoa don tai quay. Server TU TINH LAI gia va kiem tra ton kho (khong tin gia gui tu trinh duyet).
     *
     * @param cacKhoanThanhToan cac khoan khach tra (THANH TOAN HOP NHAT / CHIA DOI): tien mat, chuyen khoan, the - tra 1 hoac nhieu hinh thuc.
     *                          Chuyen khoan + the phai dung so tien, tien mat tra not phan con lai (co the thoi lai).
     * @param khoaGioHang ma gio hang (tab POS) da giu ton kho luc them vao gio: thanh toan KHONG tru ton lan hai, chi doi chieu + xoa phan giu
     * @return hoa don da luu (da co ma hoa don de in)
     */
    HoaDon thanhToan(Long maNhanVien, String khoaGioHang, List<DongBanDTO> danhSachDong, String maGiamGia, List<KhoanThanhToanDTO> cacKhoanThanhToan,
                     String tenKhach, String soDienThoaiKhach, String ghiChu);
}

package com.pickhub.repository;

import com.pickhub.dto.KetQuaGiuHangDTO;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;

/**
 * Repository chuyen biet cho GIU / HOAN TON KHO theo gio hang POS (bang GiuHangPos).
 * Moi ham ghi nam trong 1 transaction duy nhat: chinh ton kho + chinh dong giu cung thanh cong hoac cung rollback.
 */
public interface IGiuTonKhoRepository extends IBaseRepository {

    /**
     * DAT lai so luong gio `khoa` dang giu = `mongMuon` (maChiTietSanPham -> so luong; so luong 0 / thieu = tra het).
     * Chi tru / cong phan CHENH LECH so voi so da giu nen goi lai nhieu lan (F5, mang lag) khong tru dup.
     * Thieu hang -> NghiepVuException va khong thay doi gi.
     */
    KetQuaGiuHangDTO datGiuHang(Long maNhanVien, String khoa, Map<Long, Integer> mongMuon);

    /** Xem (khong thay doi) gio dang giu gi + ton hien tai cua cac bien the do va cua cac bien the `themMa`. */
    KetQuaGiuHangDTO xemTrangThai(String khoa, Collection<Long> themMa);

    /** So luong dang giu cua 1 gio: maChiTietSanPham -> so luong (rong neu khong giu gi). */
    Map<Long, Integer> layGiuTheoKhoa(String khoa);

    /** Tra lai hang cua moi gio cua nhan vien KHONG nam trong `khoaDangDung` (gio mo coi do mat localStorage...). Tra ve so gio da tra. */
    int giaiPhongMoCoi(Long maNhanVien, Collection<String> khoaDangDung);

    /** Tra lai hang cua cac gio khong cap nhat tu `truoc` (bo quen, dong trinh duyet...) cua MOI nhan vien. Tra ve so gio da tra. */
    int giaiPhongQuaHan(LocalDateTime truoc);
}

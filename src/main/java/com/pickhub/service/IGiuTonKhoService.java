package com.pickhub.service;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.KetQuaGiuHangDTO;

import java.util.Collection;
import java.util.List;

/**
 * Nghiep vu GIU / HOAN TON KHO theo gio hang POS: tru ngay soLuongTon khi them vao gio, hoan lai khi giam / xoa / huy.
 * Moi ham kiem tra soLuongTon >= so luong can them TRONG transaction (UPDATE co dieu kien) nen 2 may POS cung bam
 * them san pham cuoi cung khong lam ton kho bi am.
 */
public interface IGiuTonKhoService extends IBaseService {

    /**
     * DAT lai so luong gio `khoaGioHang` dang giu = cac dong `dong` (idempotent: goi lai khong tru dup). Dong rong = tra het.
     * Thieu hang -> NghiepVuException, khong thay doi gi.
     */
    KetQuaGiuHangDTO datGiuHang(Long maNhanVien, String khoaGioHang, List<DongBanDTO> dong);

    /** Huy gio: hoan lai TOAN BO so luong gio nay dang giu. */
    KetQuaGiuHangDTO huyGiuHang(Long maNhanVien, String khoaGioHang);

    /**
     * Doi chieu khi tai lai trang (F5): tra lai hang cua cac gio qua han va cac gio mo coi cua nhan vien (gio KHONG
     * con tren man hinh nua). Tra ve tong so gio da tra.
     */
    int doiChieuKhiTai(Long maNhanVien, Collection<String> cacKhoaDangDung);

    /** Trang thai hien tai (so luong dang giu + ton) cua gio, kem ton cua cac bien the `them`: dung de man hinh tu sua lai sau khi bi tu choi. */
    KetQuaGiuHangDTO xemTrangThai(String khoaGioHang, Collection<Long> them);

    /** Khoa gio hop le: 8 - 40 ky tu chu / so / gach (pos.js tu sinh). */
    boolean khoaHopLe(String khoaGioHang);
}

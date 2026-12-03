package com.pickhub.repository;

import com.pickhub.dto.HoaDonChoMoLaiDTO;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Repository chuyen biet cho HOA DON CHO (HoaDon.trangThai = 'CHO_THANH_TOAN', luu bang nut "Luu hoa don cho" / F9 tren POS).
 * Ton kho cua hoa don cho DA bi tru tu luc them vao gio, nen luu / mo lai chi CHUYEN phan giu giua GiuHangPos va hoa don,
 * con xoa hoa don cho thi HOAN ton. Moi ham ghi nam trong 1 transaction.
 */
public interface IHoaDonChoRepository extends IBaseRepository {

    /**
     * Luu gio `khoaGioHang` thanh hoa don cho: doi chieu giu voi cac dong (thuong khong doi gi) -> them HoaDon + HoaDonChiTiet
     * -> xoa dong giu (ton van giu nguyen, gio ke thua cho hoa don cho). KHONG tru ton lan thu hai.
     */
    HoaDon luuHoaDonCho(HoaDon hoaDon, List<HoaDonChiTiet> danhSachDong, Long maNhanVien, String khoaGioHang);

    /** Cac hoa don cho (moi nhat truoc). maNhanVien = null: cua moi nhan vien. */
    List<HoaDon> timHoaDonCho(Long maNhanVien);

    /** maHoaDon -> {so mat hang, tong so luong} cua cac hoa don (de hien o popup). */
    Map<Long, long[]> thongKeDong(Collection<Long> danhSachMaHoaDon);

    /**
     * MO LAI hoa don cho len gio POS `khoaMoi`: xoa hoa don cho + cac dong, chuyen so luong sang GiuHangPos cua gio moi
     * (ton giu nguyen, khong tru lan nua). Tra ve thong tin khach / ghi chu / ma giam gia + cac dong (maChiTietSanPham, soLuong).
     */
    HoaDonChoMoLaiDTO moLaiHoaDonCho(Long maNhanVien, boolean laQuanLy, Long maHoaDon, String khoaMoi);

    /** HUY hoa don cho: HOAN lai ton kho dung so luong da giu roi xoa hoa don cho + cac dong. */
    void xoaHoaDonCho(Long maNhanVien, boolean laQuanLy, Long maHoaDon);
}

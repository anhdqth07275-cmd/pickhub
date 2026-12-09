package repository;

import entity.HoaDon;
import entity.KhachHang;
import org.hibernate.Session;

import java.math.BigDecimal;

/**
 * Repository cua bang HoaDon. Da co san: timTheoId, layTatCa, dem, timKiem, luu, capNhat (ke thua BaseRepository).
 * Can ham rieng thi viet them vao day.
 */
public class HoaDonRepository extends BaseRepository<HoaDon> {

    public HoaDonRepository() {
        super(HoaDon.class, "maHoaDon");
    }

    // =====================================================================
    // PHAN GIO HANG (M5): gio hang = HoaDon co trangThai GIO_HANG
    // =====================================================================

    // note code nhu nay nhe ban: moi khach toi da 1 gio hang (co unique index UX_HoaDon_gioHang trong SQL)
    /**
     * Cac khoan thanh toan cua 1 hoa don: {phuongThuc, soTien}. Moi dong = 1 hinh thuc khach da tra (bang ChiTietThanhToanHoaDon, migration 03).
     * Hoa don cu chua co dong chi tiet nhung HoaDon.phuongThucThanhToan co gia tri thi tra 1 dong theo tong tien.
     * note code nhu nay nhe ban: dung native SQL vi entity ChiTietThanhToanHoaDon chi map o package com.pickhub (POS), phia quan tri khong map bang nay.
     */
    @SuppressWarnings("unchecked")
    public java.util.List<Object[]> timThanhToan(Long maHoaDon) {
        try (Session s = moSession()) {
            java.util.List<Object[]> ds = s.createNativeQuery(
                    "SELECT phuongThuc, soTien FROM dbo.ChiTietThanhToanHoaDon WHERE maHoaDon = :id ORDER BY maChiTietThanhToan")
                    .setParameter("id", maHoaDon).list();
            if (!ds.isEmpty()) {
                return ds;
            }
            return s.createNativeQuery(
                    "SELECT phuongThucThanhToan, tongTien FROM dbo.HoaDon WHERE maHoaDon = :id AND phuongThucThanhToan IN ('TIEN_MAT', 'CHUYEN_KHOAN', 'THE')")
                    .setParameter("id", maHoaDon).list();
        }
    }

    /**
     * Tien khach tra + tien thua tra khach cua 1 hoa don (snapshot luc thanh toan tai quay): {tienKhachDua, tienThua}.
     * Tra null neu hoa don khong co du lieu nay (don online) hoac CSDL chua co cot.
     * note code nhu nay nhe ban: dung native SQL vi entity admin HoaDon khong map 2 cot nay (giong timThanhToan).
     */
    @SuppressWarnings("unchecked")
    public Object[] timTienKhachTra(Long maHoaDon) {
        try (Session s = moSession()) {
            java.util.List<Object[]> ds = s.createNativeQuery(
                    "SELECT tienKhachDua, tienThua FROM dbo.HoaDon WHERE maHoaDon = :id AND tienKhachDua IS NOT NULL")
                    .setParameter("id", maHoaDon).list();
            return ds.isEmpty() ? null : ds.get(0);
        } catch (RuntimeException loi) {
            loi.printStackTrace();
            return null;
        }
    }

    public HoaDon timGioHangCuaKhach(Long maKhach) {
        try (Session s = moSession()) {
            return timGioHangCuaKhach(s, maKhach);
        }
    }

    // ban dung chung session voi transaction ben ngoai (GioHangService / DatHangService)
    public HoaDon timGioHangCuaKhach(Session s, Long maKhach) {
        return s.createQuery("from HoaDon h where h.khachHang.maKhachHang = :k and h.trangThai = 'GIO_HANG'", HoaDon.class)
                .setParameter("k", maKhach).uniqueResult();
    }

    // tao gio hang rong cho khach (tien = 0 de khop CHECK CK_HoaDon_tien: tongTien = tamTinh - soTienGiam)
    public HoaDon taoGioHang(Session s, KhachHang khach) {
        HoaDon gio = new HoaDon();
        gio.setKhachHang(khach);
        gio.setTamTinh(BigDecimal.ZERO);
        gio.setSoTienGiam(BigDecimal.ZERO);
        gio.setTongTien(BigDecimal.ZERO);
        gio.setTrangThai("GIO_HANG");
        s.persist(gio);          // IDENTITY nen INSERT ngay -> co maHoaDon de ghi lich su; trung gio thi unique index bao loi o day
        return gio;
    }
}

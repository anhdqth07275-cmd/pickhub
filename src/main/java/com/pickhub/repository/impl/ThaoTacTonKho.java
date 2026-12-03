package com.pickhub.repository.impl;

import com.pickhub.entity.GiuHangPos;
import com.pickhub.util.NghiepVuException;
import org.hibernate.Session;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Cac thao tac TRU / HOAN TON KHO va GHI NHO PHAN DA GIU cua gio hang POS, dung chung cho GiuTonKhoRepository,
 * HoaDonRepository (thanh toan) va HoaDonChoRepository (luu / mo / xoa hoa don cho).
 *
 * note code nhu nay nhe ban: moi ham nhan 1 Session DANG MO TRANSACTION do noi goi quan ly (ham nay KHONG commit / rollback),
 * nho vay thanh toan co the gop "chinh ton kho + them hoa don + xoa phan giu" vao DUNG 1 transaction.
 *
 * Quy tac cot loi:
 *   - TRU ton: UPDATE ... SET soLuongTon = soLuongTon - sl WHERE soLuongTon >= sl AND trangThai = 'DANG_BAN'
 *     -> dieu kien nam trong chinh cau UPDATE nen 2 may POS cung bam them san pham cuoi cung thi chi 1 may duoc, ton KHONG BAO GIO am.
 *   - Cac mat hang luon duoc xu ly theo thu tu maChiTietSanPham tang dan de 2 giao dich khoa dong theo CUNG thu tu -> tranh deadlock.
 *   - Ton ve 0 thi trangThai = HET_HANG; hoan lai ton > 0 thi HET_HANG tro lai DANG_BAN (NGUNG_BAN thi giu nguyen) - khop quy uoc he thong.
 */
final class ThaoTacTonKho {

    static final String THONG_BAO_XUNG_DOT = "Giỏ hàng vừa được thay đổi ở nơi khác, vui lòng thử lại";

    private ThaoTacTonKho() {
    }

    /** 1 dong giu doc tu database (khong phai entity de tranh bi cache cua Session lam lech sau khi UPDATE hang loat). */
    static final class DongGiu {
        final Long maGiuHang;
        final int soLuong;
        final Long maNhanVien;

        DongGiu(Long maGiuHang, int soLuong, Long maNhanVien) {
            this.maGiuHang = maGiuHang;
            this.soLuong = soLuong;
            this.maNhanVien = maNhanVien;
        }
    }

    // ==================== DOC ====================

    /** Cac dong dang giu cua 1 gio hang: maChiTietSanPham -> dong giu (da sap xep theo ma). Khoa rong thi tra rong. */
    static Map<Long, DongGiu> docGiu(Session session, String khoa) {
        Map<Long, DongGiu> ketQua = new TreeMap<Long, DongGiu>();
        if (khoa == null || khoa.isEmpty()) {
            return ketQua;
        }
        List<Object[]> ds = session.createQuery(
                "select g.maGiuHang, g.maChiTietSanPham, g.soLuong, g.maNhanVien from GiuHangPos g where g.khoaGioHang = :k", Object[].class)
                .setParameter("k", khoa).list();
        for (Object[] r : ds) {
            ketQua.put((Long) r[1], new DongGiu((Long) r[0], ((Number) r[2]).intValue(), (Long) r[3]));
        }
        return ketQua;
    }

    /** soLuongTon hien tai cua cac bien the (maChiTietSanPham -> ton). */
    static Map<Long, Integer> docTon(Session session, Collection<Long> danhSachMa) {
        Map<Long, Integer> ketQua = new TreeMap<Long, Integer>();
        if (danhSachMa == null || danhSachMa.isEmpty()) {
            return ketQua;
        }
        List<Object[]> ds = session.createQuery(
                "select c.maChiTietSanPham, c.soLuongTon from ChiTietSanPham c where c.maChiTietSanPham in (:ids)", Object[].class)
                .setParameterList("ids", danhSachMa).list();
        for (Object[] r : ds) {
            ketQua.put((Long) r[0], r[1] == null ? 0 : ((Number) r[1]).intValue());
        }
        return ketQua;
    }

    /** Gio hang dang giu thuoc nhan vien khac thi khong cho dong vao (khoa gio la ma ngau nhien, day chi la lop bao ve them). */
    static void kiemTraChuSoHuu(Map<Long, DongGiu> dangGiu, Long maNhanVien) {
        if (maNhanVien == null) {
            return;
        }
        for (DongGiu dong : dangGiu.values()) {
            if (!maNhanVien.equals(dong.maNhanVien)) {
                throw new NghiepVuException("Giỏ hàng này thuộc nhân viên khác");
            }
        }
    }

    // ==================== TRU / HOAN TON ====================

    /** Tru ton cua 1 bien the, het hang / ngung ban thi nem NghiepVuException (noi goi se rollback). */
    static void truTon(Session session, Long maChiTietSanPham, int soLuong, LocalDateTime bayGio) {
        int soDong = session.createQuery(
                "update ChiTietSanPham c set c.soLuongTon = c.soLuongTon - :sl, c.ngayCapNhat = :now "
                        + "where c.maChiTietSanPham = :id and c.soLuongTon >= :sl and c.trangThai = 'DANG_BAN'")
                .setParameter("sl", soLuong)
                .setParameter("now", bayGio)
                .setParameter("id", maChiTietSanPham)
                .executeUpdate();
        if (soDong == 0) {
            throw new NghiepVuException(thongBaoKhongDu(session, maChiTietSanPham));
        }
        // ton ve 0 thi chuyen HET_HANG de khop quy uoc cua he thong (giong luc thanh toan truoc day)
        session.createQuery("update ChiTietSanPham c set c.trangThai = 'HET_HANG' "
                + "where c.maChiTietSanPham = :id and c.soLuongTon = 0 and c.trangThai = 'DANG_BAN'")
                .setParameter("id", maChiTietSanPham).executeUpdate();
    }

    /** Hoan lai ton cho 1 bien the (giam so luong / xoa dong / huy don). Khong can dieu kien vi chi cong them. */
    static void congTon(Session session, Long maChiTietSanPham, int soLuong, LocalDateTime bayGio) {
        session.createQuery("update ChiTietSanPham c set c.soLuongTon = c.soLuongTon + :sl, c.ngayCapNhat = :now "
                + "where c.maChiTietSanPham = :id")
                .setParameter("sl", soLuong)
                .setParameter("now", bayGio)
                .setParameter("id", maChiTietSanPham)
                .executeUpdate();
        // HET_HANG co hang tro lai thi mo ban lai (NGUNG_BAN do quan ly chu dong thi KHONG dong vao)
        session.createQuery("update ChiTietSanPham c set c.trangThai = 'DANG_BAN' "
                + "where c.maChiTietSanPham = :id and c.soLuongTon > 0 and c.trangThai = 'HET_HANG'")
                .setParameter("id", maChiTietSanPham).executeUpdate();
    }

    /** Cau bao loi de hieu: chi con bao nhieu / het hang / ngung ban. */
    private static String thongBaoKhongDu(Session session, Long maChiTietSanPham) {
        List<Object[]> ds = session.createQuery(
                "select c.soLuongTon, c.trangThai, c.maHang, sp.tenSanPham from ChiTietSanPham c join c.sanPham sp "
                        + "where c.maChiTietSanPham = :id", Object[].class)
                .setParameter("id", maChiTietSanPham).list();
        if (ds.isEmpty()) {
            return "Mặt hàng không còn tồn tại trong hệ thống, vui lòng tải lại trang";
        }
        Object[] r = ds.get(0);
        int ton = r[0] == null ? 0 : ((Number) r[0]).intValue();
        String nhan = "\"" + r[3] + "\" (" + r[2] + ")";
        if ("NGUNG_BAN".equals(r[1])) {
            return nhan + " hiện không bán";
        }
        return ton <= 0 ? nhan + " đã hết hàng" : nhan + " chỉ còn " + ton + " cái";
    }

    // ==================== GIU HANG ====================

    /**
     * Dua so luong dang giu cua gio `khoa` ve dung `mongMuon` bang cach CHI chinh ton kho theo phan CHENH LECH
     * (tang -> tru them, giam -> hoan lai). KHONG dong vao cac dong GiuHangPos. Tra ve cac dong giu hien co TRUOC khi chinh.
     * Dung cho thanh toan / luu hoa don cho (cuoi cung xoa het dong giu cua gio nay).
     */
    static Map<Long, DongGiu> doiChieuTon(Session session, Long maNhanVien, String khoa, Map<Long, Integer> mongMuon, LocalDateTime bayGio) {
        Map<Long, DongGiu> dangGiu = docGiu(session, khoa);
        kiemTraChuSoHuu(dangGiu, maNhanVien);
        TreeSet<Long> tatCa = new TreeSet<Long>(dangGiu.keySet());
        tatCa.addAll(mongMuon.keySet());
        for (Long ma : tatCa) {                                    // thu tu tang dan -> tranh deadlock
            int chenh = soLuongMuon(mongMuon, ma) - (dangGiu.containsKey(ma) ? dangGiu.get(ma).soLuong : 0);
            if (chenh > 0) {
                truTon(session, ma, chenh, bayGio);
            } else if (chenh < 0) {
                congTon(session, ma, -chenh, bayGio);
            }
        }
        return dangGiu;
    }

    /**
     * DAT lai toan bo phan giu cua 1 gio ve dung `mongMuon` (ham IDEMPOTENT: goi lai nhieu lan voi cung du lieu khong tru dup):
     * chinh ton theo chenh lech + them / sua / xoa cac dong GiuHangPos. Tra ve ton CON LAI cua cac bien the lien quan.
     */
    static Map<Long, Integer> datGiu(Session session, Long maNhanVien, String khoa, Map<Long, Integer> mongMuon, LocalDateTime bayGio) {
        Map<Long, DongGiu> dangGiu = doiChieuTon(session, maNhanVien, khoa, mongMuon, bayGio);
        TreeSet<Long> tatCa = new TreeSet<Long>(dangGiu.keySet());
        tatCa.addAll(mongMuon.keySet());
        for (Long ma : tatCa) {
            int muon = soLuongMuon(mongMuon, ma);
            DongGiu cu = dangGiu.get(ma);
            if (cu == null) {
                if (muon > 0) {
                    themDongGiu(session, maNhanVien, khoa, ma, muon);
                }
            } else if (muon == 0) {
                int soDong = session.createQuery("delete from GiuHangPos g where g.maGiuHang = :id and g.soLuong = :cu")
                        .setParameter("id", cu.maGiuHang).setParameter("cu", cu.soLuong).executeUpdate();
                if (soDong == 0) {
                    throw new NghiepVuException(THONG_BAO_XUNG_DOT);
                }
            } else if (muon != cu.soLuong) {
                suaDongGiu(session, cu, muon, bayGio);
            }
        }
        // note code nhu nay nhe ban: moi lan dong bo (ke ca F5, so luong khong doi) danh dau gio con "song" de khong bi don dep qua han
        session.createQuery("update GiuHangPos g set g.ngayCapNhat = :now where g.khoaGioHang = :k")
                .setParameter("now", bayGio).setParameter("k", khoa).executeUpdate();
        return docTon(session, tatCa);
    }

    /**
     * Chuyen so luong cua 1 hoa don cho (ton DA bi tru san) sang gio hang `khoa`: chi ghi / cong don vao GiuHangPos,
     * KHONG dong vao ton kho (tru lan nua se bi tru dup).
     */
    static void chuyenSangGiu(Session session, Long maNhanVien, String khoa, Map<Long, Integer> them, LocalDateTime bayGio) {
        Map<Long, DongGiu> dangGiu = docGiu(session, khoa);
        kiemTraChuSoHuu(dangGiu, maNhanVien);
        for (Map.Entry<Long, Integer> e : new TreeMap<Long, Integer>(them).entrySet()) {
            if (e.getValue() == null || e.getValue() <= 0) {
                continue;
            }
            DongGiu cu = dangGiu.get(e.getKey());
            if (cu == null) {
                themDongGiu(session, maNhanVien, khoa, e.getKey(), e.getValue());
            } else {
                suaDongGiu(session, cu, cu.soLuong + e.getValue(), bayGio);
            }
        }
    }

    /** Xoa moi dong giu cua 1 gio (sau khi da thanh toan / chuyen thanh hoa don cho): ton da duoc tru dung roi nen KHONG hoan ton. */
    static void xoaGiu(Session session, String khoa) {
        if (khoa == null || khoa.isEmpty()) {
            return;
        }
        session.createQuery("delete from GiuHangPos g where g.khoaGioHang = :k").setParameter("k", khoa).executeUpdate();
    }

    private static void themDongGiu(Session session, Long maNhanVien, String khoa, Long maChiTietSanPham, int soLuong) {
        GiuHangPos moi = new GiuHangPos();
        moi.setKhoaGioHang(khoa);
        moi.setMaNhanVien(maNhanVien);
        moi.setMaChiTietSanPham(maChiTietSanPham);
        moi.setSoLuong(soLuong);
        session.persist(moi);
    }

    /** Sua so luong co so sanh voi gia tri da doc (compare-and-set): neu may khac vua sua dong nay thi bao thu lai, khong ghi de. */
    private static void suaDongGiu(Session session, DongGiu cu, int soLuongMoi, LocalDateTime bayGio) {
        int soDong = session.createQuery("update GiuHangPos g set g.soLuong = :moi, g.ngayCapNhat = :now "
                + "where g.maGiuHang = :id and g.soLuong = :cu")
                .setParameter("moi", soLuongMoi).setParameter("now", bayGio)
                .setParameter("id", cu.maGiuHang).setParameter("cu", cu.soLuong).executeUpdate();
        if (soDong == 0) {
            throw new NghiepVuException(THONG_BAO_XUNG_DOT);
        }
    }

    private static int soLuongMuon(Map<Long, Integer> mongMuon, Long ma) {
        Integer v = mongMuon.get(ma);
        return v == null || v < 0 ? 0 : v;
    }
}

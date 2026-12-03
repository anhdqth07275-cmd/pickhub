package com.pickhub.repository.impl;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.HoaDonChoMoLaiDTO;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;
import com.pickhub.entity.KhachHang;
import com.pickhub.entity.NhanVien;
import com.pickhub.entity.PhieuGiamGia;
import com.pickhub.repository.IHoaDonChoRepository;
import com.pickhub.util.NghiepVuException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class HoaDonChoRepository extends BaseRepository implements IHoaDonChoRepository {

    private static final String KHACH_LE_MAC_DINH = "Khách lẻ";
    private static final String SDT_MAC_DINH = "0000000000";
    private static final String THONG_BAO_KHONG_CON = "Hóa đơn chờ không còn tồn tại (có thể đã được mở lại hoặc xóa ở quầy khác)";

    @Override
    public HoaDon luuHoaDonCho(HoaDon hoaDon, List<HoaDonChiTiet> danhSachDong, Long maNhanVien, String khoaGioHang) {
        Map<Long, Integer> canGiu = new TreeMap<Long, Integer>();
        for (HoaDonChiTiet dong : danhSachDong) {
            Integer daCo = canGiu.get(dong.getMaChiTietSanPham());
            canGiu.put(dong.getMaChiTietSanPham(), (daCo == null ? 0 : daCo) + dong.getSoLuong());
        }
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            LocalDateTime bayGio = LocalDateTime.now();

            // ---- 1. doi chieu ton voi phan gio dang giu (thuong khong doi gi; neu lech thi chi tru / hoan phan chenh lech) ----
            ThaoTacTonKho.doiChieuTon(session, maNhanVien, khoaGioHang, canGiu, bayGio);

            // ---- 2. them hoa don cho (gan cac doi tuong lien quan lay tu CHINH session nay) ----
            hoaDon.setKhachHang(session.get(KhachHang.class, hoaDon.getKhachHang().getMaKhachHang()));
            hoaDon.setNhanVienXacNhan(session.get(NhanVien.class, maNhanVien));      // luu thu ngan lap hoa don cho de biet ai la chu
            if (hoaDon.getPhieuGiamGia() != null) {
                hoaDon.setPhieuGiamGia(session.get(PhieuGiamGia.class, hoaDon.getPhieuGiamGia().getMaPhieuGiamGia()));
            }
            session.persist(hoaDon);

            // ---- 3. cac dong chi tiet ----
            for (HoaDonChiTiet dong : danhSachDong) {
                dong.setMaHoaDon(hoaDon.getMaHoaDon());
                session.persist(dong);
            }

            // ---- 4. bo dong giu cua gio: ton van bi tru, tu nay "chu" cua phan ton do la hoa don cho ----
            ThaoTacTonKho.xoaGiu(session, khoaGioHang);

            giaoDich.commit();
            return hoaDon;
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    @Override
    public List<HoaDon> timHoaDonCho(Long maNhanVien) {
        String hql = "select h from HoaDon h where h.kenhBan = 'TAI_QUAY' and h.trangThai = 'CHO_THANH_TOAN'"
                + (maNhanVien != null ? " and h.nhanVienXacNhan.maNhanVien = :nv" : "") + " order by h.ngayDatHang desc";
        Session session = moSession();
        try {
            org.hibernate.query.Query<HoaDon> query = session.createQuery(hql, HoaDon.class);
            if (maNhanVien != null) {
                query.setParameter("nv", maNhanVien);
            }
            return query.list();
        } finally {
            session.close();
        }
    }

    @Override
    public Map<Long, long[]> thongKeDong(Collection<Long> danhSachMaHoaDon) {
        Map<Long, long[]> ketQua = new HashMap<Long, long[]>();
        if (danhSachMaHoaDon == null || danhSachMaHoaDon.isEmpty()) {
            return ketQua;
        }
        Session session = moSession();
        try {
            List<Object[]> ds = session.createQuery("select d.maHoaDon, count(d), sum(d.soLuong) from HoaDonChiTiet d "
                    + "where d.maHoaDon in (:ids) group by d.maHoaDon", Object[].class)
                    .setParameterList("ids", danhSachMaHoaDon).list();
            for (Object[] r : ds) {
                ketQua.put((Long) r[0], new long[]{((Number) r[1]).longValue(), r[2] == null ? 0 : ((Number) r[2]).longValue()});
            }
            return ketQua;
        } finally {
            session.close();
        }
    }

    /**
     * MO LAI: doc hoa don + dong -> XOA hoa don cho (dong truoc, hoa don sau) -> chuyen so luong sang GiuHangPos cua gio moi.
     * note code nhu nay nhe ban: viec XOA dong dong vai tro "chiem" hoa don: 2 may cung bam Mo lai thi may den sau xoa duoc 0 dong
     * -> bao loi va rollback, nen phan ton khong bi chuyen sang gio 2 lan.
     */
    @Override
    public HoaDonChoMoLaiDTO moLaiHoaDonCho(Long maNhanVien, boolean laQuanLy, Long maHoaDon, String khoaMoi) {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            HoaDon hoaDon = docHoaDonCho(session, maNhanVien, laQuanLy, maHoaDon);
            List<HoaDonChiTiet> dong = session.createQuery("from HoaDonChiTiet d where d.maHoaDon = :id order by d.maChiTietSanPham", HoaDonChiTiet.class)
                    .setParameter("id", maHoaDon).list();

            HoaDonChoMoLaiDTO ketQua = new HoaDonChoMoLaiDTO();
            ketQua.setTenKhach(KHACH_LE_MAC_DINH.equals(hoaDon.getTenNguoiNhan()) || hoaDon.getTenNguoiNhan() == null ? "" : hoaDon.getTenNguoiNhan());
            ketQua.setSoDienThoai(SDT_MAC_DINH.equals(hoaDon.getSoDienThoaiNguoiNhan()) || hoaDon.getSoDienThoaiNguoiNhan() == null ? "" : hoaDon.getSoDienThoaiNguoiNhan());
            ketQua.setGhiChu(hoaDon.getGhiChu() == null ? "" : hoaDon.getGhiChu());
            ketQua.setMaGiamGia(hoaDon.getPhieuGiamGia() == null || hoaDon.getPhieuGiamGia().getMaGiamGia() == null ? "" : hoaDon.getPhieuGiamGia().getMaGiamGia());
            Map<Long, Integer> them = new TreeMap<Long, Integer>();
            List<DongBanDTO> dongBan = new ArrayList<DongBanDTO>();
            for (HoaDonChiTiet d : dong) {
                Integer daCo = them.get(d.getMaChiTietSanPham());
                them.put(d.getMaChiTietSanPham(), (daCo == null ? 0 : daCo) + d.getSoLuong());
            }
            for (Map.Entry<Long, Integer> e : them.entrySet()) {
                dongBan.add(new DongBanDTO(e.getKey(), e.getValue()));
            }
            ketQua.setDong(dongBan);

            session.clear();                                         // thoat khoi cac entity da doc truoc khi xoa hang loat
            xoaHoaDonChoVaDong(session, maHoaDon, dong.size());
            ThaoTacTonKho.chuyenSangGiu(session, maNhanVien, khoaMoi, them, LocalDateTime.now());

            giaoDich.commit();
            return ketQua;
        } catch (ConstraintViolationException loi) {
            hoanTac(giaoDich);
            throw new NghiepVuException(ThaoTacTonKho.THONG_BAO_XUNG_DOT);
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    /** HUY hoa don cho: xoa dong + hoa don (chiem), roi HOAN ton dung so luong da giu. */
    @Override
    public void xoaHoaDonCho(Long maNhanVien, boolean laQuanLy, Long maHoaDon) {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            docHoaDonCho(session, maNhanVien, laQuanLy, maHoaDon);
            List<HoaDonChiTiet> dong = session.createQuery("from HoaDonChiTiet d where d.maHoaDon = :id order by d.maChiTietSanPham", HoaDonChiTiet.class)
                    .setParameter("id", maHoaDon).list();
            Map<Long, Integer> hoan = new TreeMap<Long, Integer>();
            for (HoaDonChiTiet d : dong) {
                Integer daCo = hoan.get(d.getMaChiTietSanPham());
                hoan.put(d.getMaChiTietSanPham(), (daCo == null ? 0 : daCo) + d.getSoLuong());
            }

            session.clear();
            xoaHoaDonChoVaDong(session, maHoaDon, dong.size());     // chiem truoc, thanh cong moi hoan ton -> khong bao gio hoan 2 lan
            LocalDateTime bayGio = LocalDateTime.now();
            for (Map.Entry<Long, Integer> e : hoan.entrySet()) {     // TreeMap: theo ma tang dan
                ThaoTacTonKho.congTon(session, e.getKey(), e.getValue(), bayGio);
            }
            giaoDich.commit();
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    /** Doc hoa don cho + kiem tra dung loai / dung chu. Khong co hoac da bi xu ly roi thi bao loi nghiep vu. */
    private HoaDon docHoaDonCho(Session session, Long maNhanVien, boolean laQuanLy, Long maHoaDon) {
        HoaDon hoaDon = maHoaDon == null ? null : session.get(HoaDon.class, maHoaDon);
        if (hoaDon == null || !"TAI_QUAY".equals(hoaDon.getKenhBan()) || !"CHO_THANH_TOAN".equals(hoaDon.getTrangThai())) {
            throw new NghiepVuException(THONG_BAO_KHONG_CON);
        }
        if (!laQuanLy && hoaDon.getNhanVienXacNhan() != null && !maNhanVien.equals(hoaDon.getNhanVienXacNhan().getMaNhanVien())) {
            throw new NghiepVuException("Hóa đơn chờ này do nhân viên khác lập, chỉ quản lý mới thao tác được");
        }
        return hoaDon;
    }

    /** Xoa cac dong roi xoa hoa don cho. So dong xoa duoc khong khop (may khac vua xu ly) thi nem loi de rollback. */
    private void xoaHoaDonChoVaDong(Session session, Long maHoaDon, int soDongDaDoc) {
        int soDong = session.createQuery("delete from HoaDonChiTiet d where d.maHoaDon = :id").setParameter("id", maHoaDon).executeUpdate();
        int soHoaDon = session.createQuery("delete from HoaDon h where h.maHoaDon = :id and h.trangThai = 'CHO_THANH_TOAN'")
                .setParameter("id", maHoaDon).executeUpdate();
        if (soDong != soDongDaDoc || soHoaDon != 1) {
            throw new NghiepVuException(THONG_BAO_KHONG_CON);
        }
    }
}

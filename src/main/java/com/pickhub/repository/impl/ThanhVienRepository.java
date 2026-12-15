package com.pickhub.repository.impl;

import com.pickhub.dto.QuyTacDiem;
import com.pickhub.entity.CauHinhHang;
import com.pickhub.entity.CauHinhHeThong;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;
import com.pickhub.entity.KhachHang;
import com.pickhub.entity.LichSuDiem;
import com.pickhub.entity.LichSuHang;
import com.pickhub.entity.PhieuGiamGia;
import com.pickhub.entity.ViVoucherKhach;
import com.pickhub.repository.IThanhVienRepository;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.ThanhVienUtil;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ThanhVienRepository extends BaseRepository implements IThanhVienRepository {

    private static final String EMAIL_KHACH_LE = "khachle@pickhub.local";

    // =====================================================================
    // 1. TIM / TAO KHACH
    // =====================================================================
    @Override
    public List<KhachHang> timKiem(String tuKhoa, int gioiHan) {
        Session session = moSession();
        try {
            String tk = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase();
            if (tk.isEmpty()) {
                // chua go gi: tra cac khach moi cap nhat de thu ngan chon nhanh
                return session.createQuery("from KhachHang k where k.thuDienTu <> :khachLe order by k.ngayCapNhat desc", KhachHang.class)
                        .setParameter("khachLe", EMAIL_KHACH_LE).setMaxResults(gioiHan).list();
            }
            return session.createQuery("from KhachHang k where k.thuDienTu <> :khachLe and (k.soDienThoai like :tk or lower(k.hoTen) like :tk "
                    + "or lower(k.maTheTichDiem) like :tk) order by k.hoTen", KhachHang.class)
                    .setParameter("khachLe", EMAIL_KHACH_LE).setParameter("tk", "%" + tk + "%").setMaxResults(gioiHan).list();
        } finally {
            session.close();
        }
    }

    @Override
    public KhachHang timTheoId(Long maKhachHang) {
        Session session = moSession();
        try {
            return session.get(KhachHang.class, maKhachHang);
        } finally {
            session.close();
        }
    }

    @Override
    public KhachHang timTheoSoDienThoai(String soDienThoai) {
        Session session = moSession();
        try {
            return session.createQuery("from KhachHang k where k.soDienThoai = :sdt", KhachHang.class)
                    .setParameter("sdt", soDienThoai).uniqueResult();
        } finally {
            session.close();
        }
    }

    @Override
    public KhachHang taoKhachNhanh(KhachHang khachHang) {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            session.persist(khachHang);
            session.flush();                                   // de co ma khach (IDENTITY) roi moi sinh ma the
            // note code nhu nay nhe ban: ma the tich diem = PH + ma khach 8 chu so (vd PH00000016) - duy nhat vi dua tren khoa chinh
            khachHang.setMaTheTichDiem("PH" + String.format("%08d", khachHang.getMaKhachHang()));
            giaoDich.commit();
            return khachHang;
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    // =====================================================================
    // 2. CAU HINH HANG + GIA TRI 1 DIEM
    // =====================================================================
    @Override
    public List<CauHinhHang> layCauHinhHang() {
        Session session = moSession();
        try {
            return session.createQuery("from CauHinhHang c order by c.tongChiTieuTu", CauHinhHang.class).list();
        } finally {
            session.close();
        }
    }

    @Override
    public BigDecimal layGiaTriMotDiem() {
        Session session = moSession();
        try {
            CauHinhHeThong c = session.get(CauHinhHeThong.class, ThanhVienUtil.KHOA_GIA_TRI_DIEM);
            if (c == null) {
                return ThanhVienUtil.GIA_TRI_DIEM_MAC_DINH;
            }
            try {
                BigDecimal giaTri = new BigDecimal(c.getGiaTri().trim());
                return giaTri.signum() > 0 ? giaTri : ThanhVienUtil.GIA_TRI_DIEM_MAC_DINH;
            } catch (NumberFormatException loi) {
                return ThanhVienUtil.GIA_TRI_DIEM_MAC_DINH;
            }
        } finally {
            session.close();
        }
    }

    @Override
    public void luuCauHinh(List<CauHinhHang> danhSachHang, QuyTacDiem quyTac) {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            for (CauHinhHang moi : danhSachHang) {
                CauHinhHang cu = session.get(CauHinhHang.class, moi.getHang());
                if (cu == null) {
                    throw new NghiepVuException("Không tìm thấy hạng " + moi.getHang());
                }
                cu.setTongChiTieuTu(moi.getTongChiTieuTu());
                cu.setTyLeTichDiem(moi.getTyLeTichDiem());
            }
            luuThamSo(session, ThanhVienUtil.KHOA_GIA_TRI_DIEM, quyTac.getGiaTriDiem().toPlainString(), "1 điểm tích lũy quy đổi được bao nhiêu đồng");
            luuThamSo(session, ThanhVienUtil.KHOA_DIEM_TOI_THIEU, String.valueOf(quyTac.getDiemToiThieu()), "Số điểm tối thiểu được phép tiêu");
            luuThamSo(session, ThanhVienUtil.KHOA_TY_LE_TOI_DA, String.valueOf(quyTac.getTyLeToiDa()), "% tiền hàng tối đa được trả bằng điểm");
            giaoDich.commit();
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    private void luuThamSo(Session session, String khoa, String giaTri, String moTa) {
        CauHinhHeThong c = session.get(CauHinhHeThong.class, khoa);
        if (c == null) {
            c = new CauHinhHeThong();
            c.setKhoa(khoa);
            c.setMoTa(moTa);
            c.setGiaTri(giaTri);
            session.persist(c);
        } else {
            c.setGiaTri(giaTri);
        }
    }

    @Override
    public QuyTacDiem layQuyTacDiem() {
        BigDecimal giaTri = layGiaTriMotDiem();
        Session session = moSession();
        try {
            return new QuyTacDiem(giaTri,
                    docSoNguyen(session, ThanhVienUtil.KHOA_DIEM_TOI_THIEU, ThanhVienUtil.DIEM_TOI_THIEU_MAC_DINH),
                    Math.min(100, docSoNguyen(session, ThanhVienUtil.KHOA_TY_LE_TOI_DA, ThanhVienUtil.TY_LE_TOI_DA_MAC_DINH)));
        } finally {
            session.close();
        }
    }

    private int docSoNguyen(Session session, String khoa, int macDinh) {
        CauHinhHeThong c = session.get(CauHinhHeThong.class, khoa);
        if (c == null) {
            return macDinh;
        }
        try {
            return Math.max(0, Integer.parseInt(c.getGiaTri().trim()));
        } catch (NumberFormatException loi) {
            return macDinh;
        }
    }

    @Override
    public KhachHang layHoacTaoVangLai() {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            List<KhachHang> ds = session.createQuery("from KhachHang k where k.thuDienTu = :email or k.soDienThoai = :sdt order by k.maKhachHang", KhachHang.class)
                    .setParameter("email", ThanhVienUtil.EMAIL_VANG_LAI).setParameter("sdt", ThanhVienUtil.SDT_VANG_LAI).list();
            KhachHang k;
            if (ds.isEmpty()) {
                k = new KhachHang();
                k.setThuDienTu(ThanhVienUtil.EMAIL_VANG_LAI);
                k.setSoDienThoai(ThanhVienUtil.SDT_VANG_LAI);
                k.setHoTen(ThanhVienUtil.TEN_VANG_LAI);
                k.setMatKhauMaHoa(ThanhVienUtil.MAT_KHAU_KHOA);
                k.setTrangThai("KHOA");
                k.setLyDoKhoa("Tài khoản hệ thống dùng cho bán tại quầy");
                k.setNgayKhoa(LocalDateTime.now());
                k.setSoLanDangNhapSai(0);
                session.persist(k);
            } else {
                k = ds.get(0);
                k.setHoTen(ThanhVienUtil.TEN_VANG_LAI);     // ban cu ten la "Khach le tai quay"
            }
            giaoDich.commit();
            return k;
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    // =====================================================================
    // 3. DU LIEU MAN HINH CUSTOMER 360
    // =====================================================================
    @Override
    public List<HoaDon> layHoaDonCuaKhach(Long maKhachHang) {
        return layHoaDonCuaKhach(maKhachHang, null, null);
    }

    /** Them dieu kien khoang thoi gian vao HQL (cot = ten truong ngay, vi du "h.ngayDatHang"). */
    private static String dieuKienKhoang(String cot, LocalDateTime tu, LocalDateTime den) {
        StringBuilder sb = new StringBuilder();
        if (tu != null) {
            sb.append(" and ").append(cot).append(" >= :tu");
        }
        if (den != null) {
            sb.append(" and ").append(cot).append(" <= :den");
        }
        return sb.toString();
    }

    private static <T> org.hibernate.query.Query<T> ganKhoang(org.hibernate.query.Query<T> q, LocalDateTime tu, LocalDateTime den) {
        if (tu != null) {
            q.setParameter("tu", tu);
        }
        if (den != null) {
            q.setParameter("den", den);
        }
        return q;
    }

    @Override
    public List<HoaDon> layHoaDonCuaKhach(Long maKhachHang, LocalDateTime tu, LocalDateTime den) {
        Session session = moSession();
        try {
            // note code nhu nay nhe ban: chi lay don da HOAN_THANH (khong lay gio hang / hoa don cho / don huy)
            String hql = "from HoaDon h where h.khachHang.maKhachHang = :id and h.trangThai = 'HOAN_THANH'"
                    + dieuKienKhoang("h.ngayDatHang", tu, den) + " order by h.ngayDatHang desc, h.maHoaDon desc";
            return ganKhoang(session.createQuery(hql, HoaDon.class).setParameter("id", maKhachHang), tu, den).list();
        } finally {
            session.close();
        }
    }

    @Override
    public Map<Long, List<HoaDonChiTiet>> layDongTheoHoaDon(List<Long> danhSachMaHoaDon) {
        Map<Long, List<HoaDonChiTiet>> ketQua = new HashMap<Long, List<HoaDonChiTiet>>();
        if (danhSachMaHoaDon == null || danhSachMaHoaDon.isEmpty()) {
            return ketQua;
        }
        Session session = moSession();
        try {
            List<HoaDonChiTiet> dong = session.createQuery("from HoaDonChiTiet d where d.maHoaDon in (:ids) order by d.maHoaDonChiTiet", HoaDonChiTiet.class)
                    .setParameterList("ids", danhSachMaHoaDon).list();
            for (HoaDonChiTiet d : dong) {
                List<HoaDonChiTiet> ds = ketQua.get(d.getMaHoaDon());
                if (ds == null) {
                    ds = new ArrayList<HoaDonChiTiet>();
                    ketQua.put(d.getMaHoaDon(), ds);
                }
                ds.add(d);
            }
            return ketQua;
        } finally {
            session.close();
        }
    }

    @Override
    public Object[] thongKeKhach(Long maKhachHang) {
        return thongKeKhach(maKhachHang, null, null);
    }

    @Override
    public Object[] thongKeKhach(Long maKhachHang, LocalDateTime tu, LocalDateTime den) {
        Session session = moSession();
        try {
            String hql = "select count(h), sum(h.tongTien), max(h.ngayDatHang) from HoaDon h "
                    + "where h.khachHang.maKhachHang = :id and h.trangThai = 'HOAN_THANH'" + dieuKienKhoang("h.ngayDatHang", tu, den);
            return ganKhoang(session.createQuery(hql, Object[].class).setParameter("id", maKhachHang), tu, den).uniqueResult();
        } finally {
            session.close();
        }
    }

    @Override
    public List<LichSuDiem> layLichSuDiem(Long maKhachHang) {
        return layLichSuDiem(maKhachHang, null, null);
    }

    @Override
    public List<LichSuDiem> layLichSuDiem(Long maKhachHang, LocalDateTime tu, LocalDateTime den) {
        Session session = moSession();
        try {
            String hql = "from LichSuDiem l where l.maKhachHang = :id" + dieuKienKhoang("l.ngayTao", tu, den) + " order by l.ngayTao desc, l.maLichSuDiem desc";
            return ganKhoang(session.createQuery(hql, LichSuDiem.class).setParameter("id", maKhachHang), tu, den).list();
        } finally {
            session.close();
        }
    }

    @Override
    public List<LichSuHang> layLichSuHang(Long maKhachHang) {
        return layLichSuHang(maKhachHang, null, null);
    }

    @Override
    public List<LichSuHang> layLichSuHang(Long maKhachHang, LocalDateTime tu, LocalDateTime den) {
        Session session = moSession();
        try {
            String hql = "from LichSuHang l where l.maKhachHang = :id" + dieuKienKhoang("l.ngayTao", tu, den) + " order by l.ngayTao desc, l.maLichSuHang desc";
            return ganKhoang(session.createQuery(hql, LichSuHang.class).setParameter("id", maKhachHang), tu, den).list();
        } finally {
            session.close();
        }
    }

    @Override
    public List<ViVoucherKhach> layToanBoVi(Long maKhachHang) {
        return layToanBoVi(maKhachHang, null, null);
    }

    @Override
    public List<ViVoucherKhach> layToanBoVi(Long maKhachHang, LocalDateTime tu, LocalDateTime den) {
        Session session = moSession();
        try {
            String hql = "from ViVoucherKhach v join fetch v.phieuGiamGia where v.maKhachHang = :id" + dieuKienKhoang("v.ngayDoi", tu, den) + " order by v.ngayDoi desc";
            return ganKhoang(session.createQuery(hql, ViVoucherKhach.class).setParameter("id", maKhachHang), tu, den).list();
        } finally {
            session.close();
        }
    }

    // =====================================================================
    // 4. VOUCHER + VI
    // =====================================================================
    @Override
    public List<ViVoucherKhach> layViChuaDung(Long maKhachHang) {
        Session session = moSession();
        try {
            return session.createQuery("from ViVoucherKhach v join fetch v.phieuGiamGia where v.maKhachHang = :id and v.trangThai = 'CHUA_DUNG' order by v.ngayDoi", ViVoucherKhach.class)
                    .setParameter("id", maKhachHang).list();
        } finally {
            session.close();
        }
    }

    @Override
    public ViVoucherKhach timViChuaDung(Long maKhachHang, Long maPhieu) {
        Session session = moSession();
        try {
            List<ViVoucherKhach> ds = session.createQuery("from ViVoucherKhach v where v.maKhachHang = :kh and v.phieuGiamGia.maPhieuGiamGia = :p "
                    + "and v.trangThai = 'CHUA_DUNG' order by v.maViVoucher", ViVoucherKhach.class)
                    .setParameter("kh", maKhachHang).setParameter("p", maPhieu).setMaxResults(1).list();
            return ds.isEmpty() ? null : ds.get(0);
        } finally {
            session.close();
        }
    }

    @Override
    public int demLuotDungPhieu(Long maPhieu, Long maKhachHang) {
        Session session = moSession();
        try {
            Long so = session.createQuery("select count(s) from SuDungPhieuGiamGia s where s.phieuGiamGia.maPhieuGiamGia = :p "
                    + "and s.khachHang.maKhachHang = :kh and s.trangThai = 'DA_SU_DUNG'", Long.class)
                    .setParameter("p", maPhieu).setParameter("kh", maKhachHang).uniqueResult();
            return so == null ? 0 : so.intValue();
        } finally {
            session.close();
        }
    }

    @Override
    public List<PhieuGiamGia> layVoucherDoiDiem(LocalDateTime bayGio) {
        Session session = moSession();
        try {
            return session.createQuery("from PhieuGiamGia p where p.diemCanDoi > 0 and p.trangThai = 'DANG_CHAY' "
                    + "and p.ngayBatDau <= :bayGio and p.ngayKetThuc >= :bayGio "
                    + "and (p.gioiHanSuDung is null or p.soLanDaSuDung < p.gioiHanSuDung) order by p.diemCanDoi, p.maPhieuGiamGia", PhieuGiamGia.class)
                    .setParameter("bayGio", bayGio).list();
        } finally {
            session.close();
        }
    }

    @Override
    public ViVoucherKhach doiDiemLayVoucher(Long maKhachHang, Long maPhieu) {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            LocalDateTime bayGio = LocalDateTime.now();

            // note code nhu nay nhe ban: KHOA dong khach (UPDLOCK) -> 2 may POS doi diem cung luc cho cung 1 khach se xep hang, khong bao gio am diem
            KhachHang khach = session.get(KhachHang.class, maKhachHang, LockMode.PESSIMISTIC_WRITE);
            if (khach == null) {
                throw new NghiepVuException("Không tìm thấy khách hàng");
            }
            if (ThanhVienUtil.laVangLai(khach)) {
                throw new NghiepVuException("Khách vãng lai không được đổi điểm");
            }
            PhieuGiamGia phieu = session.get(PhieuGiamGia.class, maPhieu);
            if (phieu == null || phieu.getDiemCanDoi() == null || phieu.getDiemCanDoi() <= 0) {
                throw new NghiepVuException("Voucher này không cho đổi bằng điểm");
            }
            // chi doi voucher DANG CHAY, trong han, con luot
            if (!"DANG_CHAY".equals(phieu.getTrangThai()) || bayGio.isBefore(phieu.getNgayBatDau()) || bayGio.isAfter(phieu.getNgayKetThuc())) {
                throw new NghiepVuException("Voucher hiện không còn đang chạy");
            }
            if (phieu.getGioiHanSuDung() != null && phieu.getSoLanDaSuDung() >= phieu.getGioiHanSuDung()) {
                throw new NghiepVuException("Voucher đã hết lượt sử dụng");
            }

            int diemCan = phieu.getDiemCanDoi();
            int diemCo = khach.getDiemHienTai() == null ? 0 : khach.getDiemHienTai();
            if (diemCo < diemCan) {
                throw new NghiepVuException("Khách chưa đủ điểm: cần " + diemCan + " điểm, hiện có " + diemCo + " điểm");
            }

            // tru diem ngay + ghi sao ke
            int diemSau = diemCo - diemCan;
            khach.setDiemHienTai(diemSau);

            LichSuDiem lichSu = new LichSuDiem();
            lichSu.setMaKhachHang(maKhachHang);
            lichSu.setLoai(ThanhVienUtil.POINT_EXCHANGE_VOUCHER);
            lichSu.setSoDiem(-diemCan);
            lichSu.setDiemSauGiaoDich(diemSau);
            lichSu.setMaPhieuGiamGia(maPhieu);
            lichSu.setGhiChu("Đổi điểm lấy voucher " + phieu.getMaGiamGia());
            lichSu.setNgayTao(bayGio);
            session.persist(lichSu);

            // cap voucher vao vi cua khach
            ViVoucherKhach vi = new ViVoucherKhach();
            vi.setMaKhachHang(maKhachHang);
            vi.setPhieuGiamGia(phieu);
            vi.setDiemDaDung(diemCan);
            vi.setTrangThai("CHUA_DUNG");
            vi.setNgayDoi(bayGio);
            session.persist(vi);

            giaoDich.commit();
            return vi;
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }
}

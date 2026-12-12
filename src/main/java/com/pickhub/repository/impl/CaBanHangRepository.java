package com.pickhub.repository.impl;

import com.pickhub.dto.SoLieuCaDTO;
import com.pickhub.entity.CaBanHang;
import com.pickhub.entity.PhieuThuChi;
import com.pickhub.repository.ICaBanHangRepository;
import com.pickhub.util.NghiepVuException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CaBanHangRepository extends BaseRepository implements ICaBanHangRepository {

    @Override
    public CaBanHang timCaDangMo(Long maNhanVien) {
        if (maNhanVien == null) {
            return null;
        }
        Session session = moSession();
        try {
            return session.createQuery("from CaBanHang c where c.maNhanVien = :nv and c.trangThai = 'MO'", CaBanHang.class)
                    .setParameter("nv", maNhanVien).uniqueResult();
        } finally {
            session.close();
        }
    }

    @Override
    public CaBanHang timCaDangMoCuaHang() {
        Session session = moSession();
        try {
            // note code nhu nay nhe ban: nhan vien KHONG tu mo ca, ho ban duoi ca ma quan ly / quan tri da mo => lay ca MO moi nhat cua cua hang
            return session.createQuery("from CaBanHang c where c.trangThai = 'MO' order by c.ngayMoCa desc, c.maCaBanHang desc", CaBanHang.class)
                    .setMaxResults(1).uniqueResult();
        } finally {
            session.close();
        }
    }

    @Override
    public CaBanHang timCaTheoId(Long maCa) {
        if (maCa == null) {
            return null;
        }
        Session session = moSession();
        try {
            return session.get(CaBanHang.class, maCa);
        } finally {
            session.close();
        }
    }

    @Override
    public CaBanHang themCa(CaBanHang ca) {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            session.persist(ca);
            giaoDich.commit();
            return ca;
        } catch (ConstraintViolationException loi) {
            // note code nhu nay nhe ban: unique index UX_CaBanHang_dangMo chan 2 ca MO cua cung 1 nhan vien (vd bam "Mo ca" 2 lan cung luc)
            hoanTac(giaoDich);
            throw new NghiepVuException("Bạn đang có ca chưa chốt, không thể mở thêm ca mới");
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    @Override
    public void themPhieuThuChi(PhieuThuChi phieu) {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            session.persist(phieu);
            giaoDich.commit();
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    @Override
    public SoLieuCaDTO tinhSoLieu(Long maCa) {
        Session session = moSession();
        try {
            // note code nhu nay nhe ban: chi tinh hoa don TAI QUAY da HOAN_THANH thuoc ca nay (don huy / hoa don cho khong vao doanh thu)
            BigDecimal doanhThu = session.createQuery("select sum(h.tongTien) from HoaDon h "
                    + "where h.maCaBanHang = :id and h.kenhBan = 'TAI_QUAY' and h.trangThai = 'HOAN_THANH'", BigDecimal.class)
                    .setParameter("id", maCa).uniqueResult();

            // note code nhu nay nhe ban: soTien cua dong TIEN_MAT DA TRU tien thua nen cong thang vao ket duoc
            BigDecimal tienMat = BigDecimal.ZERO;
            BigDecimal chuyenKhoan = BigDecimal.ZERO;
            BigDecimal the = BigDecimal.ZERO;                   // rieng the (nam trong chuyenKhoan)
            List<Object[]> theoHinhThuc = session.createQuery("select t.phuongThuc, sum(t.soTien) from ChiTietThanhToanHoaDon t, HoaDon h "
                    + "where h.maHoaDon = t.maHoaDon and h.maCaBanHang = :id and h.kenhBan = 'TAI_QUAY' and h.trangThai = 'HOAN_THANH' "
                    + "group by t.phuongThuc", Object[].class).setParameter("id", maCa).list();
            for (Object[] dong : theoHinhThuc) {
                BigDecimal soTien = (BigDecimal) dong[1];
                if ("TIEN_MAT".equals(dong[0])) {
                    tienMat = tienMat.add(soTien);
                } else {
                    chuyenKhoan = chuyenKhoan.add(soTien);      // CHUYEN_KHOAN + THE
                    if ("THE".equals(dong[0])) {
                        the = the.add(soTien);
                    }
                }
            }

            BigDecimal tongThu = BigDecimal.ZERO;
            BigDecimal tongChi = BigDecimal.ZERO;
            BigDecimal thuKhac = BigDecimal.ZERO;
            BigDecimal chiKhac = BigDecimal.ZERO;
            // note code nhu nay nhe ban: phieu thu/chi TIEN MAT moi vao cong thuc ket (tongThu / tongChi).
            //   Phieu chuyen khoan / the nam ngoai ket nen tach ra thuKhac / chiKhac, chi dung de bao cao
            List<Object[]> thuChi = session.createQuery("select p.loai, p.phuongThuc, sum(p.soTien) from PhieuThuChi p "
                    + "where p.maCaBanHang = :id group by p.loai, p.phuongThuc", Object[].class).setParameter("id", maCa).list();
            for (Object[] dong : thuChi) {
                boolean tienMatPhieu = "TIEN_MAT".equals(dong[1]);
                BigDecimal soTien = (BigDecimal) dong[2];
                if ("THU".equals(dong[0])) {
                    if (tienMatPhieu) { tongThu = tongThu.add(soTien); } else { thuKhac = thuKhac.add(soTien); }
                } else {
                    if (tienMatPhieu) { tongChi = tongChi.add(soTien); } else { chiKhac = chiKhac.add(soTien); }
                }
            }
            // note code nhu nay nhe ban: tien thua tra khach DA LUU tren hoa don luc thanh toan thanh cong (HoaDon.tienThua).
            //   Chi cong hoa don co tien thua > 0 (hoa don khong thoi lai thi bo qua), chi lay hoa don tai quay HOAN_THANH thuoc ca nay
            BigDecimal tienThua = session.createQuery("select sum(h.tienThua) from HoaDon h "
                    + "where h.maCaBanHang = :id and h.kenhBan = 'TAI_QUAY' and h.trangThai = 'HOAN_THANH' and h.tienThua > 0", BigDecimal.class)
                    .setParameter("id", maCa).uniqueResult();
            BigDecimal thuaSach = tienThua == null ? BigDecimal.ZERO : tienThua;
            // note code nhu nay nhe ban: tien mat khach DUA = doanh thu tien mat (da tru thua) + tien thua da tra lai
            return new SoLieuCaDTO(doanhThu == null ? BigDecimal.ZERO : doanhThu, tienMat, chuyenKhoan, tongThu, tongChi,
                    thuaSach, tienMat.add(thuaSach), the, thuKhac, chiKhac);
        } finally {
            session.close();
        }
    }

    @Override
    public boolean dongCa(CaBanHang ca) {
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            LocalDateTime bayGio = LocalDateTime.now();
            // note code nhu nay nhe ban: dieu kien trangThai = 'MO' => 2 nguoi cung bam "Chot ca" thi chi 1 nguoi thanh cong (soDong = 0 la bi dong truoc).
            //   UPDATE bang HQL khong chay @PreUpdate nen tu gan ngayCapNhat.
            int soDong = session.createQuery("update CaBanHang c set c.tongDoanhThu = :dt, c.tongTienMat = :tm, c.tongChuyenKhoan = :ck, "
                    + "c.tongThu = :thu, c.tongChi = :chi, c.tienDuKien = :dk, c.tienThucTe = :tt, c.chenhLech = :cl, c.ghiChu = :gc, "
                    + "c.maNguoiDong = :nd, c.trangThai = 'DONG', c.ngayDongCa = :now, c.ngayCapNhat = :now, "
                    + "c.tongTienNhan = :tn, c.tongTienThua = :tth, c.tongThe = :the, c.tongThuKhac = :thuk, c.tongChiKhac = :chik "
                    + "where c.maCaBanHang = :id and c.trangThai = 'MO'")
                    .setParameter("dt", ca.getTongDoanhThu())
                    .setParameter("tm", ca.getTongTienMat())
                    .setParameter("ck", ca.getTongChuyenKhoan())
                    .setParameter("thu", ca.getTongThu())
                    .setParameter("chi", ca.getTongChi())
                    .setParameter("dk", ca.getTienDuKien())
                    .setParameter("tt", ca.getTienThucTe())
                    .setParameter("cl", ca.getChenhLech())
                    .setParameter("gc", ca.getGhiChu())
                    .setParameter("nd", ca.getMaNguoiDong())
                    .setParameter("now", bayGio)
                    .setParameter("tn", ca.getTongTienNhan())
                    .setParameter("tth", ca.getTongTienThua())
                    .setParameter("the", ca.getTongThe())
                    .setParameter("thuk", ca.getTongThuKhac())
                    .setParameter("chik", ca.getTongChiKhac())
                    .setParameter("id", ca.getMaCaBanHang())
                    .executeUpdate();
            giaoDich.commit();
            return soDong > 0;
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    @Override
    public List<Object[]> layDanhSachCa(int toiDa) {
        Session session = moSession();
        try {
            return session.createQuery("select c, n.hoTen from CaBanHang c, NhanVien n where n.maNhanVien = c.maNhanVien "
                    + "order by c.ngayMoCa desc", Object[].class).setMaxResults(toiDa).list();
        } finally {
            session.close();
        }
    }

    @Override
    public Object[] timCaKemTen(Long maCa) {
        if (maCa == null) {
            return null;
        }
        Session session = moSession();
        try {
            CaBanHang ca = session.get(CaBanHang.class, maCa);
            if (ca == null) {
                return null;
            }
            com.pickhub.entity.NhanVien nguoiMo = session.get(com.pickhub.entity.NhanVien.class, ca.getMaNhanVien());
            com.pickhub.entity.NhanVien nguoiDong = ca.getMaNguoiDong() == null ? null : session.get(com.pickhub.entity.NhanVien.class, ca.getMaNguoiDong());
            return new Object[]{ca, nguoiMo == null ? "" : nguoiMo.getHoTen(), nguoiDong == null ? null : nguoiDong.getHoTen()};
        } finally {
            session.close();
        }
    }

    @Override
    public List<Object[]> layPhieuTheoCa(Long maCa) {
        Session session = moSession();
        try {
            return session.createQuery("select p, n.hoTen from PhieuThuChi p, NhanVien n where n.maNhanVien = p.maNguoiTao "
                    + "and p.maCaBanHang = :id order by p.ngayTao, p.maPhieuThuChi", Object[].class).setParameter("id", maCa).list();
        } finally {
            session.close();
        }
    }

    @Override
    public List<Object[]> layHoaDonTheoCa(Long maCa) {
        Session session = moSession();
        try {
            // note code nhu nay nhe ban: chi lay hoa don tai quay HOAN_THANH cua ca (giong tinhSoLieu) de con so khop voi tong ket ca
            return session.createQuery("select h.maHoaDon, h.maTraCuu, h.ngayDatHang, h.tongTien, h.tienKhachDua, h.tienThua, h.phuongThucThanhToan "
                    + "from HoaDon h where h.maCaBanHang = :id and h.kenhBan = 'TAI_QUAY' and h.trangThai = 'HOAN_THANH' "
                    + "order by h.ngayDatHang, h.maHoaDon", Object[].class).setParameter("id", maCa).list();
        } finally {
            session.close();
        }
    }
}
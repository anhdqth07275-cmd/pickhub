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
            List<Object[]> theoHinhThuc = session.createQuery("select t.phuongThuc, sum(t.soTien) from ChiTietThanhToanHoaDon t, HoaDon h "
                    + "where h.maHoaDon = t.maHoaDon and h.maCaBanHang = :id and h.kenhBan = 'TAI_QUAY' and h.trangThai = 'HOAN_THANH' "
                    + "group by t.phuongThuc", Object[].class).setParameter("id", maCa).list();
            for (Object[] dong : theoHinhThuc) {
                BigDecimal soTien = (BigDecimal) dong[1];
                if ("TIEN_MAT".equals(dong[0])) {
                    tienMat = tienMat.add(soTien);
                } else {
                    chuyenKhoan = chuyenKhoan.add(soTien);      // CHUYEN_KHOAN + THE
                }
            }

            BigDecimal tongThu = BigDecimal.ZERO;
            BigDecimal tongChi = BigDecimal.ZERO;
            List<Object[]> thuChi = session.createQuery("select p.loai, sum(p.soTien) from PhieuThuChi p "
                    + "where p.maCaBanHang = :id group by p.loai", Object[].class).setParameter("id", maCa).list();
            for (Object[] dong : thuChi) {
                if ("THU".equals(dong[0])) {
                    tongThu = (BigDecimal) dong[1];
                } else {
                    tongChi = (BigDecimal) dong[1];
                }
            }
            return new SoLieuCaDTO(doanhThu == null ? BigDecimal.ZERO : doanhThu, tienMat, chuyenKhoan, tongThu, tongChi);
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
                    + "c.maNguoiDong = :nd, c.trangThai = 'DONG', c.ngayDongCa = :now, c.ngayCapNhat = :now "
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
}
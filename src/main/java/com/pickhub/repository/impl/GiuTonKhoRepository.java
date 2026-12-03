package com.pickhub.repository.impl;

import com.pickhub.dto.KetQuaGiuHangDTO;
import com.pickhub.repository.IGiuTonKhoRepository;
import com.pickhub.util.NghiepVuException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.exception.ConstraintViolationException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GiuTonKhoRepository extends BaseRepository implements IGiuTonKhoRepository {

    /**
     * note code nhu nay nhe ban: TRU / HOAN ton + them / sua / xoa dong GiuHangPos nam trong MOT transaction.
     * Loi (het hang, xung dot) thi rollback het: khong co chuyen ton bi tru ma khong co dong giu.
     */
    @Override
    public KetQuaGiuHangDTO datGiuHang(Long maNhanVien, String khoa, Map<Long, Integer> mongMuon) {
        Map<Long, Integer> mong = chuanHoa(mongMuon);
        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();
            Map<Long, Integer> tonSau = ThaoTacTonKho.datGiu(session, maNhanVien, khoa, mong, LocalDateTime.now());
            giaoDich.commit();
            return new KetQuaGiuHangDTO(tonSau, mong);
        } catch (ConstraintViolationException loi) {
            // 2 request cung luc them dong giu cho cung 1 bien the cua cung 1 gio (UQ_GiuHangPos_khoa_bienThe)
            hoanTac(giaoDich);
            throw new NghiepVuException(ThaoTacTonKho.THONG_BAO_XUNG_DOT);
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);
            throw loi;
        } finally {
            session.close();
        }
    }

    @Override
    public KetQuaGiuHangDTO xemTrangThai(String khoa, Collection<Long> themMa) {
        Session session = moSession();
        try {
            Map<Long, ThaoTacTonKho.DongGiu> dangGiu = ThaoTacTonKho.docGiu(session, khoa);
            Map<Long, Integer> giu = new TreeMap<Long, Integer>();
            for (Map.Entry<Long, ThaoTacTonKho.DongGiu> e : dangGiu.entrySet()) {
                giu.put(e.getKey(), e.getValue().soLuong);
            }
            Set<Long> tatCa = new TreeSet<Long>(giu.keySet());
            if (themMa != null) {
                tatCa.addAll(themMa);
            }
            return new KetQuaGiuHangDTO(ThaoTacTonKho.docTon(session, tatCa), giu);
        } finally {
            session.close();
        }
    }

    @Override
    public Map<Long, Integer> layGiuTheoKhoa(String khoa) {
        Session session = moSession();
        try {
            Map<Long, Integer> ketQua = new TreeMap<Long, Integer>();
            for (Map.Entry<Long, ThaoTacTonKho.DongGiu> e : ThaoTacTonKho.docGiu(session, khoa).entrySet()) {
                ketQua.put(e.getKey(), e.getValue().soLuong);
            }
            return ketQua;
        } finally {
            session.close();
        }
    }

    @Override
    public int giaiPhongMoCoi(Long maNhanVien, Collection<String> khoaDangDung) {
        if (maNhanVien == null) {
            return 0;
        }
        List<String> khoaTrenServer;
        Session session = moSession();
        try {
            khoaTrenServer = session.createQuery("select distinct g.khoaGioHang from GiuHangPos g where g.maNhanVien = :nv", String.class)
                    .setParameter("nv", maNhanVien).list();
        } finally {
            session.close();
        }
        Set<String> dangDung = new HashSet<String>(khoaDangDung == null ? new ArrayList<String>() : khoaDangDung);
        int soGio = 0;
        for (String khoa : khoaTrenServer) {
            if (!dangDung.contains(khoa) && traHetMotGio(maNhanVien, khoa)) {
                soGio++;
            }
        }
        return soGio;
    }

    @Override
    public int giaiPhongQuaHan(LocalDateTime truoc) {
        List<Object[]> gioQuaHan;
        Session session = moSession();
        try {
            // chi tra gio nao TAT CA cac dong deu qua han (gio con dong nao moi cap nhat thi con dang dung)
            gioQuaHan = session.createQuery("select g.khoaGioHang, g.maNhanVien from GiuHangPos g "
                    + "group by g.khoaGioHang, g.maNhanVien having max(g.ngayCapNhat) < :t", Object[].class)
                    .setParameter("t", truoc).list();
        } finally {
            session.close();
        }
        int soGio = 0;
        for (Object[] r : gioQuaHan) {
            if (traHetMotGio((Long) r[1], (String) r[0])) {
                soGio++;
            }
        }
        return soGio;
    }

    /** Tra het hang cua 1 gio (moi gio 1 transaction rieng, gio nao loi thi bo qua gio do, gio khac van duoc xu ly). */
    private boolean traHetMotGio(Long maNhanVien, String khoa) {
        try {
            datGiuHang(maNhanVien, khoa, new TreeMap<Long, Integer>());
            return true;
        } catch (NghiepVuException loi) {
            return false;
        }
    }

    /** Bo cac so luong <= 0 va null, sap xep theo ma de moi noi xu ly theo cung thu tu. */
    private Map<Long, Integer> chuanHoa(Map<Long, Integer> mongMuon) {
        Map<Long, Integer> ketQua = new TreeMap<Long, Integer>();
        if (mongMuon != null) {
            for (Map.Entry<Long, Integer> e : mongMuon.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && e.getValue() > 0) {
                    ketQua.put(e.getKey(), e.getValue());
                }
            }
        }
        return ketQua;
    }
}

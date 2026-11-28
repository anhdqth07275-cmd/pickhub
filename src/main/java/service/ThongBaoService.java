package service;

import entity.ThongBao;
import org.hibernate.Session;
import org.hibernate.Transaction;
import util.HibernateConfig;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Tao / doc / danh dau da doc thong bao cho khu vuc admin. */
public class ThongBaoService {

    private static final DateTimeFormatter DMY_HMS = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Goi SAU KHI giao dich luu don hang da commit. Chay giao dich rieng va tu bat loi:
     * thong bao hong thi don hang van an toan. Moi hoa don chi tao 1 thong bao (goi lai khong tao trung).
     *
     * @param kenhBan "TAI_QUAY" hoac "ONLINE"
     * @return true neu vua tao moi
     */
    public boolean taoThongBaoDonHang(Long maHoaDon, String maTraCuu, String kenhBan, BigDecimal tongTien) {
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            Long daCo = s.createQuery("select count(t) from ThongBao t where t.maHoaDon = :id and t.loaiThongBao = :loai", Long.class)
                    .setParameter("id", maHoaDon).setParameter("loai", ThongBao.DON_HANG_MOI).uniqueResult();
            if (daCo != null && daCo > 0) { tx.rollback(); return false; }

            ThongBao t = new ThongBao();
            t.setLoaiThongBao(ThongBao.DON_HANG_MOI);
            t.setTieuDe("Đơn hàng mới #" + maTraCuu);
            t.setNoiDung("[" + nhanKenh(kenhBan) + "] đơn #" + maTraCuu + " đã thanh toán thành công");
            t.setMaHoaDon(maHoaDon);
            t.setMaTraCuu(maTraCuu);
            t.setKenhBan(kenhBan);
            t.setTongTien(tongTien);
            t.setDuongDan("/wp-admin/don-hang/chi-tiet?id=" + maHoaDon);
            t.setThoiGianTao(LocalDateTime.now().withNano(0));
            s.persist(t);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) tx.rollback();
            System.err.println("Khong tao duoc thong bao don hang " + maHoaDon + ": " + e);
            return false;
        }
    }

    /** {unreadCount, items[]} - items moi nhat truoc. */
    public Map<String, Object> laySnapshot(int gioiHan) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            long chuaDoc = s.createQuery("select count(t) from ThongBao t where t.daDoc = false", Long.class).uniqueResult();
            List<ThongBao> ds = s.createQuery("from ThongBao t order by t.thoiGianTao desc, t.maThongBao desc", ThongBao.class)
                    .setMaxResults(gioiHan).getResultList();
            List<Map<String, Object>> items = new ArrayList<>();
            for (ThongBao t : ds) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", t.getMaThongBao());
                m.put("loai", t.getLoaiThongBao());
                m.put("tieuDe", t.getTieuDe());
                m.put("kenh", nhanKenh(t.getKenhBan()));
                m.put("maTraCuu", t.getMaTraCuu());
                m.put("tongTien", t.getTongTien());
                m.put("thoiGian", t.getThoiGianTao().format(DMY_HMS));
                m.put("duongDan", t.getDuongDan());
                m.put("daDoc", t.isDaDoc());
                items.add(m);
            }
            Map<String, Object> kq = new LinkedHashMap<>();
            kq.put("unreadCount", chuaDoc);
            kq.put("items", items);
            return kq;
        }
    }

    public void danhDauTatCaDaDoc() {
        capNhat("update ThongBao t set t.daDoc = true where t.daDoc = false", null);
    }

    public void danhDauDaDoc(long id) {
        capNhat("update ThongBao t set t.daDoc = true where t.maThongBao = :id and t.daDoc = false", id);
    }

    private void capNhat(String hql, Long id) {
        Transaction tx = null;
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            tx = s.beginTransaction();
            var q = s.createQuery(hql);
            if (id != null) q.setParameter("id", id);
            q.executeUpdate();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) tx.rollback();
            throw e;
        }
    }

    private static String nhanKenh(String k) {
        if ("TAI_QUAY".equals(k)) return "Tại quầy";
        if ("ONLINE".equals(k)) return "Online";
        return "";
    }
}

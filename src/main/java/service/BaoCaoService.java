package service;

import util.HibernateConfig;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Thong ke & bao cao kinh doanh (native SQL tren 18 bang + 02_Migration_POS.sql).
 * Quy uoc: doanh thu = don HOAN_THANH theo ngayGiaoThanhCong; don huy theo ngayHuy.
 * Giao dien va file Excel deu lay du lieu tu layTatCa() nen luon dong bo.
 * KHONG co bat ky thong ke / xep hang khach hang nao. Khach hang chi la cot nhan dien trong bang doi soat.
 */
public class BaoCaoService {

    private static final BigDecimal TRAM = BigDecimal.valueOf(100);
    private static final String DK_DT =
            " hd.trangThai = 'HOAN_THANH' AND hd.ngayGiaoThanhCong >= :tu AND hd.ngayGiaoThanhCong < :den ";
    private static final String TU_CHI_TIET =
            "FROM dbo.HoaDonChiTiet ct JOIN dbo.HoaDon hd ON hd.maHoaDon = ct.maHoaDon WHERE";
    private static final DateTimeFormatter DMY_HM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ------------------------------------------------------------ tien ich
    private static BigDecimal bd(Object o) { return o == null ? BigDecimal.ZERO : new BigDecimal(o.toString()); }
    private static long lg(Object o) { return o == null ? 0 : ((Number) o).longValue(); }

    private static LocalDateTime thoiGian(Object o) {
        if (o instanceof Timestamp) return ((Timestamp) o).toLocalDateTime();
        if (o instanceof LocalDateTime) return (LocalDateTime) o;
        return null;
    }

    private static Map<String, Object> row(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    private static BigDecimal tyLe(BigDecimal phan, BigDecimal tong) {
        return tong.signum() == 0 ? BigDecimal.ZERO : phan.multiply(TRAM).divide(tong, 1, RoundingMode.HALF_UP);
    }

    private static BigDecimal chia(BigDecimal a, long n) {
        return n == 0 ? BigDecimal.ZERO : a.divide(BigDecimal.valueOf(n), 0, RoundingMode.HALF_UP);
    }

    private List<Object[]> query(String sql, Map<String, Object> params) {
        try (Session s = HibernateConfig.getFACTORY().openSession()) {
            var q = s.createNativeQuery(sql); // khong truyen Object[].class de chay ca Hibernate 5 lan 6
            params.forEach(q::setParameter);
            @SuppressWarnings("unchecked")
            List<Object[]> kq = q.getResultList();
            return kq;
        }
    }

    // ------------------------------------------------------------ kenh ban
    /** ALL/rong -> null (khong loc). POS hoac TAI_QUAY -> TAI_QUAY. ONLINE -> ONLINE. */
    public static String chuanHoaKenh(String k) {
        if (k == null) return null;
        switch (k.trim().toUpperCase()) {
            case "ONLINE": return "ONLINE";
            case "POS": case "TAI_QUAY": return "TAI_QUAY";
            default: return null;
        }
    }

    public static String nhanKenh(String kenh) {
        if (kenh == null) return "Tất cả";
        return kenh.equals("TAI_QUAY") ? "Tại quầy (POS)" : "Online";
    }

    private static String nhanThanhToan(String ma) {
        if (ma == null || ma.equals("CHUA_GHI_NHAN")) return "Chưa ghi nhận (đơn online)";
        switch (ma) {
            case "TIEN_MAT": return "Tiền mặt";
            case "CHUYEN_KHOAN": return "Chuyển khoản";
            case "THE": return "Quẹt thẻ";
            case "NHIEU_HINH_THUC": return "Nhiều hình thức";
            default: return ma;
        }
    }

    private static String dkKenh(String kenh) { return kenh == null ? "" : " AND hd.kenhBan = :kenh "; }

    private static Map<String, Object> tham(LocalDate tu, LocalDate den, String kenh) {
        Map<String, Object> p = new HashMap<>();
        p.put("tu", tu.atStartOfDay());
        p.put("den", den.plusDays(1).atStartOfDay());
        if (kenh != null) p.put("kenh", kenh);
        return p;
    }

    // ------------------------------------------------------------ tong hop
    public Map<String, Object> layTatCa(LocalDate tu, LocalDate den, String kenhUi, YearMonth thang) {
        String kenh = chuanHoaKenh(kenhUi);
        Map<String, Object> kpi = layKpi(tu, den, kenh);
        List<Map<String, Object>> sp = tatCaSanPhamThang(thang, kenh);

        Map<String, Object> d = new LinkedHashMap<>();
        d.put("tuNgay", tu);
        d.put("denNgay", den);
        d.put("kenhNhan", nhanKenh(kenh));
        d.put("thangTopSp", thang);
        d.put("thoiDiemXuat", LocalDateTime.now());
        d.put("kpi", kpi);
        d.put("soSanh", laySoSanhKyTruoc(tu, den, kenh, kpi));
        d.put("theoThang", theoThang(tu, den));
        d.put("chuoi", layChuoiThoiGian(tu, den, kenh));
        d.put("topSp", new ArrayList<>(sp.subList(0, Math.min(10, sp.size()))));
        d.put("noiBat", noiBat(sp));
        d.put("nhanVien", layHieuSuatNhanVien(tu, den, kenh, bd(kpi.get("doanhThu"))));
        d.put("coCauKenh", layCoCauKenh(tu, den, kenh, bd(kpi.get("doanhThu"))));
        d.put("coCauThanhToan", layCoCauThanhToan(tu, den, kenh, bd(kpi.get("doanhThu"))));
        d.put("coCauDanhMuc", layCoCauDanhMuc(tu, den, kenh));
        d.put("coCauTrangThai", layCoCauTrangThai(kpi));
        d.put("hoaDon", layHoaDonDoiSoat(tu, den, kenh));
        // CA BAN HANG: dong tien cac ca da dong trong ky (khong phu thuoc bo loc kenh vi ca chi co o quay)
        List<Map<String, Object>> dsCa = layCaBanHang(tu, den);
        d.put("caBanHang", dsCa);
        d.put("tongCa", tongHopCa(dsCa));
        return d;
    }

    // ------------------------------------------------------------ CA BAN HANG
    /**
     * Cac ca DA DONG trong ky (theo ngayDongCa), lay so da CHUP luc chot ca (sql/09) nen khong doi sau khi dong ca.
     * note code nhu nay nhe ban: tach 3 dong tien rieng - DOANH THU BAN HANG (tu hoa don), TIEN THUA TRA KHACH (tien tra lai, KHONG tru doanh thu, KHONG phai chi phi)
     * va THU/CHI PHAT SINH (ngoai hoa don) - de khong cong gop hay tinh trung. Chua chay sql/09 thi tra danh sach rong, bao cao van chay binh thuong.
     */
    public List<Map<String, Object>> layCaBanHang(LocalDate tu, LocalDate den) {
        Map<String, Object> p = new HashMap<>();
        p.put("tu", tu.atStartOfDay());
        p.put("den", den.plusDays(1).atStartOfDay());
        List<Map<String, Object>> ds = new ArrayList<>();
        try {
            for (Object[] r : query("SELECT c.maCaBanHang, n.hoTen, c.ngayMoCa, c.ngayDongCa, c.tienDauCa, c.tongDoanhThu, c.tongTienMat, "
                    + "c.tongChuyenKhoan, c.tongThe, c.tongTienNhan, c.tongTienThua, c.tongThu, c.tongChi, c.tongThuKhac, c.tongChiKhac, "
                    + "c.tienDuKien, c.tienThucTe, c.chenhLech "
                    + "FROM dbo.CaBanHang c JOIN dbo.NhanVien n ON n.maNhanVien = c.maNhanVien "
                    + "WHERE c.trangThai = 'DONG' AND c.ngayDongCa >= :tu AND c.ngayDongCa < :den ORDER BY c.ngayDongCa", p)) {
                BigDecimal ck = bd(r[7]), the = bd(r[8]);
                ds.add(row("maCa", lg(r[0]), "nhanVien", r[1], "moCa", thoiGian(r[2]), "dongCa", thoiGian(r[3]),
                        "tienDauCa", bd(r[4]), "doanhThu", bd(r[5]), "doanhThuTienMat", bd(r[6]),
                        "doanhThuQr", ck.subtract(the), "doanhThuThe", the,
                        "tienNhan", bd(r[9]), "tienThua", bd(r[10]),
                        "thuTienMat", bd(r[11]), "chiTienMat", bd(r[12]),
                        "thuPhatSinh", bd(r[11]).add(bd(r[13])), "chiPhatSinh", bd(r[12]).add(bd(r[14])),
                        "tienDuKien", bd(r[15]), "tienThucTe", bd(r[16]), "chenhLech", bd(r[17])));
            }
        } catch (RuntimeException e) {
            e.printStackTrace();    // chua co cot moi (chua chay sql/09): bo qua muc nay
        }
        return ds;
    }

    /** Cong don cac ca de hien dong TONG tren bao cao. */
    public Map<String, Object> tongHopCa(List<Map<String, Object>> dsCa) {
        String[] khoa = {"doanhThu", "doanhThuTienMat", "doanhThuQr", "doanhThuThe", "tienNhan", "tienThua", "thuPhatSinh", "chiPhatSinh", "chenhLech"};
        Map<String, Object> t = new LinkedHashMap<>();
        t.put("soCa", (long) dsCa.size());
        for (String k : khoa) {
            BigDecimal tong = BigDecimal.ZERO;
            for (Map<String, Object> c : dsCa) tong = tong.add(bd(c.get(k)));
            t.put(k, tong);
        }
        // doanh thu ban hang + thu phat sinh - chi phat sinh (tien thua KHONG tru vi doanh thu hoa don da la so tien thuc thu)
        t.put("dongTienRong", bd(t.get("doanhThu")).add(bd(t.get("thuPhatSinh"))).subtract(bd(t.get("chiPhatSinh"))));
        return t;
    }

    // ------------------------------------------------------------ KPI
    public Map<String, Object> layKpi(LocalDate tu, LocalDate den, String kenh) {
        Map<String, Object> p = tham(tu, den, kenh);
        String k = dkKenh(kenh);

        Object[] a = query("SELECT COUNT(*) AS soDon, COALESCE(SUM(hd.tongTien),0) AS tong FROM dbo.HoaDon hd WHERE" + DK_DT + k, p).get(0);
        long soDon = lg(a[0]);
        BigDecimal doanhThu = bd(a[1]);

        Object[] h = query("SELECT COUNT(*) AS soDon, COALESCE(SUM(hd.tongTien),0) AS tong FROM dbo.HoaDon hd "
                + "WHERE hd.trangThai = 'DA_HUY' AND hd.ngayHuy >= :tu AND hd.ngayHuy < :den" + k, p).get(0);
        BigDecimal giaTriHuy = bd(h[1]);

        // CSDL khong co trang thai HOAN_TRA (CK_HoaDon_trangThai) va khong co ngay hoan tra -> khong tao so lieu.
        return row("doanhThu", doanhThu, "soDon", soDon, "aov", chia(doanhThu, soDon),
                "soDonHuy", lg(h[0]), "giaTriHuy", giaTriHuy,
                "hoTroHoanTra", false, "soDonHoanTra", null, "giaTriHoanTra", null,
                "thatThoat", giaTriHuy);
    }

    private static BigDecimal doi(BigDecimal nay, BigDecimal truoc) {
        return truoc.signum() == 0 ? null
                : nay.subtract(truoc).multiply(TRAM).divide(truoc, 1, RoundingMode.HALF_UP);
    }

    /** Ky truoc = khoang lien ke truoc do, cung so ngay. */
    public Map<String, Object> laySoSanhKyTruoc(LocalDate tu, LocalDate den, String kenh, Map<String, Object> hienTai) {
        long n = ChronoUnit.DAYS.between(tu, den) + 1;
        LocalDate tuT = tu.minusDays(n), denT = tu.minusDays(1);
        Map<String, Object> t = layKpi(tuT, denT, kenh);
        return row("tuNgayTruoc", tuT, "denNgayTruoc", denT,
                "doanhThuTruoc", t.get("doanhThu"), "soDonTruoc", t.get("soDon"),
                "doanhThuDoi", doi(bd(hienTai.get("doanhThu")), bd(t.get("doanhThu"))),
                "soDonDoi", doi(bd(hienTai.get("soDon")), bd(t.get("soDon"))));
    }

    // ------------------------------------------------------------ theo thoi gian
    public boolean theoThang(LocalDate tu, LocalDate den) { return ChronoUnit.DAYS.between(tu, den) + 1 > 60; }

    /** Moi dong: nhan, doanhThu, soDon, aov. > 60 ngay thi gom theo thang. */
    public List<Map<String, Object>> layChuoiThoiGian(LocalDate tu, LocalDate den, String kenh) {
        boolean th = theoThang(tu, den);
        String khoa = th ? "CONVERT(VARCHAR(7), hd.ngayGiaoThanhCong, 120)" : "CONVERT(VARCHAR(10), hd.ngayGiaoThanhCong, 120)";
        Map<String, Object> p = tham(tu, den, kenh);
        String k = dkKenh(kenh);

        Map<String, long[]> don = new LinkedHashMap<>();
        Map<String, BigDecimal> dt = new HashMap<>();
        if (th) {
            for (YearMonth m = YearMonth.from(tu); !m.isAfter(YearMonth.from(den)); m = m.plusMonths(1)) don.put(m.toString(), new long[1]);
        } else {
            for (LocalDate x = tu; !x.isAfter(den); x = x.plusDays(1)) don.put(x.toString(), new long[1]);
        }
        for (Object[] r : query("SELECT " + khoa + " AS nhan, COUNT(*) AS soDon, SUM(hd.tongTien) AS tong FROM dbo.HoaDon hd WHERE" + DK_DT + k
                + " GROUP BY " + khoa, p)) {
            don.computeIfAbsent((String) r[0], x -> new long[1])[0] = lg(r[1]);
            dt.put((String) r[0], bd(r[2]));
        }

        List<Map<String, Object>> ds = new ArrayList<>();
        for (Map.Entry<String, long[]> e : new TreeMap<>(don).entrySet()) {
            BigDecimal doanhThu = dt.getOrDefault(e.getKey(), BigDecimal.ZERO);
            ds.add(row("nhan", e.getKey(), "doanhThu", doanhThu, "soDon", e.getValue()[0],
                    "aov", chia(doanhThu, e.getValue()[0])));
        }
        return ds;
    }

    // ------------------------------------------------------------ san pham
    /** Gom theo bien the (maHang), toan bo san pham trong thang, sap giam theo so luong roi doanh thu. */
    private List<Map<String, Object>> tatCaSanPhamThang(YearMonth ym, String kenh) {
        Map<String, Object> p = new HashMap<>();
        p.put("tu", ym.atDay(1).atStartOfDay());
        p.put("den", ym.plusMonths(1).atDay(1).atStartOfDay());
        if (kenh != null) p.put("kenh", kenh);

        List<Object[]> kq = query("SELECT ct.maHang AS maHang, MAX(ct.tenSanPham) AS tenSp, SUM(ct.soLuong) AS sl, SUM(ct.thanhTien) AS tong "
                + TU_CHI_TIET + DK_DT + dkKenh(kenh)
                + " GROUP BY ct.maHang ORDER BY SUM(ct.soLuong) DESC, SUM(ct.thanhTien) DESC", p);
        BigDecimal tong = BigDecimal.ZERO;
        for (Object[] r : kq) tong = tong.add(bd(r[3]));

        List<Map<String, Object>> ds = new ArrayList<>();
        int hang = 1;
        for (Object[] r : kq) {
            BigDecimal dt = bd(r[3]);
            ds.add(row("hang", hang++, "maHang", r[0], "tenSanPham", r[1], "soLuong", lg(r[2]), "doanhThu", dt,
                    "tyTrong", tyLe(dt, tong)));
        }
        return ds;
    }

    public List<Map<String, Object>> layTopSanPhamTheoThang(int nam, int thang, String kenhUi) {
        List<Map<String, Object>> sp = tatCaSanPhamThang(YearMonth.of(nam, thang), chuanHoaKenh(kenhUi));
        return new ArrayList<>(sp.subList(0, Math.min(10, sp.size())));
    }

    private static Map<String, Object> noiBat(List<Map<String, Object>> sp) {
        Map<String, Object> cao = null, nhieu = null;
        for (Map<String, Object> s : sp) {
            if (cao == null || bd(s.get("doanhThu")).compareTo(bd(cao.get("doanhThu"))) > 0) cao = s;
            if (nhieu == null || lg(s.get("soLuong")) > lg(nhieu.get("soLuong"))) nhieu = s;
        }
        return row("doanhThuCaoNhat", cao, "soLuongCaoNhat", nhieu);
    }

    // ------------------------------------------------------------ nhan vien (nguoi xac nhan don)
    public List<Map<String, Object>> layHieuSuatNhanVien(LocalDate tu, LocalDate den, String kenh, BigDecimal tongDoanhThu) {
        List<Map<String, Object>> ds = new ArrayList<>();
        int hang = 1;
        for (Object[] r : query("SELECT nv.hoTen AS hoTen, COUNT(*) AS soDon, "
                + "SUM(CASE WHEN hd.kenhBan = 'TAI_QUAY' THEN 1 ELSE 0 END) AS donQuay, "
                + "SUM(CASE WHEN hd.kenhBan = 'ONLINE' THEN 1 ELSE 0 END) AS donOnline, SUM(hd.tongTien) AS tong "
                + "FROM dbo.HoaDon hd JOIN dbo.NhanVien nv ON nv.maNhanVien = hd.maNhanVienXacNhan WHERE" + DK_DT + dkKenh(kenh)
                + " GROUP BY nv.maNhanVien, nv.hoTen ORDER BY SUM(hd.tongTien) DESC", tham(tu, den, kenh))) {
            BigDecimal dt = bd(r[4]);
            ds.add(row("hang", hang++, "hoTen", r[0], "soDon", lg(r[1]), "soDonTaiQuay", lg(r[2]), "soDonOnline", lg(r[3]),
                    "doanhThu", dt, "tbDon", chia(dt, lg(r[1])), "tyTrong", tyLe(dt, tongDoanhThu)));
        }
        return ds;
    }

    // ------------------------------------------------------------ co cau doanh thu
    public List<Map<String, Object>> layCoCauKenh(LocalDate tu, LocalDate den, String kenh, BigDecimal tong) {
        Map<String, Object[]> m = new LinkedHashMap<>();
        m.put("TAI_QUAY", new Object[]{0L, BigDecimal.ZERO});
        m.put("ONLINE", new Object[]{0L, BigDecimal.ZERO});
        for (Object[] r : query("SELECT hd.kenhBan AS kenh, COUNT(*) AS soDon, SUM(hd.tongTien) AS tong FROM dbo.HoaDon hd WHERE" + DK_DT + dkKenh(kenh)
                + " GROUP BY hd.kenhBan", tham(tu, den, kenh)))
            m.put((String) r[0], new Object[]{lg(r[1]), bd(r[2])});
        List<Map<String, Object>> ds = new ArrayList<>();
        for (Map.Entry<String, Object[]> e : m.entrySet())
            ds.add(row("ten", nhanKenh(e.getKey()), "soDon", e.getValue()[0], "doanhThu", e.getValue()[1],
                    "tyTrong", tyLe((BigDecimal) e.getValue()[1], tong)));
        return ds;
    }

    /**
     * Co cau theo PHUONG THUC THANH TOAN THUC TE (tach don chia doi):
     *  - hoa don co dong trong ChiTietThanhToanHoaDon: lay tung dong (phuongThuc, soTien) => tien mat / chuyen khoan / the cong don dung;
     *  - hoa don chua co dong chi tiet (don online, hoa don cu): fallback HoaDon.phuongThucThanhToan voi tongTien (NULL -> CHUA_GHI_NHAN).
     * "Nhiều hình thức" khong con la 1 dong: tien cua don chia doi duoc dua ve tung phuong thuc. soDon = COUNT(DISTINCT maHoaDon).
     */
    public List<Map<String, Object>> layCoCauThanhToan(LocalDate tu, LocalDate den, String kenh, BigDecimal tong) {
        String k = dkKenh(kenh);
        String sql = "SELECT t.pttt AS pttt, COUNT(DISTINCT t.maHoaDon) AS soDon, SUM(t.tien) AS tong FROM ("
                + "SELECT hd.maHoaDon AS maHoaDon, cttt.phuongThuc AS pttt, cttt.soTien AS tien "
                + "FROM dbo.HoaDon hd JOIN dbo.ChiTietThanhToanHoaDon cttt ON cttt.maHoaDon = hd.maHoaDon WHERE" + DK_DT + k
                + " UNION ALL "
                + "SELECT hd.maHoaDon, COALESCE(hd.phuongThucThanhToan, 'CHUA_GHI_NHAN'), hd.tongTien "
                + "FROM dbo.HoaDon hd WHERE" + DK_DT + k
                + " AND NOT EXISTS (SELECT 1 FROM dbo.ChiTietThanhToanHoaDon x WHERE x.maHoaDon = hd.maHoaDon)"
                + ") t GROUP BY t.pttt ORDER BY SUM(t.tien) DESC";
        List<Map<String, Object>> ds = new ArrayList<>();
        for (Object[] r : query(sql, tham(tu, den, kenh)))
            ds.add(row("ten", nhanThanhToan((String) r[0]), "soDon", lg(r[1]), "doanhThu", bd(r[2]), "tyTrong", tyLe(bd(r[2]), tong)));
        return ds;
    }

    /**
     * Ty trong doanh thu theo DANH MUC (gop ve danh muc cha: Vot / Bong / Phu kien / Tui).
     * Doanh thu danh muc = tong HoaDonChiTiet.thanhTien => CHUA tru phieu giam gia cua ca hoa don (giong bang Top 10 san pham),
     * nen tong cac lat co the lon hon "Doanh thu thuan"; ty trong tinh tren chinh tong cua cac lat.
     */
    public List<Map<String, Object>> layCoCauDanhMuc(LocalDate tu, LocalDate den, String kenh) {
        List<Object[]> kq = query("SELECT COALESCE(cha.tenDanhMuc, dm.tenDanhMuc) AS danhMuc, SUM(ct.soLuong) AS sl, SUM(ct.thanhTien) AS tong "
                + "FROM dbo.HoaDonChiTiet ct JOIN dbo.HoaDon hd ON hd.maHoaDon = ct.maHoaDon "
                + "JOIN dbo.ChiTietSanPham v ON v.maChiTietSanPham = ct.maChiTietSanPham "
                + "JOIN dbo.SanPham sp ON sp.maSanPham = v.maSanPham "
                + "JOIN dbo.DanhMuc dm ON dm.maDanhMuc = sp.maDanhMuc "
                + "LEFT JOIN dbo.DanhMuc cha ON cha.maDanhMuc = dm.maDanhMucCha "
                + "WHERE" + DK_DT + dkKenh(kenh)
                + " GROUP BY COALESCE(cha.tenDanhMuc, dm.tenDanhMuc) ORDER BY SUM(ct.thanhTien) DESC", tham(tu, den, kenh));
        BigDecimal tong = BigDecimal.ZERO;
        for (Object[] r : kq) tong = tong.add(bd(r[2]));
        List<Map<String, Object>> ds = new ArrayList<>();
        for (Object[] r : kq)
            ds.add(row("ten", r[0], "soLuong", lg(r[1]), "doanhThu", bd(r[2]), "tyTrong", tyLe(bd(r[2]), tong)));
        return ds;
    }

    /** Lay tu KPI: HOAN_THANH (theo ngay giao), DA_HUY (theo ngay huy), HOAN_TRA (chua ho tro -> soDon/giaTri = null). */
    public List<Map<String, Object>> layCoCauTrangThai(Map<String, Object> kpi) {
        long ht = lg(kpi.get("soDon")), huy = lg(kpi.get("soDonHuy")), tong = ht + huy;
        BigDecimal tl = BigDecimal.valueOf(tong);
        List<Map<String, Object>> ds = new ArrayList<>();
        ds.add(row("ma", "HOAN_THANH", "soDon", ht, "giaTri", kpi.get("doanhThu"), "tyLe", tyLe(BigDecimal.valueOf(ht), tl)));
        ds.add(row("ma", "DA_HUY", "soDon", huy, "giaTri", kpi.get("giaTriHuy"), "tyLe", tyLe(BigDecimal.valueOf(huy), tl)));
        ds.add(row("ma", "HOAN_TRA", "soDon", null, "giaTri", null, "tyLe", null));
        return ds;
    }

    // ------------------------------------------------------------ hoa don doi soat
    /**
     * Moi hoa don co lien quan toi ky: dat trong ky, hoac giao thanh cong trong ky, hoac huy trong ky (khong gioi han).
     * Co "ghiNhanDoanhThu" = true neu don thuoc doanh thu thuan cua ky -> tong cot do khop KPI.
     */
    public List<Map<String, Object>> layHoaDonDoiSoat(LocalDate tu, LocalDate den, String kenh) {
        Map<String, Object> p = tham(tu, den, kenh);
        // dieu kien loc dung chung cho 2 truy van (hoa don + dong thanh toan chi tiet) de hai ben luon khop nhau
        // note code nhu nay nhe ban: bo qua gio hang va hoa don cho (CHO_THANH_TOAN) vi chua thanh toan, khong tinh vao doi soat
        String loc = "WHERE hd.trangThai NOT IN ('GIO_HANG','CHO_THANH_TOAN') AND ("
                + "(hd.ngayDatHang >= :tu AND hd.ngayDatHang < :den) "
                + "OR (hd.ngayGiaoThanhCong >= :tu AND hd.ngayGiaoThanhCong < :den) "
                + "OR (hd.ngayHuy >= :tu AND hd.ngayHuy < :den))" + dkKenh(kenh);

        // cac dong thanh toan chi tiet (tien mat / chuyen khoan / the) cua cac hoa don trong ky, gom theo maHoaDon.
        // Khong dung STRING_AGG (chi co tu SQL Server 2017) -> gom chuoi bang Java.
        Map<Long, List<Object[]>> chiTietTheoDon = new HashMap<>();
        for (Object[] r : query("SELECT cttt.maHoaDon AS maHoaDon, cttt.phuongThuc AS phuongThuc, cttt.soTien AS soTien "
                + "FROM dbo.ChiTietThanhToanHoaDon cttt JOIN dbo.HoaDon hd ON hd.maHoaDon = cttt.maHoaDon " + loc
                + " ORDER BY cttt.maHoaDon, cttt.maChiTietThanhToan", p))
            chiTietTheoDon.computeIfAbsent(lg(r[0]), x -> new ArrayList<>()).add(r);

        List<Map<String, Object>> ds = new ArrayList<>();
        for (Object[] r : query("SELECT hd.maHoaDon AS maHoaDon, hd.maTraCuu AS maTraCuu, hd.ngayDatHang AS ngayDat, kh.hoTen AS tenKh, kh.soDienThoai AS sdt, hd.kenhBan AS kenh, nv.hoTen AS tenNv, "
                + "hd.phuongThucThanhToan AS pttt, hd.tongTien AS tong, hd.soTienGiam AS giam, hd.trangThai AS trangThai, "
                + "CASE WHEN" + DK_DT + "THEN 1 ELSE 0 END AS ghiNhan "
                + "FROM dbo.HoaDon hd JOIN dbo.KhachHang kh ON kh.maKhachHang = hd.maKhachHang "
                + "LEFT JOIN dbo.NhanVien nv ON nv.maNhanVien = hd.maNhanVienXacNhan "
                + loc + " ORDER BY hd.ngayDatHang DESC", p)) {
            LocalDateTime ngay = thoiGian(r[2]);

            // phuongThuc: 1 hinh thuc -> ten gon; >= 2 hinh thuc -> "Tien mat: 10.000.000d + Chuyen khoan: 12.250.000d"
            // thanhToanChiTiet: danh sach tung khoan (chi co khi >= 2 hinh thuc) de JSP xuong dong
            List<Object[]> cts = chiTietTheoDon.get(lg(r[0]));
            List<String> tungKhoan = new ArrayList<>();
            String phuongThuc;
            if (cts != null && cts.size() >= 2) {
                for (Object[] c : cts) tungKhoan.add(nhanThanhToan((String) c[1]) + ": " + vnd(bd(c[2])));
                phuongThuc = String.join(" + ", tungKhoan);
            } else if (cts != null && cts.size() == 1) {
                phuongThuc = nhanThanhToan((String) cts.get(0)[1]);
            } else {
                phuongThuc = r[7] == null ? "—" : nhanThanhToan((String) r[7]);   // don online / hoa don cu chua co dong chi tiet
            }

            ds.add(row("maHoaDon", r[0], "maTraCuu", r[1], "ngayDatHangDt", ngay,
                    "ngayDatHang", ngay == null ? "" : ngay.format(DMY_HM),
                    "khachHang", r[3], "soDienThoai", r[4], "kenhBan", nhanKenh((String) r[5]), "nhanVien", r[6],
                    "phuongThuc", phuongThuc, "thanhToanChiTiet", tungKhoan,
                    "tongTien", bd(r[8]), "soTienGiam", bd(r[9]), "trangThai", r[10], "ghiNhanDoanhThu", lg(r[11]) == 1));
        }
        return ds;
    }

    /** 10000000 -> "10.000.000đ" (dau cham phan cach nghin, khong phu thuoc locale cua may chu). */
    private static String vnd(BigDecimal so) {
        java.text.DecimalFormatSymbols sym = new java.text.DecimalFormatSymbols();
        sym.setGroupingSeparator('.');
        return new java.text.DecimalFormat("#,##0", sym).format(so) + "đ";
    }
}
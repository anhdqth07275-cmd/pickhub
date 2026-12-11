package service;

import dto.CotBieuDoDTO;
import dto.CoCauDanhMucDTO;
import dto.TangTruongDTO;
import dto.TongQuanDTO;
import repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gom so lieu cho trang Dashboard (module M8).
 * Co bo loc thoi gian: homnay | 7ngay | thangnay | thangtruoc | tuychon (tu - den).
 */
public class ThongKeService {

    private final ThongKeRepository thongKeRepo = new ThongKeRepository();
    private final HoaDonRepository hoaDonRepo = new HoaDonRepository();
    private final ChiTietSanPhamRepository chiTietRepo = new ChiTietSanPhamRepository();
    private final ChuongTrinhKhuyenMaiRepository khuyenMaiRepo = new ChuongTrinhKhuyenMaiRepository();

    private static final String TON_THAP = "x.soLuongTon <= x.nguongCanhBaoTonKho";
    private static final DateTimeFormatter NGAY_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Giu lai de code cu (Servlet chua sua) van chay: mac dinh loc "thang nay". */
    public TongQuanDTO layTongQuan(String kieuBieuDo) {
        return layTongQuan(kieuBieuDo, "thangnay", null, null);
    }

    /**
     * @param kieuBieuDo "ngay" (7 ngay gan nhat) hoac "thang" (6 thang gan nhat)
     * @param ky         homnay | 7ngay | thangnay | thangtruoc | tuychon (sai / null -> thangnay)
     * @param tuStr      yyyy-MM-dd, chi dung khi ky = tuychon
     * @param denStr     yyyy-MM-dd, chi dung khi ky = tuychon
     */
    public TongQuanDTO layTongQuan(String kieuBieuDo, String ky, String tuStr, String denStr) {
        TongQuanDTO tq = new TongQuanDTO();
        LocalDate homNay = LocalDate.now();

        // ---- 1. xac dinh khoang loc [tuNgay, denNgay] (gom ca 2 dau) ----
        LocalDate tuNgay;
        LocalDate denNgay;
        String kyHopLe = ky == null ? "thangnay" : ky;
        switch (kyHopLe) {
            case "homnay":
                tuNgay = homNay; denNgay = homNay;
                tq.nhanKy = "hôm nay";
                break;
            case "7ngay":
                tuNgay = homNay.minusDays(6); denNgay = homNay;
                tq.nhanKy = "7 ngày qua";
                break;
            case "thangtruoc":
                LocalDate dauThangTruoc = homNay.withDayOfMonth(1).minusMonths(1);
                tuNgay = dauThangTruoc; denNgay = dauThangTruoc.withDayOfMonth(dauThangTruoc.lengthOfMonth());
                tq.nhanKy = "tháng trước";
                break;
            case "tuychon":
                LocalDate tu = docNgay(tuStr);
                LocalDate den = docNgay(denStr);
                if (tu == null || den == null) {                 // thieu / sai dinh dang -> ve thang nay
                    kyHopLe = "thangnay";
                    tuNgay = homNay.withDayOfMonth(1); denNgay = homNay;
                    tq.nhanKy = "tháng này";
                } else {
                    if (den.isBefore(tu)) { LocalDate t = tu; tu = den; den = t; }   // nguoc thi doi cho
                    if (den.isAfter(homNay)) den = homNay;                          // khong loc vao tuong lai
                    if (tu.isAfter(den)) tu = den;
                    tuNgay = tu; denNgay = den;
                    tq.nhanKy = tuNgay.format(NGAY_VN) + " - " + denNgay.format(NGAY_VN);
                }
                break;
            default:                                              // thangnay
                kyHopLe = "thangnay";
                tuNgay = homNay.withDayOfMonth(1); denNgay = homNay;
                tq.nhanKy = "tháng này";
        }
        tq.ky = kyHopLe;
        tq.tuNgay = tuNgay.toString();                            // yyyy-MM-dd de do lai vao o chon ngay
        tq.denNgay = denNgay.toString();

        LocalDateTime tuLuc = tuNgay.atStartOfDay();
        LocalDateTime denLuc = denNgay.plusDays(1).atStartOfDay();    // dau tren KHONG gom

        // ---- 2. ky TRUOC de tinh tang truong ----
        // note: loc theo thang -> so voi cung ky thang truoc (dich lui 1 thang); loc theo ngay -> so voi khoang ngay lien truoc co do dai bang nhau
        LocalDateTime truocTu;
        LocalDateTime truocDen;
        if ("thangnay".equals(kyHopLe) || "thangtruoc".equals(kyHopLe)) {
            truocTu = tuLuc.minusMonths(1);
            truocDen = denLuc.minusMonths(1);
        } else {
            long soNgay = ChronoUnit.DAYS.between(tuNgay, denNgay) + 1;
            truocTu = tuLuc.minusDays(soNgay);
            truocDen = tuLuc;
        }

        // ---- cac the so (theo ky da chon) ----
        tq.doanhThuThang = thongKeRepo.doanhThu(tuLuc, denLuc);
        tq.tangTruongDoanhThu = tinhTangTruong(tq.doanhThuThang, thongKeRepo.doanhThu(truocTu, truocDen));

        tq.donMoi = hoaDonRepo.demCoDieuKien("x.trangThai = 'CHO_XAC_NHAN'");          // tinh THOI DIEM HIEN TAI, khong theo ky

        // so khach = khach that (bo tai khoan "Khach le"), tong tat ca; khach MOI + tang truong theo ky
        tq.soKhachHang = thongKeRepo.demKhachThat();
        tq.khachMoiThang = thongKeRepo.demKhachMoi(tuLuc, denLuc);
        long khachMoiKyTruoc = thongKeRepo.demKhachMoi(truocTu, truocDen);
        tq.tangTruongKhachHang = tinhTangTruong(BigDecimal.valueOf(tq.khachMoiThang), BigDecimal.valueOf(khachMoiKyTruoc));

        // gia tri trung binh moi don = doanh thu ky / so don HOAN_THANH trong ky (chia 0 thi tra 0)
        tq.soDonHoanThanhThang = thongKeRepo.demDonHoanThanh(tuLuc, denLuc);
        tq.giaTriTrungBinhDon = tq.soDonHoanThanhThang == 0 ? BigDecimal.ZERO
                : tq.doanhThuThang.divide(BigDecimal.valueOf(tq.soDonHoanThanhThang), 0, RoundingMode.HALF_UP);

        // ---- khoi "Can xu ly" (viec ton dong NGAY BAY GIO, khong loc theo ky) ----
        tq.donChoXacNhan = tq.donMoi;
        tq.donDangGiao = hoaDonRepo.demCoDieuKien("x.trangThai = 'DANG_GIAO'");
        tq.tonKhoCanhBao = chiTietRepo.demCoDieuKien(TON_THAP);
        tq.khuyenMaiSapChay = khuyenMaiRepo.demCoDieuKien("x.trangThai = 'SAP_CHAY'");

        // ---- bieu do (giu nguyen: 7 ngay / 6 thang gan nhat) ----
        tq.kieuBieuDo = "thang".equals(kieuBieuDo) ? "thang" : "ngay";
        tq.bieuDo = "thang".equals(tq.kieuBieuDo) ? bieuDoThang(homNay) : bieuDoNgay(homNay);
        tq.coCauDanhMuc = coCauDanhMuc(tuLuc, denLuc);

        // ---- cac bang ----
        // don gan day khong lay GIO_HANG (gio hang chua phai don hang); tonKhoThap / topBanChay giu nguyen
        tq.donGanDay = hoaDonRepo.layCoDieuKien("x.trangThai not in ('GIO_HANG','CHO_THANH_TOAN')", "x.ngayDatHang desc", 5);
        tq.tonKhoThap = chiTietRepo.layCoDieuKien(TON_THAP, "x.soLuongTon asc", 5);
        tq.topBanChay = thongKeRepo.topBanChay(5);
        return tq;
    }

    /** yyyy-MM-dd -> LocalDate; null / rong / sai dinh dang -> null */
    private LocalDate docNgay(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // tang truong % = (nay - truoc) / truoc * 100, lam tron 1 so le. Ky truoc = 0 thi khong chia duoc
    private TangTruongDTO tinhTangTruong(BigDecimal nay, BigDecimal truoc) {
        if (truoc.signum() == 0) return new TangTruongDTO("", "flat", false);
        BigDecimal phanTram = nay.subtract(truoc).multiply(BigDecimal.valueOf(100))
                .divide(truoc, 1, RoundingMode.HALF_UP);
        if (phanTram.signum() == 0) return new TangTruongDTO("0%", "flat", true);
        String so = phanTram.stripTrailingZeros().toPlainString();      // 12.5 -> "12.5", 5.0 -> "5"
        return phanTram.signum() > 0
                ? new TangTruongDTO("+" + so + "%", "up", true)
                : new TangTruongDTO(so + "%", "down", true);            // so da co dau "-"
    }

    // ty trong moi danh muc = tien danh muc / tong tien * 100
    private List<CoCauDanhMucDTO> coCauDanhMuc(LocalDateTime tu, LocalDateTime den) {
        List<Object[]> dong = thongKeRepo.doanhThuTheoDanhMuc(tu, den);
        BigDecimal tong = BigDecimal.ZERO;
        for (Object[] d : dong) tong = tong.add(new BigDecimal(d[1].toString()));

        List<CoCauDanhMucDTO> ds = new ArrayList<CoCauDanhMucDTO>();
        for (Object[] d : dong) {
            BigDecimal tien = new BigDecimal(d[1].toString());
            int phanTram = tong.signum() == 0 ? 0
                    : tien.multiply(BigDecimal.valueOf(100)).divide(tong, 0, RoundingMode.HALF_UP).intValue();
            ds.add(new CoCauDanhMucDTO(d[0].toString(), tien, phanTram));
        }
        return ds;
    }

    // 7 cot: 6 ngay truoc + hom nay
    private List<CotBieuDoDTO> bieuDoNgay(LocalDate homNay) {
        LocalDate tu = homNay.minusDays(6);
        Map<String, BigDecimal> theoNgay = new HashMap<String, BigDecimal>();
        for (Object[] dong : thongKeRepo.doanhThuTheoNgay(tu.atStartOfDay())) {
            theoNgay.put(dong[0].toString().trim(), new BigDecimal(dong[1].toString()));
        }
        List<String> nhan = new ArrayList<String>();
        List<BigDecimal> giaTri = new ArrayList<BigDecimal>();
        for (int i = 0; i < 7; i++) {
            LocalDate ngay = tu.plusDays(i);
            nhan.add(nhanThu(ngay.getDayOfWeek()));
            BigDecimal v = theoNgay.get(ngay.toString());      // LocalDate.toString() = yyyy-MM-dd
            giaTri.add(v == null ? BigDecimal.ZERO : v);
        }
        return taoCot(nhan, giaTri);
    }

    // 6 cot: 5 thang truoc + thang nay
    private List<CotBieuDoDTO> bieuDoThang(LocalDate homNay) {
        YearMonth tu = YearMonth.from(homNay).minusMonths(5);
        Map<String, BigDecimal> theoThang = new HashMap<String, BigDecimal>();
        for (Object[] dong : thongKeRepo.doanhThuTheoThang(tu.atDay(1).atStartOfDay())) {
            theoThang.put(dong[0].toString().trim(), new BigDecimal(dong[1].toString()));
        }
        List<String> nhan = new ArrayList<String>();
        List<BigDecimal> giaTri = new ArrayList<BigDecimal>();
        for (int i = 0; i < 6; i++) {
            YearMonth thang = tu.plusMonths(i);
            nhan.add("T" + thang.getMonthValue());
            BigDecimal v = theoThang.get(thang.toString());    // YearMonth.toString() = yyyy-MM
            giaTri.add(v == null ? BigDecimal.ZERO : v);
        }
        return taoCot(nhan, giaTri);
    }

    // chieu cao cot = gia tri / gia tri lon nhat * 100 (%). Cot cuoi cung la "hom nay" -> to mau xanh la
    private List<CotBieuDoDTO> taoCot(List<String> nhan, List<BigDecimal> giaTri) {
        BigDecimal max = BigDecimal.ZERO;
        for (BigDecimal v : giaTri) if (v.compareTo(max) > 0) max = v;

        List<CotBieuDoDTO> ds = new ArrayList<CotBieuDoDTO>();
        for (int i = 0; i < nhan.size(); i++) {
            int phanTram = max.signum() == 0 ? 0 : giaTri.get(i).multiply(BigDecimal.valueOf(100)).divide(max, 0, BigDecimal.ROUND_HALF_UP).intValue();
            if (giaTri.get(i).signum() > 0 && phanTram < 3) phanTram = 3;   // co du lieu thi cot van nhin thay
            ds.add(new CotBieuDoDTO(nhan.get(i), giaTri.get(i), phanTram, i == nhan.size() - 1));
        }
        return ds;
    }

    private String nhanThu(DayOfWeek thu) {
        return thu == DayOfWeek.SUNDAY ? "CN" : "T" + (thu.getValue() + 1);   // MONDAY=1 -> T2
    }
}

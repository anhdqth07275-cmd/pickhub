package service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Xuat file .xlsx 5 sheet tu CUNG du lieu cua BaoCaoService.layTatCa(). Khong co sheet/bang khach hang. */
public class BaoCaoExcel {

    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final XSSFWorkbook wb = new XSSFWorkbook();
    private final DataFormat df = wb.createDataFormat();
    private final Map<String, CellStyle> cache = new HashMap<>();

    public static void ghi(OutputStream os, Map<String, Object> d) throws IOException {
        BaoCaoExcel x = new BaoCaoExcel();
        x.sheetTongQuan(d);
        x.sheetHoaDon(d);
        x.sheetSanPham(d);
        x.sheetNhanVien(d);
        x.sheetCoCau(d);
        x.sheetCaBanHang(d);
        x.wb.write(os);
        x.wb.close();
    }

    // ------------------------------------------------------------ du lieu tu Map
    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> ds(Map<String, Object> d, String k) { return (List<Map<String, Object>>) d.get(k); }
    @SuppressWarnings("unchecked")
    private static Map<String, Object> mp(Map<String, Object> d, String k) { return (Map<String, Object>) d.get(k); }
    private static BigDecimal bd(Object o) { return o == null ? BigDecimal.ZERO : new BigDecimal(o.toString()); }

    private static String nhanTrangThai(String ma) {
        switch (ma) {
            case "HOAN_THANH": return "Hoàn thành";
            case "DA_HUY": return "Đã hủy";
            case "HOAN_TRA": return "Hoàn trả";
            case "CHO_XAC_NHAN": return "Chờ xác nhận";
            case "DA_XAC_NHAN": return "Đã xác nhận";
            case "DANG_GIAO": return "Đang giao";
            default: return ma;
        }
    }

    // ------------------------------------------------------------ kieu o
    private XSSFColor mau(int r, int g, int b) { return new XSSFColor(new byte[]{(byte) r, (byte) g, (byte) b}, null); }

    /** fmt: T chu, C chu giua, M tien VND, N so nguyen, P phan tram, D ngay gio, X tieu de lon.
     *  muc: 0 dong chan, 1 dong le, 2 dong tong, 3 header bang, 4 nhan. */
    private CellStyle kieu(char fmt, int muc) {
        return cache.computeIfAbsent(fmt + "" + muc, key -> {
            XSSFCellStyle s = wb.createCellStyle();
            XSSFFont f = wb.createFont();
            s.setVerticalAlignment(VerticalAlignment.CENTER);
            if (fmt != 'X') {
                s.setBorderTop(BorderStyle.THIN); s.setBorderBottom(BorderStyle.THIN);
                s.setBorderLeft(BorderStyle.THIN); s.setBorderRight(BorderStyle.THIN);
                short xam = IndexedColors.GREY_40_PERCENT.getIndex();
                s.setTopBorderColor(xam); s.setBottomBorderColor(xam); s.setLeftBorderColor(xam); s.setRightBorderColor(xam);
            }
            switch (fmt) {
                case 'M': s.setDataFormat(df.getFormat("#,##0\" ₫\"")); s.setAlignment(HorizontalAlignment.RIGHT); break;
                case 'N': s.setDataFormat(df.getFormat("#,##0")); s.setAlignment(HorizontalAlignment.RIGHT); break;
                case 'P': s.setDataFormat(df.getFormat("0.0\"%\"")); s.setAlignment(HorizontalAlignment.RIGHT); break;
                case 'D': s.setDataFormat(df.getFormat("dd/MM/yyyy HH:mm")); s.setAlignment(HorizontalAlignment.CENTER); break;
                case 'C': s.setAlignment(HorizontalAlignment.CENTER); break;
                case 'X': s.setAlignment(HorizontalAlignment.CENTER); f.setBold(true); f.setFontHeightInPoints((short) 16); break;
                default: s.setAlignment(HorizontalAlignment.LEFT);
            }
            switch (muc) {
                case 1: fill(s, mau(0xF4, 0xF9, 0xE6)); break;
                case 2: fill(s, mau(0xDD, 0xE9, 0xB5)); f.setBold(true); break;
                case 3: fill(s, mau(0x9A, 0xCD, 0x32)); f.setBold(true); s.setAlignment(HorizontalAlignment.CENTER); s.setWrapText(true); break;
                case 4: fill(s, mau(0xEE, 0xF5, 0xDA)); f.setBold(true); break;
                default:
            }
            s.setFont(f);
            return s;
        });
    }

    private void fill(XSSFCellStyle s, XSSFColor c) { s.setFillForegroundColor(c); s.setFillPattern(FillPatternType.SOLID_FOREGROUND); }

    /** HOAN_THANH xanh la, DA_HUY do, HOAN_TRA cam; trang thai khac: trung tinh. */
    private CellStyle kieuTrangThai(String ma) {
        return cache.computeIfAbsent("S" + ma, key -> {
            XSSFCellStyle s = wb.createCellStyle();
            XSSFFont f = wb.createFont();
            f.setBold(true);
            XSSFColor nen, chu;
            switch (ma) {
                case "HOAN_THANH": nen = mau(0xC6, 0xEF, 0xCE); chu = mau(0x00, 0x61, 0x00); break;
                case "DA_HUY": nen = mau(0xFF, 0xC7, 0xCE); chu = mau(0x9C, 0x00, 0x06); break;
                case "HOAN_TRA": nen = mau(0xF8, 0xCB, 0xAD); chu = mau(0x83, 0x3C, 0x0B); break;
                default: nen = mau(0xED, 0xED, 0xED); chu = mau(0x40, 0x40, 0x40);
            }
            f.setColor(chu);
            fill(s, nen);
            s.setFont(f);
            s.setAlignment(HorizontalAlignment.CENTER);
            s.setVerticalAlignment(VerticalAlignment.CENTER);
            s.setBorderTop(BorderStyle.THIN); s.setBorderBottom(BorderStyle.THIN);
            s.setBorderLeft(BorderStyle.THIN); s.setBorderRight(BorderStyle.THIN);
            return s;
        });
    }

    // ------------------------------------------------------------ ham ve
    private void o(Row r, int c, Object v, char fmt, int muc) {
        Cell cell = r.createCell(c);
        cell.setCellStyle(kieu(fmt, muc));
        if (v == null) cell.setCellValue("");
        else if (v instanceof Number) cell.setCellValue(((Number) v).doubleValue());
        else if (v instanceof LocalDateTime) cell.setCellValue((LocalDateTime) v);
        else cell.setCellValue(v.toString());
    }

    private int tieuDe(Sheet s, int r, String text, int soCot) {
        Row row = s.createRow(r);
        row.setHeightInPoints(30);
        o(row, 0, text, 'X', 0);
        s.addMergedRegion(new CellRangeAddress(r, r, 0, soCot - 1));
        return r + 1;
    }

    private int muc(Sheet s, int r, String text, int soCot) {
        Row row = s.createRow(r);
        for (int c = 0; c < soCot; c++) o(row, c, c == 0 ? text : "", 'T', 4);
        return r + 1;
    }

    private int dong(Sheet s, int r, Object[] vals, String fm, int muc) {
        Row row = s.createRow(r);
        for (int c = 0; c < vals.length; c++) {
            char f = fm.charAt(c);
            if (f == 'S') {
                String ma = String.valueOf(vals[c]);
                Cell cell = row.createCell(c);
                cell.setCellValue(nhanTrangThai(ma));
                cell.setCellStyle(kieuTrangThai(ma));
            } else o(row, c, vals[c], f, muc);
        }
        return r + 1;
    }

    private int dauBang(Sheet s, int r, String... hdr) {
        Row h = s.createRow(r);
        h.setHeightInPoints(26);
        for (int i = 0; i < hdr.length; i++) o(h, i, hdr[i], 'T', 3);
        return r + 1;
    }

    /** Ve ca bang; tong = null thi khong co dong tong cong. */
    private int bang(Sheet s, int r, String[] hdr, String fm, List<Object[]> rows, Object[] tong) {
        r = dauBang(s, r, hdr);
        int i = 0;
        for (Object[] v : rows) r = dong(s, r, v, fm, i++ % 2);
        if (tong != null) r = dong(s, r, tong, fm.replace('S', 'T'), 2);
        return r;
    }

    private void hoanTat(Sheet s, int soCot) {
        for (int c = 0; c < soCot; c++) {
            s.autoSizeColumn(c);
            int w = Math.min(Math.max(s.getColumnWidth(c) + 1024, 12 * 256), 60 * 256);
            s.setColumnWidth(c, w);
        }
        s.setDisplayGridlines(false);
    }

    // ------------------------------------------------------------ bang dung chung (Sheet 1 va Sheet 5)
    private int bangKenh(Sheet s, int r, Map<String, Object> d) {
        List<Object[]> rows = new ArrayList<>();
        long don = 0; BigDecimal dt = BigDecimal.ZERO, ty = BigDecimal.ZERO;
        for (Map<String, Object> x : ds(d, "coCauKenh")) {
            rows.add(new Object[]{x.get("ten"), x.get("doanhThu"), x.get("soDon"), x.get("tyTrong")});
            don += ((Number) x.get("soDon")).longValue(); dt = dt.add(bd(x.get("doanhThu"))); ty = ty.add(bd(x.get("tyTrong")));
        }
        return bang(s, r, new String[]{"Kênh bán", "Doanh thu", "Số đơn thành công", "Tỷ trọng doanh thu"}, "TMNP", rows,
                new Object[]{"Tổng cộng", dt, don, ty});
    }

    private int bangThanhToan(Sheet s, int r, Map<String, Object> d) {
        List<Object[]> rows = new ArrayList<>();
        long don = 0; BigDecimal dt = BigDecimal.ZERO, ty = BigDecimal.ZERO;
        for (Map<String, Object> x : ds(d, "coCauThanhToan")) {
            rows.add(new Object[]{x.get("ten"), x.get("doanhThu"), x.get("soDon"), x.get("tyTrong")});
            don += ((Number) x.get("soDon")).longValue(); dt = dt.add(bd(x.get("doanhThu"))); ty = ty.add(bd(x.get("tyTrong")));
        }
        return bang(s, r, new String[]{"Phương thức thanh toán", "Doanh thu", "Số đơn", "Tỷ trọng doanh thu"}, "TMNP", rows,
                new Object[]{"Tổng cộng", dt, don, ty});
    }

    private int bangDanhMuc(Sheet s, int r, Map<String, Object> d) {
        List<Object[]> rows = new ArrayList<>();
        long sl = 0; BigDecimal dt = BigDecimal.ZERO, ty = BigDecimal.ZERO;
        for (Map<String, Object> x : ds(d, "coCauDanhMuc")) {
            rows.add(new Object[]{x.get("ten"), x.get("doanhThu"), x.get("soLuong"), x.get("tyTrong")});
            sl += ((Number) x.get("soLuong")).longValue(); dt = dt.add(bd(x.get("doanhThu"))); ty = ty.add(bd(x.get("tyTrong")));
        }
        return bang(s, r, new String[]{"Danh mục sản phẩm", "Doanh thu (chưa trừ phiếu giảm giá)", "Số lượng bán", "Tỷ trọng doanh thu"}, "TMNP", rows,
                new Object[]{"Tổng cộng", dt, sl, ty});
    }

    private int bangTrangThai(Sheet s, int r, Map<String, Object> d) {
        List<Object[]> rows = new ArrayList<>();
        for (Map<String, Object> x : ds(d, "coCauTrangThai")) {
            boolean coSo = x.get("soDon") != null;
            rows.add(new Object[]{x.get("ma"), coSo ? x.get("soDon") : "Chưa hỗ trợ",
                    coSo ? x.get("giaTri") : "Chưa hỗ trợ", coSo ? x.get("tyLe") : "Chưa hỗ trợ"});
        }
        return bang(s, r, new String[]{"Trạng thái", "Số đơn", "Tổng giá trị", "Tỷ lệ đơn"}, "SNMP", rows, null);
    }

    private int bangThoiGian(Sheet s, int r, Map<String, Object> d) {
        List<Object[]> rows = new ArrayList<>();
        long don = 0; BigDecimal dt = BigDecimal.ZERO;
        for (Map<String, Object> x : ds(d, "chuoi")) {
            rows.add(new Object[]{x.get("nhan"), x.get("doanhThu"), x.get("soDon"), x.get("aov")});
            don += ((Number) x.get("soDon")).longValue(); dt = dt.add(bd(x.get("doanhThu")));
        }
        BigDecimal aov = don == 0 ? BigDecimal.ZERO : dt.divide(BigDecimal.valueOf(don), 0, java.math.RoundingMode.HALF_UP);
        String cot = (Boolean) d.get("theoThang") ? "Tháng" : "Ngày";
        return bang(s, r, new String[]{cot, "Doanh thu thuần", "Số đơn thành công", "AOV"}, "TMNM", rows,
                new Object[]{"Tổng cộng", dt, don, aov});
    }

    // ------------------------------------------------------------ SHEET 1
    private void sheetTongQuan(Map<String, Object> d) {
        Sheet s = wb.createSheet("1. Tổng quan kinh doanh");
        int cot = 4;
        int r = tieuDe(s, 0, "PICKHUB – BÁO CÁO KINH DOANH", cot);
        r++;
        Object[][] info = {
                {"Hệ thống", "PICKHUB"},
                {"Tiêu đề báo cáo", "Tổng quan kết quả kinh doanh"},
                {"Từ ngày", ((LocalDate) d.get("tuNgay")).format(DMY)},
                {"Đến ngày", ((LocalDate) d.get("denNgay")).format(DMY)},
                {"Kênh bán", d.get("kenhNhan")},
                {"Thời điểm xuất báo cáo", d.get("thoiDiemXuat")}};
        for (Object[] i : info) {
            Row row = s.createRow(r++);
            o(row, 0, i[0], 'T', 4);
            o(row, 1, i[1], i[1] instanceof LocalDateTime ? 'D' : 'C', 0);
        }
        s.createFreezePane(0, 1);
        r++;

        Map<String, Object> k = mp(d, "kpi");
        r = muc(s, r, "CHỈ SỐ KPI", cot);
        r = dauBang(s, r, "Chỉ số", "Giá trị", "Ghi chú");
        Object[][] kpi = {
                {"Tổng doanh thu thuần", k.get("doanhThu"), "Tổng tongTien đơn hoàn thành (đã trừ phiếu giảm giá)", "TMT"},
                {"Số đơn hàng thành công", k.get("soDon"), "Tính theo ngày giao thành công", "TNT"},
                {"Giá trị đơn hàng trung bình (AOV)", k.get("aov"), "Doanh thu thuần / số đơn thành công", "TMT"},
                {"Số đơn hàng bị hủy", k.get("soDonHuy"), "Tính theo ngày hủy", "TNT"},
                {"Số đơn hàng hoàn trả", "Chưa hỗ trợ", "CSDL chưa có trạng thái hoàn trả", "TTT"},
                {"Tổng giá trị thất thoát", k.get("thatThoat"), "Giá trị đơn hủy (hoàn trả chưa hỗ trợ)", "TMT"}};
        int i = 0;
        for (Object[] v : kpi) r = dong(s, r, new Object[]{v[0], v[1], v[2]}, (String) v[3], i++ % 2);
        r++;

        Map<String, Object> ss = mp(d, "soSanh");
        r = muc(s, r, "SO SÁNH VỚI KỲ TRƯỚC (" + ((LocalDate) ss.get("tuNgayTruoc")).format(DMY) + " – "
                + ((LocalDate) ss.get("denNgayTruoc")).format(DMY) + ")", cot);
        r = dauBang(s, r, "Chỉ số", "Kỳ này", "Kỳ trước", "Chênh lệch");
        Object[][] sosanh = {
                {"Doanh thu thuần", k.get("doanhThu"), ss.get("doanhThuTruoc"), ss.get("doanhThuDoi"), "TMMP"},
                {"Số đơn thành công", k.get("soDon"), ss.get("soDonTruoc"), ss.get("soDonDoi"), "TNNP"}};
        i = 0;
        for (Object[] v : sosanh)
            r = dong(s, r, new Object[]{v[0], v[1], v[2], v[3] == null ? "Không có dữ liệu kỳ trước" : v[3]},
                    v[3] == null ? ((String) v[4]).substring(0, 3) + "T" : (String) v[4], i++ % 2);
        r++;

        r = muc(s, r, "SO SÁNH DOANH THU POS VÀ ONLINE", cot);
        r = bangKenh(s, r, d) + 1;
        r = muc(s, r, "TỶ LỆ ĐƠN HOÀN THÀNH / HỦY / HOÀN TRẢ", cot);
        r = bangTrangThai(s, r, d) + 1;
        r = muc(s, r, "DOANH THU THEO " + ((Boolean) d.get("theoThang") ? "THÁNG" : "NGÀY"), cot);
        bangThoiGian(s, r, d);
        hoanTat(s, cot);
    }

    // ------------------------------------------------------------ SHEET 2
    private void sheetHoaDon(Map<String, Object> d) {
        Sheet s = wb.createSheet("2. Chi tiết hóa đơn");
        int cot = 11;
        int r = tieuDe(s, 0, "CHI TIẾT HÓA ĐƠN ĐỐI SOÁT TRONG KỲ", cot);
        Row ghiChu = s.createRow(r++);
        o(ghiChu, 0, "Gồm đơn đặt, giao thành công hoặc hủy trong kỳ. Tổng cộng chỉ cộng đơn hoàn thành thuộc doanh thu thuần của kỳ.", 'T', 0);
        s.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, cot - 1));

        List<Object[]> rows = new ArrayList<>();
        BigDecimal tien = BigDecimal.ZERO, giam = BigDecimal.ZERO;
        int stt = 1;
        for (Map<String, Object> h : ds(d, "hoaDon")) {
            rows.add(new Object[]{stt++, "#" + h.get("maTraCuu"), h.get("ngayDatHangDt"), h.get("khachHang"), h.get("soDienThoai"),
                    h.get("kenhBan"), h.get("nhanVien") == null ? "—" : h.get("nhanVien"), h.get("phuongThuc"),
                    h.get("tongTien"), h.get("soTienGiam"), h.get("trangThai")});
            if (Boolean.TRUE.equals(h.get("ghiNhanDoanhThu"))) { tien = tien.add(bd(h.get("tongTien"))); giam = giam.add(bd(h.get("soTienGiam"))); }
        }
        int dau = r;
        r = bang(s, r, new String[]{"STT", "Mã đơn hàng", "Ngày tạo", "Tên khách hàng", "Số điện thoại", "Kênh bán", "Nhân viên xử lý",
                        "Phương thức thanh toán", "Tổng tiền", "Giảm giá", "Trạng thái"}, "CTDTTTTTMMS", rows,
                new Object[]{"", "TỔNG CỘNG (đơn hoàn thành thuộc kỳ)", "", "", "", "", "", "", tien, giam, ""});
        s.setAutoFilter(new CellRangeAddress(dau, dau + rows.size(), 0, cot - 1));
        s.createFreezePane(0, dau + 1);
        hoanTat(s, cot);
    }

    // ------------------------------------------------------------ SHEET 3
    private void sheetSanPham(Map<String, Object> d) {
        Sheet s = wb.createSheet("3. Thống kê sản phẩm");
        int cot = 6;
        YearMonth th = (YearMonth) d.get("thangTopSp");
        int r = tieuDe(s, 0, "TOP 10 SẢN PHẨM BÁN CHẠY – THÁNG " + String.format("%02d/%d", th.getMonthValue(), th.getYear()), cot);
        Row n = s.createRow(r++);
        o(n, 0, "Chỉ tính đơn hoàn thành. Doanh thu sản phẩm chưa trừ phiếu giảm giá cả hóa đơn.", 'T', 0);
        s.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, cot - 1));

        Map<String, Object> nb = mp(d, "noiBat");
        String[][] tieu = {{"Sản phẩm có doanh thu cao nhất", "doanhThuCaoNhat"}, {"Sản phẩm có số lượng bán cao nhất", "soLuongCaoNhat"}};
        for (String[] t : tieu) {
            Row row = s.createRow(r++);
            o(row, 0, t[0], 'T', 4);
            s.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, 1));
            o(row, 1, "", 'T', 4);
            @SuppressWarnings("unchecked") Map<String, Object> sp = (Map<String, Object>) nb.get(t[1]);
            String text = sp == null ? "Không có dữ liệu" : sp.get("tenSanPham") + " (" + sp.get("maHang") + ") – SL " + sp.get("soLuong")
                    + ", doanh thu " + String.format("%,d", ((BigDecimal) sp.get("doanhThu")).longValue()) + " ₫";
            o(row, 2, text, 'T', 0);
            s.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 2, cot - 1));
        }
        r++;

        List<Object[]> rows = new ArrayList<>();
        long sl = 0; BigDecimal dt = BigDecimal.ZERO, ty = BigDecimal.ZERO;
        for (Map<String, Object> x : ds(d, "topSp")) {
            rows.add(new Object[]{x.get("hang"), x.get("maHang"), x.get("tenSanPham"), x.get("soLuong"), x.get("doanhThu"), x.get("tyTrong")});
            sl += ((Number) x.get("soLuong")).longValue(); dt = dt.add(bd(x.get("doanhThu"))); ty = ty.add(bd(x.get("tyTrong")));
        }
        int dau = r;
        bang(s, r, new String[]{"Hạng", "Mã SKU", "Tên sản phẩm", "Tổng số lượng bán", "Tổng doanh thu", "Tỷ trọng doanh thu"},
                "CTTNMP", rows, new Object[]{"", "TỔNG TOP 10", "", sl, dt, ty});
        s.setAutoFilter(new CellRangeAddress(dau, dau + rows.size(), 0, cot - 1));
        s.createFreezePane(0, dau + 1);
        hoanTat(s, cot);
    }

    // ------------------------------------------------------------ SHEET 4
    private void sheetNhanVien(Map<String, Object> d) {
        Sheet s = wb.createSheet("4. Hiệu suất nhân viên");
        int cot = 8;
        int r = tieuDe(s, 0, "HIỆU SUẤT NHÂN VIÊN", cot);
        Row n = s.createRow(r++);
        o(n, 0, "Chỉ tính đơn hoàn thành; nhân viên là người xác nhận đơn. Tỷ trọng so với tổng doanh thu thuần của kỳ.", 'T', 0);
        s.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, cot - 1));

        List<Object[]> rows = new ArrayList<>();
        long don = 0, pos = 0, onl = 0; BigDecimal dt = BigDecimal.ZERO, ty = BigDecimal.ZERO;
        for (Map<String, Object> x : ds(d, "nhanVien")) {
            rows.add(new Object[]{x.get("hang"), x.get("hoTen"), x.get("soDon"), x.get("soDonTaiQuay"), x.get("soDonOnline"),
                    x.get("doanhThu"), x.get("tbDon"), x.get("tyTrong")});
            don += ((Number) x.get("soDon")).longValue(); pos += ((Number) x.get("soDonTaiQuay")).longValue();
            onl += ((Number) x.get("soDonOnline")).longValue(); dt = dt.add(bd(x.get("doanhThu"))); ty = ty.add(bd(x.get("tyTrong")));
        }
        BigDecimal tb = don == 0 ? BigDecimal.ZERO : dt.divide(BigDecimal.valueOf(don), 0, java.math.RoundingMode.HALF_UP);
        int dau = r;
        bang(s, r, new String[]{"Xếp hạng", "Tên nhân viên", "Đơn thành công", "Đơn POS", "Đơn ONLINE", "Tổng doanh thu", "Doanh thu TB/đơn", "Tỷ trọng đóng góp"},
                "CTNNNMMP", rows, new Object[]{"", "TỔNG CỘNG", don, pos, onl, dt, tb, ty});
        s.setAutoFilter(new CellRangeAddress(dau, dau + rows.size(), 0, cot - 1));
        s.createFreezePane(0, dau + 1);
        hoanTat(s, cot);
    }

    // ------------------------------------------------------------ SHEET 6: CA BAN HANG
    private void sheetCaBanHang(Map<String, Object> d) {
        Sheet s = wb.createSheet("6. Ca bán hàng");
        int cot = 13;
        int r = tieuDe(s, 0, "CA BÁN HÀNG ĐÃ CHỐT TRONG KỲ", cot);
        Row n = s.createRow(r++);
        o(n, 0, "Doanh thu bán hàng (từ hóa đơn), Tiền thừa trả khách (tiền trả lại) và Thu/Chi phát sinh được tách riêng. Dòng tiền ròng = Doanh thu + Thu - Chi.", 'T', 0);
        s.addMergedRegion(new CellRangeAddress(r - 1, r - 1, 0, cot - 1));

        List<Object[]> rows = new ArrayList<>();
        List<Map<String, Object>> dsCa = ds(d, "caBanHang");
        if (dsCa != null) {
            for (Map<String, Object> c : dsCa) {
                BigDecimal rong = bd(c.get("doanhThu")).add(bd(c.get("thuPhatSinh"))).subtract(bd(c.get("chiPhatSinh")));
                rows.add(new Object[]{"#" + c.get("maCa"), c.get("nhanVien"), c.get("dongCa"), c.get("doanhThu"), c.get("doanhThuTienMat"),
                        c.get("doanhThuQr"), c.get("doanhThuThe"), c.get("tienNhan"), c.get("tienThua"), c.get("thuPhatSinh"),
                        c.get("chiPhatSinh"), rong, c.get("chenhLech")});
            }
        }
        Map<String, Object> t = mp(d, "tongCa");
        int dau = r;
        bang(s, r, new String[]{"Ca", "Thu ngân", "Đóng ca", "Doanh thu bán hàng", "Doanh thu tiền mặt", "Doanh thu QR/CK", "Doanh thu thẻ", "Khách đưa (tiền mặt)",
                        "Tiền thừa trả khách", "Thu phát sinh", "Chi phát sinh", "Dòng tiền ròng", "Chênh lệch két"},
                "CCDMMMMMMMMMM", rows, new Object[]{"TỔNG", "", "", t.get("doanhThu"), t.get("doanhThuTienMat"), t.get("doanhThuQr"), t.get("doanhThuThe"),
                        t.get("tienNhan"), t.get("tienThua"), t.get("thuPhatSinh"), t.get("chiPhatSinh"), t.get("dongTienRong"), t.get("chenhLech")});
        s.createFreezePane(0, dau + 1);
        hoanTat(s, cot);
    }

    // ------------------------------------------------------------ SHEET 5
    private void sheetCoCau(Map<String, Object> d) {
        Sheet s = wb.createSheet("5. Cơ cấu doanh thu");
        int cot = 4;
        int r = tieuDe(s, 0, "CƠ CẤU DOANH THU", cot);
        s.createFreezePane(0, 1);
        r = muc(s, r + 1, "A. THEO KÊNH BÁN", cot);
        r = bangKenh(s, r, d) + 1;
        r = muc(s, r, "B. THEO PHƯƠNG THỨC THANH TOÁN", cot);
        r = bangThanhToan(s, r, d) + 1;
        r = muc(s, r, "C. THEO DANH MỤC SẢN PHẨM", cot);
        r = bangDanhMuc(s, r, d) + 1;
        r = muc(s, r, "D. THEO TRẠNG THÁI ĐƠN HÀNG", cot);
        r = bangTrangThai(s, r, d) + 1;
        r = muc(s, r, "E. THEO THỜI GIAN (" + ((Boolean) d.get("theoThang") ? "THÁNG" : "NGÀY") + ")", cot);
        bangThoiGian(s, r, d);
        hoanTat(s, cot);
    }
}
package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BaoCaoExcel;
import service.BaoCaoService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Chi QUAN_LY / QUAN_TRI duoc vao: cau hinh trong PhanQuyenFilter cho /wp-admin/bao-cao/**. */
@WebServlet(urlPatterns = "/wp-admin/bao-cao/*")
public class BaoCaoServlet extends HttpServlet {

    private static final long TOI_DA_NGAY = 366;
    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final BaoCaoService service = new BaoCaoService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) trang(req, resp);
        else if (path.equals("/top-san-pham")) topSanPham(req, resp);
        else if (path.equals("/xuat-excel")) xuatExcel(req, resp);
        else resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    // ---------------------------------------------------- GET /wp-admin/bao-cao
    private void trang(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate[] ky = docKhoang(req);
        String kenh = docKenh(req);
        Map<String, Object> d = service.layTatCa(ky[0], ky[1], kenh, docThang(req.getParameter("thangTopSp")));

        // header.jspf dung 2 bien nay: menu -> chi mo nhom menu dung va to sang muc "Bao cao"; tieuDe -> <h1> va <title>.
        // Thieu "menu" thi fn:contains(..., "") luon dung -> sidebar bung het moi nhom con.
        req.setAttribute("menu", "bao-cao");
        req.setAttribute("tieuDe", "Báo cáo kinh doanh");
        d.forEach(req::setAttribute); // kpi, soSanh, chuoi, topSp, noiBat, nhanVien, coCau*, coCauDanhMuc, hoaDon, tuNgay, denNgay...
        req.setAttribute("kenh", kenh);
        req.setAttribute("thangTopSp", d.get("thangTopSp").toString());
        req.setAttribute("chartData", jsonChoScript(duLieuBieuDo(d)));
        req.getRequestDispatcher("/trang-chu-backend/bao-cao.jsp").forward(req, resp);
    }

    // ---------------------------------------------------- du lieu cho Chart.js (1 doi tuong JSON duy nhat)
    /** Gom du lieu 4 bieu do: cot+duong theo ngay/thang, Top san pham, doughnut danh muc, doughnut phuong thuc thanh toan. */
    private static Map<String, Object> duLieuBieuDo(Map<String, Object> d) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("thoiGian", tach(ds(d, "chuoi"), "nhan", "doanhThu", "soDon"));
        out.put("topSp", tach(ds(d, "topSp"), "maHang", "soLuong", "doanhThu", "tenSanPham"));
        out.put("danhMuc", tach(ds(d, "coCauDanhMuc"), "ten", "doanhThu"));
        out.put("thanhToan", tach(ds(d, "coCauThanhToan"), "ten", "doanhThu"));
        return out;
    }

    /** Tach List<Map> thanh {nhan:[..], v1:[..], v2:[..], ten:[..]}: cot dau = nhan, cac cot sau lay theo ten khoa. */
    private static Map<String, Object> tach(List<Map<String, Object>> ds, String khoaNhan, String... khoaGiaTri) {
        Map<String, Object> m = new LinkedHashMap<>();
        List<Object> nhan = new ArrayList<>();
        for (Map<String, Object> r : ds) nhan.add(r.get(khoaNhan));
        m.put("nhan", nhan);
        for (String k : khoaGiaTri) {
            List<Object> v = new ArrayList<>();
            for (Map<String, Object> r : ds) v.add(r.get(k));
            m.put(k, v);
        }
        return m;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> ds(Map<String, Object> d, String khoa) {
        Object o = d.get(khoa);
        return o == null ? new ArrayList<Map<String, Object>>() : (List<Map<String, Object>>) o;
    }

    /** JSON nhung vao <script>: thay '<' '>' '&' bang ma Unicode (u003c...) de ten san pham co "</script>" khong pha vo trang. */
    private String jsonChoScript(Object o) throws IOException {
        return mapper.writeValueAsString(o).replace("<", "\\u003c").replace(">", "\\u003e").replace("&", "\\u0026");
    }

    // ---------------------------------------------------- GET /wp-admin/bao-cao/top-san-pham?thang=yyyy-MM&kenh=
    private void topSanPham(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        try {
            YearMonth thang = YearMonth.parse(req.getParameter("thang"));
            mapper.writeValue(resp.getWriter(),
                    service.layTopSanPhamTheoThang(thang.getYear(), thang.getMonthValue(), docKenh(req)));
        } catch (DateTimeParseException | NullPointerException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(resp.getWriter(), Map.of("loi", "Tháng không hợp lệ, cần định dạng yyyy-MM"));
        }
    }

    // ---------------------------------------------------- GET /wp-admin/bao-cao/xuat-excel
    private void xuatExcel(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LocalDate[] ky = docKhoang(req);
        byte[] data;
        try {
            Map<String, Object> d = service.layTatCa(ky[0], ky[1], docKenh(req), docThang(req.getParameter("thangTopSp")));
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            BaoCaoExcel.ghi(bos, d);
            data = bos.toByteArray(); // ghi vao bo nho truoc: loi thi tra 500 sach, khong gui file hong
        } catch (Exception e) {
            log("Loi xuat Excel bao cao", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể xuất báo cáo");
            return;
        }
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyyMMdd");
        String ten = "PICKHUB_BaoCao_" + ky[0].format(f) + "_" + ky[1].format(f) + ".xlsx"; // chi ky tu ASCII
        resp.setContentType(XLSX);
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + ten + "\"");
        resp.setHeader("Cache-Control", "no-store");
        resp.setContentLength(data.length);
        resp.getOutputStream().write(data);
        resp.getOutputStream().flush();
    }

    // ---------------------------------------------------- doc & kiem tra tham so
    private static LocalDate[] docKhoang(HttpServletRequest req) {
        LocalDate den = parseNgay(req.getParameter("denNgay"), LocalDate.now());
        LocalDate tu = parseNgay(req.getParameter("tuNgay"), den.minusDays(6));
        if (tu.isAfter(den)) { LocalDate t = tu; tu = den; den = t; }
        if (ChronoUnit.DAYS.between(tu, den) + 1 > TOI_DA_NGAY) tu = den.minusDays(TOI_DA_NGAY - 1);
        return new LocalDate[]{tu, den};
    }

    /** Tra ve ALL / POS / ONLINE (gia tri dung cho dropdown). */
    private static String docKenh(HttpServletRequest req) {
        String k = BaoCaoService.chuanHoaKenh(req.getParameter("kenh"));
        return k == null ? "ALL" : (k.equals("TAI_QUAY") ? "POS" : "ONLINE");
    }

    private static LocalDate parseNgay(String s, LocalDate macDinh) {
        try { return (s == null || s.isBlank()) ? macDinh : LocalDate.parse(s); }
        catch (DateTimeParseException e) { return macDinh; }
    }

    private static YearMonth docThang(String s) {
        try { return (s == null || s.isBlank()) ? YearMonth.now() : YearMonth.parse(s); }
        catch (DateTimeParseException e) { return YearMonth.now(); }
    }
}
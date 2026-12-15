package com.pickhub.controller;

import com.pickhub.dto.KhachThanhVienDTO;
import com.pickhub.entity.NhanVien;
import com.pickhub.service.IThanhVienService;
import com.pickhub.service.impl.ThanhVienServiceImpl;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.PhienPosUtil;
import com.pickhub.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Man hinh quan ly khach hang thanh vien (mo tu POS hoac menu admin):
 *   GET  /pos/khach-hang               -> danh sach + o tim + form them khach
 *   POST /pos/khach-hang               -> tao khach moi roi chuyen sang man hinh chi tiet
 *   GET  /pos/khach-hang/chi-tiet?id=  -> Customer 360: thong tin, hang, tien trinh, thong ke, lich su giao dich, sao ke diem + hang
 *        loc thoi gian (tuy chon): &tuNgay=yyyy-MM-ddTHH:mm &denNgay=yyyy-MM-ddTHH:mm (nhan ca yyyy-MM-dd), de trong = khong gioi han
 */
@WebServlet({"/pos/khach-hang", "/pos/khach-hang/chi-tiet"})
public class PosKhachHangServlet extends HttpServlet {

    private static final java.time.format.DateTimeFormatter DINH_DANG_O_NHAP = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final IThanhVienService thanhVienService = new ThanhVienServiceImpl();

    /**
     * Doc moc thoi gian tu o nhap datetime-local (yyyy-MM-ddTHH:mm[:ss]) hoac chi ngay (yyyy-MM-dd).
     * Chi co ngay: moc dau = 00:00:00, moc cuoi = 23:59:59. Moc cuoi chi co gio phut thi tinh den het giay :59. Rong / sai dinh dang = null (khong loc).
     */
    private static LocalDateTime docThoiGian(HttpServletRequest yeuCau, String ten, boolean laMocCuoi) {
        String chuoi = ServletUtil.docChuoi(yeuCau, ten);
        if (chuoi.isEmpty()) {
            return null;
        }
        try {
            if (chuoi.length() <= 10) {
                LocalDate ngay = LocalDate.parse(chuoi);
                return laMocCuoi ? ngay.atTime(LocalTime.of(23, 59, 59)) : ngay.atStartOfDay();
            }
            LocalDateTime tg = LocalDateTime.parse(chuoi);
            return laMocCuoi && chuoi.length() <= 16 ? tg.withSecond(59) : tg;
        } catch (DateTimeParseException loi) {
            return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws ServletException, IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);
        if (nhanVien == null) {
            phanHoi.sendRedirect(yeuCau.getContextPath() + "/dang-nhap");
            return;
        }
        yeuCau.setAttribute("laQuanLy", PhienPosUtil.laQuanLy(nhanVien));
        try {
            if (yeuCau.getServletPath().endsWith("/chi-tiet")) {
                LocalDateTime tu = docThoiGian(yeuCau, "tuNgay", false);
                LocalDateTime den = docThoiGian(yeuCau, "denNgay", true);
                if (tu != null && den != null && tu.isAfter(den)) {
                    yeuCau.setAttribute("loiLoc", "Thời gian bắt đầu phải trước thời gian kết thúc — đang hiển thị toàn bộ.");
                    tu = null;
                    den = null;
                }
                yeuCau.setAttribute("locTu", tu == null ? "" : tu.format(DINH_DANG_O_NHAP));
                yeuCau.setAttribute("locDen", den == null ? "" : den.format(DINH_DANG_O_NHAP));
                yeuCau.setAttribute("coLoc", tu != null || den != null);
                yeuCau.setAttribute("kh360", thanhVienService.xemChiTiet(ServletUtil.docLong(yeuCau, "id"), tu, den));
                yeuCau.getRequestDispatcher("/jsp/pos/khach-hang-chi-tiet.jsp").forward(yeuCau, phanHoi);
                return;
            }
            yeuCau.setAttribute("danhSach", thanhVienService.timKiem(ServletUtil.docChuoi(yeuCau, "tuKhoa")));
        } catch (NghiepVuException loi) {
            yeuCau.setAttribute("loi", loi.getMessage());
        }
        yeuCau.getRequestDispatcher("/jsp/pos/khach-hang.jsp").forward(yeuCau, phanHoi);
    }

    @Override
    protected void doPost(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws ServletException, IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);
        if (nhanVien == null) {
            phanHoi.sendRedirect(yeuCau.getContextPath() + "/dang-nhap");
            return;
        }
        yeuCau.setCharacterEncoding("UTF-8");
        try {
            KhachThanhVienDTO khach = thanhVienService.taoNhanh(ServletUtil.docChuoi(yeuCau, "hoTen"), ServletUtil.docChuoi(yeuCau, "sdt"),
                    ServletUtil.docChuoi(yeuCau, "ngaySinh"), ServletUtil.docChuoi(yeuCau, "gioiTinh"), ServletUtil.docChuoi(yeuCau, "ghiChu"));
            phanHoi.sendRedirect(yeuCau.getContextPath() + "/pos/khach-hang/chi-tiet?id=" + khach.getId());
        } catch (NghiepVuException loi) {
            yeuCau.setAttribute("loi", loi.getMessage());
            yeuCau.setAttribute("laQuanLy", PhienPosUtil.laQuanLy(nhanVien));
            yeuCau.setAttribute("danhSach", thanhVienService.timKiem(""));
            yeuCau.getRequestDispatcher("/jsp/pos/khach-hang.jsp").forward(yeuCau, phanHoi);
        }
    }
}

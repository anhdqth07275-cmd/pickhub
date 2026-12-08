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

/**
 * Man hinh quan ly khach hang thanh vien (mo tu POS hoac menu admin):
 *   GET  /pos/khach-hang               -> danh sach + o tim + form them khach
 *   POST /pos/khach-hang               -> tao khach moi roi chuyen sang man hinh chi tiet
 *   GET  /pos/khach-hang/chi-tiet?id=  -> Customer 360: thong tin, hang, tien trinh, thong ke, lich su giao dich, sao ke diem + hang
 */
@WebServlet({"/pos/khach-hang", "/pos/khach-hang/chi-tiet"})
public class PosKhachHangServlet extends HttpServlet {

    private final IThanhVienService thanhVienService = new ThanhVienServiceImpl();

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
                yeuCau.setAttribute("kh360", thanhVienService.xemChiTiet(ServletUtil.docLong(yeuCau, "id")));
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

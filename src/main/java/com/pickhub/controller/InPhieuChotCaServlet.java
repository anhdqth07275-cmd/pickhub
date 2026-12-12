package com.pickhub.controller;

import com.pickhub.dto.ChiTietCaDTO;
import com.pickhub.entity.NhanVien;
import com.pickhub.service.ICaBanHangService;
import com.pickhub.service.impl.CaBanHangServiceImpl;
import com.pickhub.util.DinhDangUtil;
import com.pickhub.util.PhienPosUtil;
import com.pickhub.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Trang IN PHIEU CHOT CA: GET /pos/in-phieu-chot-ca?id=...&tuDong=1 (tuDong=1: mo la hien hop thoai in).
 * Dung o 2 cho: (1) popup sau khi chot ca tren /pos, (2) nut "In phieu chot ca" o trang chi tiet ca /wp-admin/ca-ban-hang?id=...
 */
@WebServlet("/pos/in-phieu-chot-ca")
public class InPhieuChotCaServlet extends HttpServlet {

    private final ICaBanHangService caService = new CaBanHangServiceImpl();

    @Override
    protected void doGet(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws ServletException, IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);
        if (nhanVien == null) {
            phanHoi.sendRedirect(yeuCau.getContextPath() + "/dang-nhap");
            return;
        }
        // note code nhu nay nhe ban: chi QUAN_LY / QUAN_TRI moi duoc in phieu chot ca (nhan vien thuong khong co quyen chot ca nen cung khong in)
        if (!PhienPosUtil.laQuanLy(nhanVien)) {
            phanHoi.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        ChiTietCaDTO chiTiet = caService.xemChiTietCa(ServletUtil.docLong(yeuCau, "id"));
        if (chiTiet == null) {
            phanHoi.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        // note code nhu nay nhe ban: ca DANG MO chua co so lieu chot => khong cho in phieu chot ca
        if (!chiTiet.isDaDong()) {
            phanHoi.sendError(HttpServletResponse.SC_BAD_REQUEST, "Ca chưa được chốt nên chưa thể in phiếu chốt ca");
            return;
        }
        yeuCau.setAttribute("ct", chiTiet);
        yeuCau.setAttribute("nguoiIn", nhanVien.getHoTen());
        yeuCau.setAttribute("thoiGianIn", DinhDangUtil.ngayGioGiay(LocalDateTime.now()));
        yeuCau.setAttribute("tuDong", "1".equals(ServletUtil.docChuoi(yeuCau, "tuDong")));
        yeuCau.getRequestDispatcher("/jsp/pos/in-phieu-chot-ca.jsp").forward(yeuCau, phanHoi);
    }
}

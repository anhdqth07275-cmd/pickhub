package com.pickhub.filter;

import com.pickhub.entity.NhanVien;
import com.pickhub.repository.impl.NhanVienRepository;
import com.pickhub.util.DevelopmentSessionUtil;
import com.pickhub.util.JsonUtil;
import dto.TaiKhoanDangNhap;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Bao ve toan bo khu vuc ban hang /pos/*.
 * Trong local development co the tu dong tao session bang tai khoan admin mac dinh.
 */
@WebFilter(urlPatterns = {"/pos", "/pos/*"})
public class PosFilter implements Filter {

    private final NhanVienRepository nhanVienRepository = new NhanVienRepository();

    @Override
    public void doFilter(ServletRequest yeuCau, ServletResponse phanHoi, FilterChain chuoi) throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) yeuCau;
        HttpServletResponse tra = (HttpServletResponse) phanHoi;
        HttpSession phien = http.getSession(false);

        // note code nhu nay nhe ban: neu dang co session Admin thi nap dung nhan vien cung email,
        // khong thay the danh tinh do bang tai khoan mac dinh.
        if ((phien == null || !(phien.getAttribute("nhanVien") instanceof NhanVien)) && phien != null) {
            Object taiKhoanSession = phien.getAttribute("taiKhoan");
            if (taiKhoanSession instanceof TaiKhoanDangNhap) {
                TaiKhoanDangNhap taiKhoan = (TaiKhoanDangNhap) taiKhoanSession;
                NhanVien nhanVien = nhanVienRepository.timTheoEmail(taiKhoan.getEmail());
                if (nhanVien != null && "HOAT_DONG".equals(nhanVien.getTrangThai())) {
                    phien.setAttribute("nhanVien", nhanVien);
                }
            }
        }

        // note code nhu nay nhe ban: chi auto session khi chua co bat ky danh tinh dang nhap nao va request den tu localhost.
        if (phien == null || !(phien.getAttribute("nhanVien") instanceof NhanVien)) {
            if (DevelopmentSessionUtil.duocTuDongDangNhap(http)) {
                phien = DevelopmentSessionUtil.taoSessionMacDinh(http);
            }
        }

        boolean daDangNhap = phien != null && phien.getAttribute("nhanVien") instanceof NhanVien;
        if (daDangNhap) {
            NhanVien nhanVien = (NhanVien) phien.getAttribute("nhanVien");
            if (!"HOAT_DONG".equals(nhanVien.getTrangThai())) {
                phien.removeAttribute("nhanVien");
                tra.sendError(HttpServletResponse.SC_FORBIDDEN, "Tai khoan nhan vien khong hoat dong.");
                return;
            }
            chuoi.doFilter(yeuCau, phanHoi);
            return;
        }

        boolean cheDoTuDongDangNhap = DevelopmentSessionUtil.duocTuDongDangNhap(http);
        if (http.getRequestURI().contains("/pos/api/")) {
            tra.setStatus(cheDoTuDongDangNhap
                    ? HttpServletResponse.SC_SERVICE_UNAVAILABLE
                    : HttpServletResponse.SC_UNAUTHORIZED);
            tra.setContentType("application/json;charset=UTF-8");
            if (cheDoTuDongDangNhap) {
                tra.getWriter().write(JsonUtil.loi("Khong tim thay tai khoan admin@pickhub.vn dang hoat dong trong database"));
            } else {
                tra.getWriter().write(JsonUtil.loi("Het phien dang nhap, vui long dang nhap lai"));
            }
            return;
        }

        if (cheDoTuDongDangNhap) {
            tra.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Development Auto Session dang bat nhung khong tim thay admin@pickhub.vn hop le trong database.");
            return;
        }
        tra.sendRedirect(http.getContextPath() + "/dang-nhap");
    }
}

package filter;

import com.pickhub.entity.NhanVien;
import com.pickhub.repository.impl.NhanVienRepository;
import com.pickhub.util.DevelopmentSessionUtil;
import dto.TaiKhoanDangNhap;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import util.PhanQuyenUtil;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Bao ve khu vuc /wp-admin/* va /trang-chu-backend/*.
 * Development Auto Session chi hoat dong khi bat co cau hinh va truy cap tu localhost.
 */
@WebFilter(urlPatterns = {"/wp-admin/*", "/trang-chu-backend/*"})
public class WpAdminFilter implements Filter {

    // note code nhu nay nhe ban: chi trang dang nhap la cong khai; dat lai mat khau nhan vien do quan tri vien xu ly.
    private static final Set<String> TRANG_CONG_KHAI = new HashSet<String>(Arrays.asList(
            "/wp-admin/dang-nhap"
    ));

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse resp = (HttpServletResponse) rs;
        String ctx = req.getContextPath();

        // note code nhu nay nhe ban: dung getServletPath() + getPathInfo() de kiem tra URL da chuan hoa.
        String duongDan = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
        if (duongDan.length() > 1 && duongDan.endsWith("/")) {
            duongDan = duongDan.substring(0, duongDan.length() - 1);
        }

        // goi thang vao file JSP (khong qua servlet) -> day ve dashboard.
        if (duongDan.startsWith("/trang-chu-backend")) {
            resp.sendRedirect(ctx + "/wp-admin");
            return;
        }

        // note code nhu nay nhe ban: cam trinh duyet luu cache trang quan tri.
        resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        if (TRANG_CONG_KHAI.contains(duongDan)) {
            chain.doFilter(rq, rs);
            return;
        }

        HttpSession session = req.getSession(false);
        TaiKhoanDangNhap tk = layTaiKhoan(session);

        // note code nhu nay nhe ban: da dang nhap thang o /pos (session chi co "nhanVien") va la QUAN_LY / QUAN_TRI thi tao session "taiKhoan"
        // tu chinh tai khoan do, de bam "Sang trang quan li" khong phai dang nhap lai (chieu nguoc lai voi PosFilter). NHAN_VIEN khong duoc nang quyen.
        if (tk == null && session != null && session.getAttribute("nhanVien") instanceof NhanVien) {
            NhanVien nv = (NhanVien) session.getAttribute("nhanVien");
            if ("HOAT_DONG".equals(nv.getTrangThai()) && nv.getMaNhanVien() != null && PhanQuyenUtil.duocVaoAdmin(nv.getVaiTro())) {
                tk = new TaiKhoanDangNhap(nv.getMaNhanVien(), nv.getHoTen(), nv.getThuDienTu(), nv.getVaiTro(), nv.getDuongDanAnhDaiDien());
                session.setAttribute("taiKhoan", tk);
            }
        }

        // note code nhu nay nhe ban: chi tao danh tinh Admin mac dinh neu session chua co taiKhoan va nhanVien.
        // Neu session da co nhanVien dang nhap that thi khong nang cap tai khoan do thanh QUAN_TRI.
        if (tk == null && (session == null || session.getAttribute("nhanVien") == null)
                && DevelopmentSessionUtil.duocTuDongDangNhap(req)) {
            session = DevelopmentSessionUtil.taoSessionMacDinh(req);
            tk = layTaiKhoan(session);
            if (tk == null) {
                resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Development Auto Session dang bat nhung khong tim thay admin@pickhub.vn hop le trong database.");
                return;
            }
        }

        if (tk == null) {
            resp.sendRedirect(ctx + "/wp-admin/dang-nhap");
            return;
        }

        // dang xuat: ai da dang nhap cung duoc bam, khong xet vai tro.
        if (duongDan.equals("/wp-admin/dang-xuat")) {
            chain.doFilter(rq, rs);
            return;
        }

        // chi QUAN_LY va QUAN_TRI moi duoc vao /wp-admin.
        if (!PhanQuyenUtil.duocVaoAdmin(tk.getVaiTro())) {
            chuyenSangPos(req, resp, session, tk);
            return;
        }

        if (!PhanQuyenUtil.coQuyen(tk.getVaiTro(), duongDan, req.getMethod())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(rq, rs);
    }

    private TaiKhoanDangNhap layTaiKhoan(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object giaTri = session.getAttribute("taiKhoan");
        return giaTri instanceof TaiKhoanDangNhap ? (TaiKhoanDangNhap) giaTri : null;
    }

    /**
     * Day nhan vien sang POS.
     * note code nhu nay nhe ban: session Admin va POS dung hai khoa rieng, can nap dung entity NhanVien.
     */
    private void chuyenSangPos(HttpServletRequest req, HttpServletResponse resp, HttpSession session, TaiKhoanDangNhap tk) throws IOException {
        if (session.getAttribute("nhanVien") == null) {
            NhanVien nhanVien = new NhanVienRepository().timTheoEmail(tk.getEmail());
            if (nhanVien == null || !"HOAT_DONG".equals(nhanVien.getTrangThai())) {
                resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Khong tim thay tai khoan nhan vien dang hoat dong tuong ung trong database.");
                return;
            }
            session.setAttribute("nhanVien", nhanVien);
        }
        resp.sendRedirect(req.getContextPath() + "/pos");
    }
}

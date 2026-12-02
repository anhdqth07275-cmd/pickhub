package controller;

import com.pickhub.entity.NhanVien;
import com.pickhub.repository.INhanVienRepository;
import com.pickhub.repository.impl.NhanVienRepository;
import dto.TaiKhoanDangNhap;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Cau noi tu menu "Ban hang tai quay (POS)" o sidebar admin sang man hinh POS (/pos).
 * note code nhu nay nhe ban: admin luu nguoi dung o session "taiKhoan", con POS (PosFilter) doc session "nhanVien".
 * Servlet nay nap them "nhanVien" de quan ly / quan tri vao POS KHONG phai dang nhap lai.
 */
@WebServlet("/wp-admin/ban-hang-tai-quay")
public class BanHangTaiQuayServlet extends BaseServlet {

    private final INhanVienRepository nhanVienRepository = new NhanVienRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // note code nhu nay nhe ban: kiem tra null truoc de tranh NullPointerException khi het phien / mat session
        TaiKhoanDangNhap tk = taiKhoan(req);
        HttpSession session = req.getSession(false);
        if (tk == null || session == null || tk.getEmail() == null) {
            resp.sendRedirect(req.getContextPath() + "/wp-admin/dang-nhap");
            return;
        }

        // note code nhu nay nhe ban: da co "nhanVien" dung nguoi nay thi dung lai, khac nguoi / chua co thi nap lai tu CSDL
        NhanVien nhanVien = (NhanVien) session.getAttribute("nhanVien");
        boolean dungNguoi = nhanVien != null && tk.getEmail().equalsIgnoreCase(nhanVien.getThuDienTu());
        if (!dungNguoi) {
            nhanVien = nhanVienRepository.timTheoEmail(tk.getEmail());
        }

        // note code nhu nay nhe ban: khong tim thay hoac tai khoan khong con HOAT_DONG -> bao loi o dashboard, KHONG day sang /pos
        if (nhanVien == null || !"HOAT_DONG".equals(nhanVien.getTrangThai())) {
            chuyenHuongLoi(req, resp, "/wp-admin", "Không mở được màn hình bán hàng: tài khoản không tồn tại hoặc không còn hoạt động.");
            return;
        }

        session.setAttribute("nhanVien", nhanVien);
        resp.sendRedirect(req.getContextPath() + "/pos");
    }
}

package controller;

import com.pickhub.service.ICaBanHangService;
import com.pickhub.service.impl.CaBanHangServiceImpl;
import com.pickhub.util.NghiepVuException;
import dto.TaiKhoanDangNhap;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.PhanQuyenUtil;

import java.io.IOException;

/**
 * Admin -> Ca ban hang: /wp-admin/ca-ban-hang
 *   GET  : lich su cac ca
 *   POST : dong cuong che 1 ca dang mo (nhan vien quen chot ca)
 */
@WebServlet("/wp-admin/ca-ban-hang")
public class CaBanHangServlet extends BaseServlet {

    private final ICaBanHangService caService = new CaBanHangServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dsCa", caService.layDanhSach());
        hienThi(req, resp, "ca-ban-hang/danh-sach", "ca-ban-hang", "Ca bán hàng");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        TaiKhoanDangNhap tk = taiKhoan(req);
        // note code nhu nay nhe ban: chi QUAN_LY / QUAN_TRI moi duoc dong cuong che ca cua nguoi khac
        if (tk == null || !PhanQuyenUtil.duocVaoAdmin(tk.getVaiTro())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Long maCa = docLong(req, "maCa");
        try {
            caService.dongCuongChe(maCa, tk.getId(), docChuoi(req, "ghiChu"));
            chuyenHuong(req, resp, "/wp-admin/ca-ban-hang", "Đã đóng ca #" + maCa);
        } catch (NghiepVuException loi) {
            chuyenHuongLoi(req, resp, "/wp-admin/ca-ban-hang", loi.getMessage());
        }
    }
}
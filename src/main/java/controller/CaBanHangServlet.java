package controller;

import com.pickhub.dto.ChiTietCaDTO;
import com.pickhub.service.ICaBanHangService;
import com.pickhub.service.impl.CaBanHangServiceImpl;
import com.pickhub.util.DinhDangUtil;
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
 *   GET  ?id=...            : xem chi tiet 1 ca (so lieu chot ca, phieu thu chi, hoa don da ban)
 *   POST : dong cuong che 1 ca dang mo (nhan vien quen chot ca)
 *   POST thaoTac=thuChi     : them phieu thu / chi phat sinh vao 1 ca dang mo
 */
@WebServlet("/wp-admin/ca-ban-hang")
public class CaBanHangServlet extends BaseServlet {

    private final ICaBanHangService caService = new CaBanHangServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // note code nhu nay nhe ban: co ?id= thi hien trang chi tiet ca, khong co thi hien danh sach nhu cu
        Long maCaXem = docLong(req, "id");
        if (maCaXem != null) {
            ChiTietCaDTO chiTiet = caService.xemChiTietCa(maCaXem);
            if (chiTiet == null) {
                chuyenHuongLoi(req, resp, "/wp-admin/ca-ban-hang", "Không tìm thấy ca bán hàng");
                return;
            }
            req.setAttribute("ct", chiTiet);
            hienThi(req, resp, "ca-ban-hang/chi-tiet", "ca-ban-hang", "Chi tiết ca #" + maCaXem);
            return;
        }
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
        // note code nhu nay nhe ban: thaoTac=thuChi -> quan ly them phieu thu / chi cho ca (dong cuong che van xu ly o nhanh duoi nhu cu)
        if ("thuChi".equals(docChuoi(req, "thaoTac"))) {
            String quayLai = "/wp-admin/ca-ban-hang?id=" + maCa;
            try {
                caService.themPhieuThuChiChoCa(maCa, tk.getId(), docChuoi(req, "loai"), docChuoi(req, "phuongThuc"),
                        DinhDangUtil.docTien(docChuoi(req, "soTien"), "Số tiền"), docChuoi(req, "lyDo"));
                chuyenHuong(req, resp, quayLai, "Đã lưu phiếu thu / chi");
            } catch (NghiepVuException loi) {
                chuyenHuongLoi(req, resp, quayLai, loi.getMessage());
            }
            return;
        }
        try {
            caService.dongCuongChe(maCa, tk.getId(), docChuoi(req, "ghiChu"));
            chuyenHuong(req, resp, "/wp-admin/ca-ban-hang", "Đã đóng ca #" + maCa);
        } catch (NghiepVuException loi) {
            chuyenHuongLoi(req, resp, "/wp-admin/ca-ban-hang", loi.getMessage());
        }
    }
}
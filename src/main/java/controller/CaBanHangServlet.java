package controller;

import com.pickhub.dto.CaLocDTO;
import com.pickhub.dto.ChiTietCaDTO;
import com.pickhub.dto.DongCaBanHangDTO;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    private LocalDate docNgay(String chuoi) {
        try {
            return chuoi.isEmpty() ? null : LocalDate.parse(chuoi);
        } catch (DateTimeParseException loi) {
            return null;
        }
    }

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
        // note code nhu nay nhe ban: LOC CA o Admin (giong POS) - loc ngay o Java tren danh sach da co, KHONG them SQL.
        //   Ca duoc giu lai neu khoang [ngay mo, ngay dong] giao voi [Tu ngay, Den ngay] va (neu co chon) dung ma ca.
        LocalDate tuNgay = docNgay(docChuoi(req, "tuNgay"));
        LocalDate denNgay = docNgay(docChuoi(req, "denNgay"));
        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
            denNgay = tuNgay;
        }
        Long maCaLoc = docLong(req, "maCa");
        List<CaLocDTO> tatCaCa = caService.layCaDeLoc(null);
        List<DongCaBanHangDTO> dsCa = caService.layDanhSach();
        if (tuNgay != null || denNgay != null || maCaLoc != null) {
            Set<Long> giuLai = new HashSet<Long>();
            for (CaLocDTO ca : tatCaCa) {
                LocalDate mo = LocalDate.parse(ca.getNgayMo());
                LocalDate dong = ca.getNgayDong().isEmpty() ? LocalDate.MAX : LocalDate.parse(ca.getNgayDong());   // ca dang mo: chua co ngay dong
                boolean trongNgay = (denNgay == null || !mo.isAfter(denNgay)) && (tuNgay == null || !dong.isBefore(tuNgay));
                boolean dungCa = maCaLoc == null || maCaLoc.equals(ca.getMaCa());
                if (trongNgay && dungCa) {
                    giuLai.add(ca.getMaCa());
                }
            }
            List<DongCaBanHangDTO> daLoc = new ArrayList<DongCaBanHangDTO>();
            for (DongCaBanHangDTO dong : dsCa) {
                if (giuLai.contains(dong.getMaCaBanHang())) {
                    daLoc.add(dong);
                }
            }
            dsCa = daLoc;
        }
        req.setAttribute("dsCa", dsCa);
        req.setAttribute("danhSachCa", tatCaCa);          // do vao o chon ca (WEB-INF/loc-ca.jspf)
        req.setAttribute("maCaChon", maCaLoc);
        req.setAttribute("tuNgay", tuNgay == null ? "" : tuNgay.toString());
        req.setAttribute("denNgay", denNgay == null ? "" : denNgay.toString());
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
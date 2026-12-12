package com.pickhub.controller;

import com.pickhub.dto.ThongTinCaDTO;
import com.pickhub.entity.CaBanHang;
import com.pickhub.entity.NhanVien;
import com.pickhub.service.ICaBanHangService;
import com.pickhub.service.impl.CaBanHangServiceImpl;
import com.pickhub.util.DinhDangUtil;
import com.pickhub.util.JsonUtil;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.PhienPosUtil;
import com.pickhub.util.ServletUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Ca ban hang tren POS: /pos/api/ca
 *   GET                       -> thong tin + so lieu ca dang mo (dangMo = false neu chua mo)
 *   POST thaoTac=mo           tienDauCa=...                -> mo ca
 *   POST thaoTac=thuChi       loai=THU|CHI, soTien, lyDo   -> phieu thu / chi nhanh
 *   POST thaoTac=chot         tienThucTe=..., ghiChu=...   -> chot ca
 * PosFilter da chan nguoi chua dang nhap voi moi duong dan /pos/*.
 */
@WebServlet("/pos/api/ca")
public class PosCaApiServlet extends HttpServlet {

    private final ICaBanHangService caService = new CaBanHangServiceImpl();

    @Override
    protected void doGet(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);
        if (nhanVien == null) {
            PhienPosUtil.guiHetPhien(phanHoi);
            return;
        }
        try {
            // note code nhu nay nhe ban: nhan vien thuong khong co ca rieng => lay ca dang mo cua cua hang (xemCaDeBan).
            //   Tra kem co duocQuanLy de giao dien biet hien popup MO CA (quan ly) hay popup CHAN "Ca chua mo" (nhan vien)
            boolean duocQuanLy = PhienPosUtil.laQuanLy(nhanVien);
            ThongTinCaDTO thongTin = caService.xemCaDeBan(nhanVien.getMaNhanVien());
            ServletUtil.guiJson(phanHoi, 200, thongTin == null ? ThongTinCaDTO.jsonChuaMo(duocQuanLy) : thongTin.toJson(duocQuanLy));
        } catch (RuntimeException loi) {
            xuLyLoiHeThong(phanHoi, loi);
        }
    }

    @Override
    protected void doPost(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);
        if (nhanVien == null) {
            PhienPosUtil.guiHetPhien(phanHoi);
            return;
        }
        Long maNhanVien = nhanVien.getMaNhanVien();
        String thaoTac = ServletUtil.docChuoi(yeuCau, "thaoTac");
        // note code nhu nay nhe ban: PHAN QUYEN - nhan vien (NHAN_VIEN) KHONG duoc mo ca / chot ca. Chan o server de khong lach duoc bang cach goi API truc tiep
        if (("mo".equals(thaoTac) || "chot".equals(thaoTac)) && !PhienPosUtil.laQuanLy(nhanVien)) {
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi("Chỉ quản lý hoặc quản trị viên mới được mở ca / chốt ca"));
            return;
        }
        try {
            if ("mo".equals(thaoTac)) {
                caService.moCa(maNhanVien, DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tienDauCa"), "Tiền đầu ca"));
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"thongBao\":\"Đã mở ca bán hàng\"}");
            } else if ("thuChi".equals(thaoTac)) {
                caService.themPhieuThuChi(maNhanVien, ServletUtil.docChuoi(yeuCau, "loai"),
                        DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "soTien"), "Số tiền"), ServletUtil.docChuoi(yeuCau, "lyDo"));
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"thongBao\":\"Đã lưu phiếu\"}");
            } else if ("chot".equals(thaoTac)) {
                CaBanHang ca = caService.chotCa(maNhanVien, DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tienThucTe"), "Tiền thực tế"),
                        ServletUtil.docChuoi(yeuCau, "ghiChu"));
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"maCa\":" + ca.getMaCaBanHang() + ",\"chenhLech\":" + JsonUtil.so(ca.getChenhLech()) + ",\"thongBao\":\"Đã chốt ca\"}");
            } else {
                ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi("Thao tác không hợp lệ"));
            }
        } catch (NghiepVuException loi) {
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi(loi.getMessage()));
        } catch (RuntimeException loi) {
            xuLyLoiHeThong(phanHoi, loi);
        }
    }

    /** Loi he thong: neu do chua chay sql/08 thi bao ro cach khac phuc. */
    private void xuLyLoiHeThong(HttpServletResponse phanHoi, RuntimeException loi) throws IOException {
        loi.printStackTrace();
        for (Throwable t = loi; t != null; t = t.getCause()) {
            String m = t.getMessage();
            if (m != null && (m.contains("CaBanHang") || m.contains("PhieuThuChi") || m.contains("maCaBanHang") || m.contains("tongTienNhan") || m.contains("tongTienThua"))) {
                ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi("CSDL chưa có bảng ca bán hàng. Hãy chạy file sql/08_Migration_CaBanHang.sql và sql/09_Migration_CaBanHang_ChiTiet.sql trong SQL Server rồi thử lại."));
                return;
            }
        }
        ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi("Lỗi hệ thống khi xử lý ca bán hàng"));
    }
}
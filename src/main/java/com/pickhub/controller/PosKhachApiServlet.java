package com.pickhub.controller;

import com.pickhub.dto.KhachThanhVienDTO;
import com.pickhub.service.IThanhVienService;
import com.pickhub.service.impl.ThanhVienServiceImpl;
import com.pickhub.util.JsonUtil;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.ServletUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * API khach hang cho POS (duoc PosFilter bao ve vi nam duoi /pos/*):
 *   GET  /pos/api/khach-hang?tuKhoa=...  -> tim theo SDT / ten / ma the
 *   GET  /pos/api/khach-hang?id=...      -> lay 1 khach (cap nhat diem moi nhat)
 *   GET  /pos/api/khach-hang?sdt=...     -> lay 1 khach theo SDT (mo lai hoa don cho)
 *   POST /pos/api/khach-hang (hoTen, sdt, ngaySinh, gioiTinh, ghiChu) -> tao nhanh khach moi
 */
@WebServlet("/pos/api/khach-hang")
public class PosKhachApiServlet extends HttpServlet {

    private final IThanhVienService thanhVienService = new ThanhVienServiceImpl();

    @Override
    protected void doGet(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        try {
            if ("1".equals(ServletUtil.docChuoi(yeuCau, "vangLai"))) {
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"khach\":" + thanhVienService.layKhachVangLai().toJson() + "}");
                return;
            }
            Long id = ServletUtil.docLong(yeuCau, "id");
            String sdt = ServletUtil.docChuoi(yeuCau, "sdt");
            if (id != null || !sdt.isEmpty()) {
                KhachThanhVienDTO khach = id != null ? thanhVienService.timTheoId(id) : thanhVienService.timTheoSoDienThoai(sdt);
                if (khach == null) {
                    ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi("Không tìm thấy khách hàng"));
                    return;
                }
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"khach\":" + khach.toJson() + "}");
                return;
            }
            List<KhachThanhVienDTO> ds = thanhVienService.timKiem(ServletUtil.docChuoi(yeuCau, "tuKhoa"));
            StringBuilder json = new StringBuilder("{\"ok\":true,\"ds\":[");
            for (int i = 0; i < ds.size(); i++) {
                if (i > 0) json.append(',');
                json.append(ds.get(i).toJson());
            }
            ServletUtil.guiJson(phanHoi, 200, json.append("]}").toString());
        } catch (NghiepVuException loi) {
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi(loi.getMessage()));
        } catch (RuntimeException loi) {
            loi.printStackTrace();
            ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(soLoiCsdl(loi)));
        }
    }

    @Override
    protected void doPost(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        yeuCau.setCharacterEncoding("UTF-8");
        try {
            KhachThanhVienDTO khach = thanhVienService.taoNhanh(ServletUtil.docChuoi(yeuCau, "hoTen"), ServletUtil.docChuoi(yeuCau, "sdt"),
                    ServletUtil.docChuoi(yeuCau, "ngaySinh"), ServletUtil.docChuoi(yeuCau, "gioiTinh"), ServletUtil.docChuoi(yeuCau, "ghiChu"));
            ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"khach\":" + khach.toJson() + "}");
        } catch (NghiepVuException loi) {
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi(loi.getMessage()));
        } catch (RuntimeException loi) {
            loi.printStackTrace();
            ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(soLoiCsdl(loi)));
        }
    }

    /** Loi do CSDL chua chay script 07 thi bao ro cach khac phuc. */
    static String soLoiCsdl(Throwable loi) {
        for (Throwable t = loi; t != null; t = t.getCause()) {
            String m = t.getMessage();
            if (m != null && (m.contains("maTheTichDiem") || m.contains("CauHinhHang") || m.contains("LichSuDiem") || m.contains("ViVoucherKhach")
                    || m.contains("diemHienTai") || m.contains("diemCanDoi") || m.contains("tienGiamVoucher"))) {
                return "CSDL chưa được cập nhật cho thẻ tích điểm. Hãy chạy file sql/07_Migration_ThanhVien_TichDiem_Voucher.sql trong SQL Server rồi thử lại.";
            }
        }
        return "Lỗi hệ thống, vui lòng thử lại";
    }
}

package com.pickhub.controller;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.KhoanThanhToanDTO;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.NhanVien;
import com.pickhub.service.IBanHangTaiQuayService;
import com.pickhub.service.impl.BanHangTaiQuayServiceImpl;
import com.pickhub.util.DinhDangUtil;
import com.pickhub.util.JsonUtil;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.PhienPosUtil;
import com.pickhub.util.ServletUtil;
import com.pickhub.util.ThanhToanUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Thanh toan hoa don tai quay: POST /pos/api/thanh-toan
 * Tham so: khoaGioHang (ma tab hoa don, ton kho da duoc giu luc them vao gio), dong ("maMatHang:soLuong,maMatHang:soLuong"), maGiamGia, tenKhach, sdtKhach, ghiChu, maYeuCau
 * va cac khoan THANH TOAN CHIA DOI (bo trong khoan nao khach khong tra bang hinh thuc do):
 *   tienMat (khach dua), tienChuyenKhoan, tienQuetThe, thamChieuCK (ma giao dich), thamChieuThe (4 so cuoi the).
 * Gia KHONG gui len - server tu tinh lai tu database.
 */
@WebServlet("/pos/api/thanh-toan")
public class PosThanhToanServlet extends HttpServlet {

    /** note code nhu nay nhe ban: nho cac maYeuCau da xu ly de neu nhan vien bam "Thanh toan" 2 lan (hoac mang lag gui lai) thi KHONG lap 2 hoa don. */
    private static final Set<String> DA_XU_LY = Collections.synchronizedSet(new HashSet<String>());

    private final IBanHangTaiQuayService banHangService = new BanHangTaiQuayServiceImpl();

    @Override
    protected void doPost(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);      // null-safe: het phien thi tra 401 thay vi NullPointerException
        if (nhanVien == null) {
            PhienPosUtil.guiHetPhien(phanHoi);
            return;
        }
        String maYeuCau = ServletUtil.docChuoi(yeuCau, "maYeuCau");
        if (!maYeuCau.isEmpty() && !DA_XU_LY.add(maYeuCau)) {
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi("Hóa đơn này đã được thanh toán rồi, không gửi lại lần nữa"));
            return;
        }
        try {
            List<DongBanDTO> dong = docDanhSachDong(ServletUtil.docChuoi(yeuCau, "dong"));
            List<KhoanThanhToanDTO> cacKhoan = docCacKhoanThanhToan(yeuCau);

            HoaDon hoaDon = banHangService.thanhToan(nhanVien.getMaNhanVien(), ServletUtil.docChuoi(yeuCau, "khoaGioHang"), dong, ServletUtil.docChuoi(yeuCau, "maGiamGia"),
                    cacKhoan, ServletUtil.docChuoi(yeuCau, "tenKhach"),
                    ServletUtil.docChuoi(yeuCau, "sdtKhach"), ServletUtil.docChuoi(yeuCau, "ghiChu"));

            ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"maHoaDon\":" + hoaDon.getMaHoaDon()
                    + ",\"maTraCuu\":" + JsonUtil.chuoi(hoaDon.getMaTraCuu())
                    + ",\"tongTien\":" + JsonUtil.so(hoaDon.getTongTien())
                    + ",\"tienThua\":" + JsonUtil.so(hoaDon.getTienThua())
                    + ",\"tienKhachDua\":" + JsonUtil.so(hoaDon.getTienKhachDua())
                    + ",\"phuongThuc\":" + JsonUtil.chuoi(hoaDon.getPhuongThucThanhToan()) + "}");
        } catch (NghiepVuException loi) {
            DA_XU_LY.remove(maYeuCau);          // loi nghiep vu (het hang...) thi cho phep gui lai sau khi sua hoa don
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi(loi.getMessage()));
        } catch (RuntimeException loi) {
            DA_XU_LY.remove(maYeuCau);
            loi.printStackTrace();
            // note code nhu nay nhe ban: loi do CSDL chua duoc cap nhat (thieu bang ChiTietThanhToanHoaDon / rang buoc NHIEU_HINH_THUC) thi bao ro cach khac phuc
            String thieuSql06 = PhienPosUtil.thongBaoThieuCauTruc(loi);
            if (thieuSql06 != null) {
                ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(thieuSql06));
                return;
            }
            if (thieuCauTrucThanhToanChiaDoi(loi)) {
                ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi("CSDL chưa được cập nhật cho thanh toán chia đôi. Hãy chạy file sql/03_Migration_ThanhToanChiaDoi.sql trong SQL Server rồi thử lại."));
                return;
            }
            ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi("Lỗi hệ thống khi lưu hóa đơn, hóa đơn chưa được tạo. Vui lòng thử lại."));
        }
    }

    /**
     * Doc 3 o tien (tien mat / chuyen khoan / the) tu man hinh thanh toan thanh danh sach khoan.
     * note code nhu nay nhe ban: o nao de trong hoac bang 0 thi bo qua (khach khong tra bang hinh thuc do); con lai kiem tra o ThanhToanUtil.
     */
    private List<KhoanThanhToanDTO> docCacKhoanThanhToan(HttpServletRequest yeuCau) {
        List<KhoanThanhToanDTO> ketQua = new ArrayList<KhoanThanhToanDTO>();
        themKhoan(ketQua, ThanhToanUtil.TIEN_MAT, DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tienMat"), "Tiền mặt"), "");
        themKhoan(ketQua, ThanhToanUtil.CHUYEN_KHOAN, DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tienChuyenKhoan"), "Tiền chuyển khoản"),
                ServletUtil.docChuoi(yeuCau, "thamChieuCK"));
        themKhoan(ketQua, ThanhToanUtil.THE, DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tienQuetThe"), "Tiền quẹt thẻ"),
                ServletUtil.docChuoi(yeuCau, "thamChieuThe"));
        return ketQua;
    }

    /** Duyet chuoi nguyen nhan cua loi, thay ten bang / rang buoc cua thanh toan chia doi thi tra true. */
    private boolean thieuCauTrucThanhToanChiaDoi(Throwable loi) {
        for (Throwable t = loi; t != null; t = t.getCause()) {
            String m = t.getMessage();
            if (m != null && (m.contains("ChiTietThanhToanHoaDon") || m.contains("CK_HoaDon_phuongThucThanhToan"))) {
                return true;
            }
        }
        return false;
    }

    private void themKhoan(List<KhoanThanhToanDTO> ds, String phuongThuc, BigDecimal soTien, String thamChieu) {
        if (soTien != null && soTien.signum() != 0) {
            ds.add(new KhoanThanhToanDTO(phuongThuc, soTien, thamChieu));
        }
    }

    /** Doi chuoi "12:2,15:1" thanh danh sach dong. Sai dinh dang thi bao loi. */
    private List<DongBanDTO> docDanhSachDong(String chuoi) {
        List<DongBanDTO> ketQua = new ArrayList<DongBanDTO>();
        if (chuoi.isEmpty()) {
            return ketQua;
        }
        try {
            for (String phan : chuoi.split(",")) {
                String[] cap = phan.split(":");
                ketQua.add(new DongBanDTO(Long.valueOf(cap[0].trim()), Integer.parseInt(cap[1].trim())));
            }
        } catch (RuntimeException loi) {
            throw new NghiepVuException("Dữ liệu hóa đơn không hợp lệ");
        }
        return ketQua;
    }
}

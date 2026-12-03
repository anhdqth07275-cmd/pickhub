package com.pickhub.util;

import com.pickhub.entity.NhanVien;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Doc nhan vien dang dang nhap tu session MOT CACH AN TOAN cho cac API cua POS.
 * note code nhu nay nhe ban: KHONG dung request.getSession().getAttribute(...) (ham do TU TAO session moi khi het phien roi
 * tra null -> NullPointerException o dong nhanVien.getMaNhanVien()). Dung getSession(false) va kiem tra null.
 */
public class PhienPosUtil {

    private PhienPosUtil() {
    }

    /** Nhan vien dang dang nhap, hoac null neu het phien / chua dang nhap. Khong bao gio nem loi, khong tao session moi. */
    public static NhanVien layNhanVien(HttpServletRequest yeuCau) {
        HttpSession phien = yeuCau.getSession(false);
        if (phien == null) {
            return null;
        }
        Object giaTri = phien.getAttribute("nhanVien");
        if (!(giaTri instanceof NhanVien)) {
            return null;
        }
        NhanVien nhanVien = (NhanVien) giaTri;
        return nhanVien.getMaNhanVien() == null ? null : nhanVien;
    }

    /** QUAN_TRI / QUAN_LY thao tac duoc tren hoa don cho cua moi nhan vien; nhan vien thuong chi tren hoa don cua minh. */
    public static boolean laQuanLy(NhanVien nhanVien) {
        return nhanVien != null && ("QUAN_TRI".equals(nhanVien.getVaiTro()) || "QUAN_LY".equals(nhanVien.getVaiTro()));
    }

    /** Tra loi HTTP 401 dang JSON de pos.js tu chuyen ve trang dang nhap (giong PosFilter). */
    public static void guiHetPhien(HttpServletResponse phanHoi) throws IOException {
        ServletUtil.guiJson(phanHoi, HttpServletResponse.SC_UNAUTHORIZED, JsonUtil.loi("Hết phiên đăng nhập, vui lòng đăng nhập lại"));
    }

    /**
     * Neu loi la do CSDL chua chay sql/06_Migration_GiuTonKhoPOS_HoaDonCho.sql (thieu bang GiuHangPos hoac CHECK chua cho
     * CHO_THANH_TOAN) thi tra ve cau huong dan cach khac phuc; khong phai loi do thi tra null.
     */
    public static String thongBaoThieuCauTruc(Throwable loi) {
        for (Throwable t = loi; t != null; t = t.getCause()) {
            String m = t.getMessage();
            if (m != null && (m.contains("GiuHangPos") || m.contains("CK_HoaDon_trangThai") || m.contains("CK_HoaDon_thanhToanTaiQuay"))) {
                return "CSDL chưa được cập nhật cho giữ tồn kho / hóa đơn chờ. Hãy chạy file sql/06_Migration_GiuTonKhoPOS_HoaDonCho.sql trong SQL Server rồi thử lại.";
            }
        }
        return null;
    }
}

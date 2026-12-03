package com.pickhub.util;

import com.pickhub.entity.NhanVien;
import com.pickhub.repository.impl.NhanVienRepository;
import dto.TaiKhoanDangNhap;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Ho tro tu dong tao session CHI trong moi truong phat trien local.
 * Mac dinh tat; bat bang JVM option -Dpickhub.devAutoSession=true.
 */
public final class DevelopmentSessionUtil {

    private static final String EMAIL_TAI_KHOAN_MAC_DINH = "admin@pickhub.vn";
    private static final int PHUT_HET_PHIEN = 30;

    private DevelopmentSessionUtil() {
    }

    /**
     * Kiem tra co cho phep Development Auto Session hay khong.
     * note code nhu nay nhe ban: bat ca co cau hinh va dia chi loopback;
     * khong cho phep co che nay hoat dong tu may khac trong mang.
     */
    public static boolean duocTuDongDangNhap(HttpServletRequest yeuCau) {
        String cauHinh = System.getProperty("pickhub.devAutoSession");
        if (cauHinh == null || cauHinh.trim().isEmpty()) {
            cauHinh = System.getenv("PICKHUB_DEV_AUTO_SESSION");
        }
        if (!"true".equalsIgnoreCase(cauHinh)) {
            return false;
        }

        return laLoopback(yeuCau.getRemoteAddr()) && laHostLocal(yeuCau.getServerName());
    }

    /**
     * Tao session POS va Admin bang tai khoan mac dinh trong database.
     * Chi tao khi session hien tai chua co danh tinh dang nhap nao.
     * Tra ve null neu tai khoan khong ton tai, bi khoa hoac khong phai QUAN_TRI.
     */
    public static HttpSession taoSessionMacDinh(HttpServletRequest yeuCau) {
        if (!duocTuDongDangNhap(yeuCau)) {
            return null;
        }

        HttpSession phienCu = yeuCau.getSession(false);
        if (phienCu != null) {
            // note code nhu nay nhe ban: khong ghi de danh tinh dang dang nhap that cua nguoi dung.
            if (phienCu.getAttribute("nhanVien") != null
                    || phienCu.getAttribute("taiKhoan") != null) {
                return phienCu;
            }
            phienCu.invalidate();
        }

        NhanVien nhanVien = new NhanVienRepository().timTheoEmail(EMAIL_TAI_KHOAN_MAC_DINH);
        if (nhanVien == null
                || !"HOAT_DONG".equals(nhanVien.getTrangThai())
                || !"QUAN_TRI".equals(nhanVien.getVaiTro())
                || nhanVien.getMaNhanVien() == null) {
            return null;
        }

        // note code nhu nay nhe ban: tao session moi sau khi huy session rong de tranh session fixation.
        HttpSession phienMoi = yeuCau.getSession(true);
        phienMoi.setAttribute("nhanVien", nhanVien);
        phienMoi.setAttribute("taiKhoan", new TaiKhoanDangNhap(
                nhanVien.getMaNhanVien(),
                nhanVien.getHoTen(),
                nhanVien.getThuDienTu(),
                nhanVien.getVaiTro(),
                nhanVien.getDuongDanAnhDaiDien()
        ));
        phienMoi.setMaxInactiveInterval(PHUT_HET_PHIEN * 60);
        return phienMoi;
    }

    private static boolean laLoopback(String diaChi) {
        if (diaChi == null || diaChi.trim().isEmpty()) {
            return false;
        }
        try {
            return InetAddress.getByName(diaChi).isLoopbackAddress();
        } catch (UnknownHostException loi) {
            return false;
        }
    }

    private static boolean laHostLocal(String tenMay) {
        if (tenMay == null) {
            return false;
        }
        String host = tenMay.trim();
        return "localhost".equalsIgnoreCase(host)
                || "127.0.0.1".equals(host)
                || "::1".equals(host)
                || "[::1]".equals(host);
    }
}

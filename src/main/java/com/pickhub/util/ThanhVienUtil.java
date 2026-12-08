package com.pickhub.util;

import com.pickhub.dto.QuyTacDiem;
import com.pickhub.entity.CauHinhHang;
import com.pickhub.entity.KhachHang;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Hang so + ham tien ich dung chung cho phan he thanh vien / tich diem (khong dung database nen de kiem thu). */
public class ThanhVienUtil {

    // ---- hang thanh vien ----
    public static final String STANDARD = "STANDARD";
    public static final String SILVER = "SILVER";
    public static final String VIP = "VIP";
    public static final String VVIP = "VVIP";

    // ---- loai bien dong diem ----
    public static final String POINT_EARN = "POINT_EARN";
    public static final String POINT_REDEEM_ORDER = "POINT_REDEEM_ORDER";
    public static final String POINT_EXCHANGE_VOUCHER = "POINT_EXCHANGE_VOUCHER";

    /** Khoa trong bang CauHinhHeThong: 1 diem = bao nhieu dong (mac dinh 1.000). */
    public static final String KHOA_GIA_TRI_DIEM = "GIA_TRI_1_DIEM";
    public static final BigDecimal GIA_TRI_DIEM_MAC_DINH = new BigDecimal("1000");

    public static final String KHOA_DIEM_TOI_THIEU = "DIEM_TOI_THIEU_DUNG";
    public static final String KHOA_TY_LE_TOI_DA = "TY_LE_DIEM_TOI_DA";
    public static final int DIEM_TOI_THIEU_MAC_DINH = 10;
    public static final int TY_LE_TOI_DA_MAC_DINH = 50;

    // ---- khach vang lai (tai khoan he thong tao san tu sql/02) ----
    public static final String EMAIL_VANG_LAI = "khachle@pickhub.local";
    public static final String SDT_VANG_LAI = "0000000000";
    public static final String TEN_VANG_LAI = "Khách vãng lai";

    public static boolean laVangLai(KhachHang k) {
        return k != null && (EMAIL_VANG_LAI.equals(k.getThuDienTu()) || SDT_VANG_LAI.equals(k.getSoDienThoai()));
    }

    /**
     * So diem toi da duoc dung cho 1 hoa don: khong qua diem dang co, khong qua tran % tien hang,
     * khong qua so tien con phai tra sau voucher. Tra 0 neu muc toi da nho hon muc toi thieu.
     */
    public static int diemToiDa(BigDecimal tamTinh, BigDecimal conPhaiTra, int diemCo, QuyTacDiem q) {
        BigDecimal tran = tamTinh.multiply(BigDecimal.valueOf(q.getTyLeToiDa())).divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN);
        BigDecimal tien = tran.min(conPhaiTra).max(BigDecimal.ZERO);
        int toiDa = Math.min(diemCo, tien.divide(q.getGiaTriDiem(), 0, RoundingMode.DOWN).intValue());
        return toiDa < Math.max(1, q.getDiemToiThieu()) ? 0 : toiDa;
    }

    /** Diem tich = floor(so tien thuc tra x ty le % / gia tri 1 diem). */
    public static int diemTich(BigDecimal thucTra, BigDecimal tyLePhanTram, BigDecimal giaTriDiem) {
        return thucTra.multiply(tyLePhanTram).divide(giaTriDiem.multiply(BigDecimal.valueOf(100)), 0, RoundingMode.DOWN).intValue();
    }

    /** Gioi han cung so tab hoa don POS mo cung luc. */
    public static final int SO_TAB_TOI_DA = 10;

    /** Mat khau da ma hoa cua tai khoan POS (khach tao nhanh tai quay): khong ai biet mat khau goc nen khong dang nhap duoc. */
    public static final String MAT_KHAU_KHOA = "$2b$10$4a/amJFDiKl.iPD6q2MyButgbTNzvKa93Di6PVcf68BZMGuJK.kxu";

    private ThanhVienUtil() {
    }

    /**
     * Hang theo tong chi tieu: lay hang CAO NHAT co moc tongChiTieuTu <= tongChiTieu.
     * note code nhu nay nhe ban: danh sach cau hinh phai sap tang dan theo moc (repository da order by tongChiTieuTu).
     */
    public static String hangTheoChiTieu(BigDecimal tongChiTieu, List<CauHinhHang> cauHinh) {
        String ketQua = STANDARD;
        for (CauHinhHang c : cauHinh) {
            if (tongChiTieu.compareTo(c.getTongChiTieuTu()) >= 0) {
                ketQua = c.getHang();
            }
        }
        return ketQua;
    }

    public static CauHinhHang timCauHinh(List<CauHinhHang> cauHinh, String hang) {
        for (CauHinhHang c : cauHinh) {
            if (c.getHang().equals(hang)) {
                return c;
            }
        }
        return null;
    }

    /** Ten hien thi cua hang (lay tu cau hinh, khong co thi tra chinh ma hang). */
    public static String tenHang(List<CauHinhHang> cauHinh, String hang) {
        CauHinhHang c = timCauHinh(cauHinh, hang);
        return c == null ? hang : c.getTenHang();
    }

    public static String tenLoaiDiem(String loai) {
        if (POINT_EARN.equals(loai)) return "Tích điểm từ đơn hàng";
        if (POINT_REDEEM_ORDER.equals(loai)) return "Dùng điểm trừ tiền đơn hàng";
        if (POINT_EXCHANGE_VOUCHER.equals(loai)) return "Đổi điểm lấy voucher";
        return loai;
    }

    /** Email gia cho khach tao nhanh tai quay (cot thuDienTu bat buoc va duy nhat): 0912345678@pos.pickhub.local */
    public static String emailPos(String soDienThoai) {
        return soDienThoai + "@pos.pickhub.local";
    }
}

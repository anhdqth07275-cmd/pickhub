package util;

import exception.NghiepVuException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Sinh MA HANG (SKU) cua bien the:
 *
 *     [Ma san pham cha] - [Ma mau Hex bo dau #] - [Khoi luong]G - [Chu vi tay cam]
 *     VD: SP0001-0000FF-225G-4125
 *
 * - Ma san pham cha: SanPham.maVietTat, TU SINH dang SP0001, SP0002... (xem SanPhamService.xemMaTiepTheo)
 * - Mau: MauSac.maHex bo dau # (VD #0000FF -> 0000FF)
 * - Khoi luong: so gram + chu G (VD 225G)
 * - Chu vi: 3 so thap phan, bo dau cham (4.125 -> 4125)
 * Thuoc tinh nao khong chon thi BO LUON doan do khoi ma. Chat lieu KHONG nam trong ma.
 */
public final class MaHangUtil {

    public static final int TOI_DA_MA_SAN_PHAM = 30;
    public static final int TOI_DA_MA_HANG = 50;          // cot maHang VARCHAR(50)

    private MaHangUtil() { }

    /** Chuan hoa ma nhap tay: bo khoang trang dau/cuoi, viet HOA. Rong -> tra ve chuoi rong. */
    public static String chuanHoa(String ma) {
        return ma == null ? "" : ma.trim().toUpperCase();
    }

    /** Ma san pham cha: chu HOA khong dau, so, dau gach ngang (khong dau/cuoi bang gach, khong 2 gach lien nhau). */
    public static String kiemTraMaSanPham(String ma) {
        ma = chuanHoa(ma);
        if (ma.isEmpty()) throw new NghiepVuException("Mã sản phẩm không được để trống");
        if (ma.length() > TOI_DA_MA_SAN_PHAM) throw new NghiepVuException("Mã sản phẩm tối đa " + TOI_DA_MA_SAN_PHAM + " ký tự");
        if (!ma.matches("[A-Z0-9]+(-[A-Z0-9]+)*")) {
            throw new NghiepVuException("Mã sản phẩm chỉ gồm chữ không dấu, số và dấu gạch ngang");
        }
        return ma;
    }

    // note code nhu nay nhe ban: ma mau bat buoc dung dang #RRGGBB (7 ky tu) - khop CHECK CK_MauSac_maHex trong SQL.
    // Cho phep nguoi dung go thieu dau # (ff0000 -> #FF0000) cho tien.
    public static String kiemTraMaHex(String hex) {
        hex = chuanHoa(hex);
        if (hex.isEmpty()) throw new NghiepVuException("Mã màu Hex không được để trống");
        if (!hex.startsWith("#")) hex = "#" + hex;
        if (!hex.matches("#[0-9A-F]{6}")) throw new NghiepVuException("Mã màu phải đúng dạng #RRGGBB (VD: #000000)");
        return hex;
    }

    /** "#FF0000" -> "FF0000": phan "mau" ghep vao ma hang. */
    public static String hexDeSinhMa(String hex) {
        return hex == null ? null : hex.replace("#", "");
    }

    /** 1 -> "SP0001", 25 -> "SP0025". */
    public static String sinhMaSanPham(int so) {
        return String.format("SP%04d", so);
    }

    /** 4.375 -> "4375"; 4.25 -> "4250"; 4.5 -> "4500" (luon 3 chu so thap phan nhu cot DECIMAL(4,3)). */
    public static String dinhDangChuVi(BigDecimal chuViInch) {
        return chuViInch.setScale(3, RoundingMode.HALF_UP).toPlainString().replace(".", "");
    }

    /** Ghep ma hang. maSanPham bat buoc, 3 tham so con lai co the null. */
    public static String sinhMaHang(String maSanPham, String maMau, Integer khoiLuongGram, BigDecimal chuViInch) {
        StringBuilder sb = new StringBuilder(maSanPham);
        if (maMau != null && !maMau.isEmpty()) sb.append('-').append(maMau);
        if (khoiLuongGram != null) sb.append('-').append(khoiLuongGram).append('G');
        if (chuViInch != null) sb.append('-').append(dinhDangChuVi(chuViInch));
        if (sb.length() > TOI_DA_MA_HANG) {
            throw new NghiepVuException("Mã hàng tạo ra dài quá " + TOI_DA_MA_HANG + " ký tự");
        }
        return sb.toString();
    }
}
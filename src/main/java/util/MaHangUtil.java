package util;

import exception.NghiepVuException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Sinh MA HANG (SKU) cua bien the theo quy uoc cua nhom truong:
 *
 *     [Ma san pham cha] - [Mau] - [Khoi luong]G - [Chu vi tay cam]
 *     VD: JOL-PER-BK-240G-4375
 *
 * - Ma san pham cha: SanPham.maVietTat (VD JOL-PER)
 * - Mau: MauSac.maVietTat (VD BK = Den)
 * - Khoi luong: so gram + chu G (VD 240G)
 * - Chu vi: 3 so thap phan, bo dau cham (4.375 -> 4375, 4.25 -> 4250)
 * Thuoc tinh nao khong chon thi BO LUON doan do khoi ma (VD luoi chi co mau: FRK-NET22-BK).
 * Chat lieu KHONG nam trong ma (dung theo cac ma hang dang co).
 */
public final class MaHangUtil {

    public static final int TOI_DA_MA_SAN_PHAM = 30;
    public static final int TOI_DA_MA_MAU = 10;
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
            throw new NghiepVuException("Mã sản phẩm chỉ gồm chữ không dấu, số và dấu gạch ngang (VD: JOL-PER)");
        }
        return ma;
    }

    /** Ma viet tat cua mau: chu HOA + so, 1-10 ky tu (VD BK, RD, NEON). */
    public static String kiemTraMaMau(String ma) {
        ma = chuanHoa(ma);
        if (ma.isEmpty()) throw new NghiepVuException("Mã viết tắt của màu không được để trống");
        if (ma.length() > TOI_DA_MA_MAU) throw new NghiepVuException("Mã viết tắt của màu tối đa " + TOI_DA_MA_MAU + " ký tự");
        if (!ma.matches("[A-Z0-9]+")) throw new NghiepVuException("Mã viết tắt của màu chỉ gồm chữ không dấu và số (VD: BK)");
        return ma;
    }

    /** 4.375 -> "4375"; 4.25 -> "4250"; 4.5 -> "4500" (luon 3 chu so thap phan nhu cot DECIMAL(4,3)). */
    public static String dinhDangChuVi(BigDecimal chuViInch) {
        return chuViInch.setScale(3, RoundingMode.HALF_UP).toPlainString().replace(".", "");
    }

    /**
     * Ghep ma hang. maSanPham la ma da luu cua san pham cha (bat buoc), 3 tham so con lai co the null.
     * @throws NghiepVuException neu ma qua dai
     */
    public static String sinhMaHang(String maSanPham, String maMau, Integer khoiLuongGram, BigDecimal chuViInch) {
        StringBuilder sb = new StringBuilder(maSanPham);
        if (maMau != null && !maMau.isEmpty()) sb.append('-').append(maMau);
        if (khoiLuongGram != null) sb.append('-').append(khoiLuongGram).append('G');
        if (chuViInch != null) sb.append('-').append(dinhDangChuVi(chuViInch));
        if (sb.length() > TOI_DA_MA_HANG) {
            throw new NghiepVuException("Mã hàng tạo ra dài quá " + TOI_DA_MA_HANG + " ký tự, hãy rút gọn mã sản phẩm");
        }
        return sb.toString();
    }
}

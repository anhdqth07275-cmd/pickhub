package com.pickhub.util;

import com.pickhub.dto.KhoanThanhToanDTO;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Kiem tra va chia tien cho thanh toan HOP NHAT (chia doi nhieu hinh thuc tren 1 hoa don). Khong dung database nen de kiem thu. */
public class ThanhToanUtil {

    public static final String TIEN_MAT = "TIEN_MAT";
    public static final String CHUYEN_KHOAN = "CHUYEN_KHOAN";
    public static final String THE = "THE";
    private static final int DO_DAI_THAM_CHIEU_TOI_DA = 50;

    private ThanhToanUtil() {
    }

    /**
     * Kiem tra cac khoan khach tra co khop tong tien hoa don khong, dong thoi dien soTienTinhVaoHoaDon cho tung khoan.
     *
     * @return tien thua tra lai khach (luon = 0 neu khong co tien mat)
     */
    public static BigDecimal kiemTraVaChiaTien(BigDecimal tongTien, List<KhoanThanhToanDTO> cacKhoan) {
        if (cacKhoan == null || cacKhoan.isEmpty()) {
            if (tongTien.signum() == 0) {
                return BigDecimal.ZERO;                  // hoa don 0 dong (giam het) thi khong can thu tien
            }
            throw new NghiepVuException("Vui lòng nhập số tiền khách thanh toán");
        }

        BigDecimal khongPhaiTienMat = BigDecimal.ZERO;   // tong chuyen khoan + the
        KhoanThanhToanDTO tienMat = null;
        Set<String> daCo = new HashSet<String>();
        for (KhoanThanhToanDTO khoan : cacKhoan) {
            String pt = khoan.getPhuongThuc();
            if (!TIEN_MAT.equals(pt) && !CHUYEN_KHOAN.equals(pt) && !THE.equals(pt)) {
                throw new NghiepVuException("Hình thức thanh toán không hợp lệ");
            }
            if (!daCo.add(pt)) {
                throw new NghiepVuException("Mỗi hình thức thanh toán chỉ được nhập một lần");
            }
            if (khoan.getSoTienKhachDua() == null || khoan.getSoTienKhachDua().signum() <= 0) {
                throw new NghiepVuException("Số tiền của mỗi hình thức thanh toán phải lớn hơn 0");
            }
            if (khoan.getThamChieu() != null && khoan.getThamChieu().length() > DO_DAI_THAM_CHIEU_TOI_DA) {
                throw new NghiepVuException("Mã giao dịch / số thẻ tối đa " + DO_DAI_THAM_CHIEU_TOI_DA + " ký tự");
            }
            if (TIEN_MAT.equals(pt)) {
                tienMat = khoan;
            } else {
                khoan.setSoTienTinhVaoHoaDon(khoan.getSoTienKhachDua());
                khongPhaiTienMat = khongPhaiTienMat.add(khoan.getSoTienKhachDua());
            }
        }

        // note code nhu nay nhe ban: chuyen khoan + quet the phai dung so tien (khong co tien thua). Chi TIEN MAT moi duoc thoi lai.
        if (khongPhaiTienMat.compareTo(tongTien) > 0) {
            throw new NghiepVuException("Chuyển khoản + quẹt thẻ (" + khongPhaiTienMat.toPlainString()
                    + " đ) vượt quá tổng tiền hóa đơn. Chỉ tiền mặt mới có tiền thừa");
        }

        // phan con lai phai do TIEN MAT tra
        BigDecimal canTienMat = tongTien.subtract(khongPhaiTienMat);
        if (canTienMat.signum() == 0) {
            if (tienMat != null) {
                throw new NghiepVuException("Đã đủ tiền bằng chuyển khoản / thẻ, vui lòng bỏ trống ô tiền mặt");
            }
            return BigDecimal.ZERO;
        }
        BigDecimal khachDuaTienMat = tienMat == null ? BigDecimal.ZERO : tienMat.getSoTienKhachDua();
        if (khachDuaTienMat.compareTo(canTienMat) < 0) {
            throw new NghiepVuException("Khách còn thiếu " + canTienMat.subtract(khachDuaTienMat).toPlainString() + " đ");
        }
        tienMat.setSoTienTinhVaoHoaDon(canTienMat);      // phan tien mat thuc su tinh vao hoa don
        return khachDuaTienMat.subtract(canTienMat);     // phan du = tien thua
    }

    /** Hoa don chi co 1 hinh thuc thi luu hinh thuc do, tu 2 hinh thuc tro len thi luu NHIEU_HINH_THUC. */
    public static String phuongThucHoaDon(List<KhoanThanhToanDTO> cacKhoan) {
        if (cacKhoan == null || cacKhoan.isEmpty()) {
            return TIEN_MAT;
        }
        return cacKhoan.size() == 1 ? cacKhoan.get(0).getPhuongThuc() : "NHIEU_HINH_THUC";
    }
}

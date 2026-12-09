package com.pickhub.controller;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.KhachThanhVienDTO;
import com.pickhub.dto.KhoanThanhToanDTO;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.NhanVien;
import com.pickhub.service.IThanhToanThanhVienService;
import com.pickhub.service.IThanhVienService;
import com.pickhub.service.impl.ThanhToanThanhVienServiceImpl;
import com.pickhub.service.impl.ThanhVienServiceImpl;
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
 * Thanh toan hoa don tai quay CO KHACH THANH VIEN: POST /pos/api/thanh-toan-thanh-vien
 * Tham so: maKhach, diemDung (so diem tru thang vao hoa don), khoaGioHang, dong, maGiamGia, ghiChu, maYeuCau
 * + cac khoan chia doi tienMat / tienChuyenKhoan / tienQuetThe / thamChieuCK / thamChieuThe (nhu servlet thanh toan cu).
 * Servlet thanh toan cu (/pos/api/thanh-toan) GIU NGUYEN, khong con duoc pos.js goi.
 */
@WebServlet("/pos/api/thanh-toan-thanh-vien")
public class PosThanhToanThanhVienServlet extends HttpServlet {

    /** note code nhu nay nhe ban: nho maYeuCau da xu ly de bam "Thanh toan" 2 lan khong lap 2 hoa don (khong tru diem 2 lan). */
    private static final Set<String> DA_XU_LY = Collections.synchronizedSet(new HashSet<String>());

    private final IThanhToanThanhVienService thanhToanService = new ThanhToanThanhVienServiceImpl();
    private final IThanhVienService thanhVienService = new ThanhVienServiceImpl();

    @Override
    protected void doPost(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);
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
            Long maKhach = ServletUtil.docLong(yeuCau, "maKhach");
            HoaDon hoaDon = thanhToanService.thanhToan(nhanVien.getMaNhanVien(), maKhach, ServletUtil.docChuoi(yeuCau, "khoaGioHang"),
                    docDanhSachDong(ServletUtil.docChuoi(yeuCau, "dong")), ServletUtil.docChuoi(yeuCau, "maGiamGia"),
                    ServletUtil.docSo(yeuCau, "diemDung", 0), docCacKhoanThanhToan(yeuCau), ServletUtil.docChuoi(yeuCau, "ghiChu"));

            KhachThanhVienDTO khach = thanhVienService.timTheoId(maKhach);       // doc lai khach sau khi cap nhat diem / hang
            ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"maHoaDon\":" + hoaDon.getMaHoaDon()
                    + ",\"maTraCuu\":" + JsonUtil.chuoi(hoaDon.getMaTraCuu())
                    + ",\"tongTien\":" + JsonUtil.so(hoaDon.getTongTien())
                    + ",\"tienThua\":" + JsonUtil.so(hoaDon.getTienThua())
                    + ",\"tienKhachDua\":" + JsonUtil.so(hoaDon.getTienKhachDua())
                    + ",\"phuongThuc\":" + JsonUtil.chuoi(hoaDon.getPhuongThucThanhToan())
                    + ",\"diemDung\":" + hoaDon.getDiemSuDung()
                    + ",\"diemCong\":" + hoaDon.getDiemCong()
                    + ",\"khach\":" + khach.toJson() + "}");
        } catch (NghiepVuException loi) {
            DA_XU_LY.remove(maYeuCau);
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi(loi.getMessage()));
        } catch (RuntimeException loi) {
            DA_XU_LY.remove(maYeuCau);
            loi.printStackTrace();
            String thieuSql06 = PhienPosUtil.thongBaoThieuCauTruc(loi);
            if (thieuSql06 != null) {
                ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(thieuSql06));
                return;
            }
            ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(PosKhachApiServlet.soLoiCsdl(loi).startsWith("CSDL")
                    ? PosKhachApiServlet.soLoiCsdl(loi) : "Lỗi hệ thống khi lưu hóa đơn, hóa đơn chưa được tạo. Vui lòng thử lại."));
        }
    }

    private List<KhoanThanhToanDTO> docCacKhoanThanhToan(HttpServletRequest yeuCau) {
        List<KhoanThanhToanDTO> ketQua = new ArrayList<KhoanThanhToanDTO>();
        themKhoan(ketQua, ThanhToanUtil.TIEN_MAT, DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tienMat"), "Tiền mặt"), "");
        themKhoan(ketQua, ThanhToanUtil.CHUYEN_KHOAN, DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tienChuyenKhoan"), "Tiền chuyển khoản"), ServletUtil.docChuoi(yeuCau, "thamChieuCK"));
        themKhoan(ketQua, ThanhToanUtil.THE, DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tienQuetThe"), "Tiền quẹt thẻ"), ServletUtil.docChuoi(yeuCau, "thamChieuThe"));
        return ketQua;
    }

    private void themKhoan(List<KhoanThanhToanDTO> ds, String phuongThuc, BigDecimal soTien, String thamChieu) {
        if (soTien != null && soTien.signum() != 0) {
            ds.add(new KhoanThanhToanDTO(phuongThuc, soTien, thamChieu));
        }
    }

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

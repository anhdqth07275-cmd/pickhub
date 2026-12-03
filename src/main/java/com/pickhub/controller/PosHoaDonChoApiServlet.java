package com.pickhub.controller;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.HoaDonChoDTO;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.NhanVien;
import com.pickhub.service.IHoaDonChoService;
import com.pickhub.service.impl.HoaDonChoServiceImpl;
import com.pickhub.util.JsonUtil;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.PhienPosUtil;
import com.pickhub.util.ServletUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Hoa don cho (CHO_THANH_TOAN) tren POS: /pos/api/hoa-don-cho
 *   GET                                                   -> {"ok":true,"tong":N,"ds":[...]}
 *   POST thaoTac=luu  khoa,dong,maGiamGia,tenKhach,sdtKhach,ghiChu -> luu gio thanh hoa don cho
 *   POST thaoTac=mo   maHoaDon,khoaMoi                    -> mo lai len gio POS (khoaMoi la ma tab dich)
 *   POST thaoTac=xoa  maHoaDon                            -> huy hoa don cho, hoan ton kho
 */
@WebServlet("/pos/api/hoa-don-cho")
public class PosHoaDonChoApiServlet extends HttpServlet {

    private final IHoaDonChoService hoaDonChoService = new HoaDonChoServiceImpl();

    @Override
    protected void doGet(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);
        if (nhanVien == null) {
            PhienPosUtil.guiHetPhien(phanHoi);
            return;
        }
        try {
            List<HoaDonChoDTO> ds = hoaDonChoService.layDanhSach(nhanVien.getMaNhanVien(), PhienPosUtil.laQuanLy(nhanVien));
            StringBuilder sb = new StringBuilder("{\"ok\":true,\"tong\":").append(ds.size()).append(",\"ds\":[");
            for (int i = 0; i < ds.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(ds.get(i).toJson());
            }
            ServletUtil.guiJson(phanHoi, 200, sb.append("]}").toString());
        } catch (RuntimeException loi) {
            baoLoiHeThong(phanHoi, loi, "Lỗi hệ thống khi tải hóa đơn chờ");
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
        boolean laQuanLy = PhienPosUtil.laQuanLy(nhanVien);
        String thaoTac = nz(ServletUtil.docChuoi(yeuCau, "thaoTac"));
        try {
            if ("luu".equals(thaoTac)) {
                HoaDon hoaDon = hoaDonChoService.luuHoaDonCho(maNhanVien, nz(ServletUtil.docChuoi(yeuCau, "khoa")),
                        docDanhSachDong(nz(ServletUtil.docChuoi(yeuCau, "dong"))), ServletUtil.docChuoi(yeuCau, "maGiamGia"),
                        ServletUtil.docChuoi(yeuCau, "tenKhach"), ServletUtil.docChuoi(yeuCau, "sdtKhach"), ServletUtil.docChuoi(yeuCau, "ghiChu"));
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"maHoaDon\":" + hoaDon.getMaHoaDon() + ",\"ma\":" + JsonUtil.chuoi(hoaDon.getMaTraCuu()) + "}");
            } else if ("mo".equals(thaoTac)) {
                ServletUtil.guiJson(phanHoi, 200, hoaDonChoService.moLai(maNhanVien, laQuanLy, ServletUtil.docLong(yeuCau, "maHoaDon"),
                        nz(ServletUtil.docChuoi(yeuCau, "khoaMoi"))).toJson());
            } else if ("xoa".equals(thaoTac)) {
                hoaDonChoService.xoa(maNhanVien, laQuanLy, ServletUtil.docLong(yeuCau, "maHoaDon"));
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true}");
            } else {
                ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi("Thao tác không hợp lệ"));
            }
        } catch (NghiepVuException loi) {
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi(loi.getMessage()));
        } catch (RuntimeException loi) {
            baoLoiHeThong(phanHoi, loi, "Lỗi hệ thống khi xử lý hóa đơn chờ");
        }
    }

    private void baoLoiHeThong(HttpServletResponse phanHoi, RuntimeException loi, String macDinh) throws IOException {
        loi.printStackTrace();
        String thieuSql = PhienPosUtil.thongBaoThieuCauTruc(loi);
        ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(thieuSql != null ? thieuSql : macDinh));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private List<DongBanDTO> docDanhSachDong(String chuoi) {
        List<DongBanDTO> ketQua = new ArrayList<DongBanDTO>();
        if (chuoi.trim().isEmpty()) {
            return ketQua;
        }
        try {
            for (String phan : chuoi.split(",")) {
                String[] cap = phan.split(":");
                ketQua.add(new DongBanDTO(Long.valueOf(cap[0].trim()), Integer.parseInt(cap[1].trim())));
            }
        } catch (RuntimeException loi) {
            throw new NghiepVuException("Dữ liệu giỏ hàng không hợp lệ");
        }
        return ketQua;
    }
}

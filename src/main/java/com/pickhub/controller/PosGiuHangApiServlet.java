package com.pickhub.controller;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.KetQuaGiuHangDTO;
import com.pickhub.entity.NhanVien;
import com.pickhub.service.IGiuTonKhoService;
import com.pickhub.service.impl.GiuTonKhoServiceImpl;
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
 * Giu / hoan ton kho theo gio hang POS: POST /pos/api/giu-hang
 *   thaoTac=dat       khoa=..., dong=id:sl,id:sl   -> dat so luong gio dang giu = dong (tru / cong phan chenh lech, idempotent)
 *   thaoTac=huy       khoa=...                     -> huy gio: hoan lai toan bo phan dang giu
 *   thaoTac=doiChieu  cacKhoa=k1,k2                -> khi tai lai trang: tra hang cua gio mo coi / qua han
 */
@WebServlet("/pos/api/giu-hang")
public class PosGiuHangApiServlet extends HttpServlet {

    private final IGiuTonKhoService giuTonKhoService = new GiuTonKhoServiceImpl();

    @Override
    protected void doPost(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        NhanVien nhanVien = PhienPosUtil.layNhanVien(yeuCau);
        if (nhanVien == null) {
            PhienPosUtil.guiHetPhien(phanHoi);
            return;
        }
        String thaoTac = nz(ServletUtil.docChuoi(yeuCau, "thaoTac"));
        String khoa = nz(ServletUtil.docChuoi(yeuCau, "khoa"));
        List<DongBanDTO> dong = new ArrayList<DongBanDTO>();
        try {
            if ("doiChieu".equals(thaoTac)) {
                List<String> cacKhoa = new ArrayList<String>();
                for (String k : nz(ServletUtil.docChuoi(yeuCau, "cacKhoa")).split(",")) {
                    if (!k.trim().isEmpty()) {
                        cacKhoa.add(k.trim());
                    }
                }
                int soGio = giuTonKhoService.doiChieuKhiTai(nhanVien.getMaNhanVien(), cacKhoa);
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"daTra\":" + soGio + "}");
            } else if ("huy".equals(thaoTac)) {
                ServletUtil.guiJson(phanHoi, 200, giuTonKhoService.huyGiuHang(nhanVien.getMaNhanVien(), khoa).toJson());
            } else if ("dat".equals(thaoTac)) {
                dong = docDanhSachDong(nz(ServletUtil.docChuoi(yeuCau, "dong")));
                ServletUtil.guiJson(phanHoi, 200, giuTonKhoService.datGiuHang(nhanVien.getMaNhanVien(), khoa, dong).toJson());
            } else {
                ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi("Thao tác không hợp lệ"));
            }
        } catch (NghiepVuException loi) {
            // bi tu choi (het hang...): gui kem so luong DANG GIU that de man hinh tu sua lai gio cho khop server
            List<Long> them = new ArrayList<Long>();
            for (DongBanDTO d : dong) {
                them.add(d.getMaChiTietSanPham());
            }
            String json;
            try {
                json = giuTonKhoService.xemTrangThai(khoa, them).toJsonLoi(loi.getMessage());
            } catch (RuntimeException e) {
                json = JsonUtil.loi(loi.getMessage());
            }
            ServletUtil.guiJson(phanHoi, 200, json);
        } catch (RuntimeException loi) {
            loi.printStackTrace();
            String thieuSql = PhienPosUtil.thongBaoThieuCauTruc(loi);
            ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(thieuSql != null ? thieuSql : "Lỗi hệ thống khi giữ tồn kho"));
        }
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    /** "12:2,15:1" -> danh sach dong. Sai dinh dang thi NghiepVuException. */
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

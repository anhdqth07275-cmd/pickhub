package com.pickhub.controller;

import com.pickhub.dto.HoaDonQuayDongDTO;
import com.pickhub.dto.TongKetNgayDTO;
import com.pickhub.entity.NhanVien;
import com.pickhub.service.ICaBanHangService;
import com.pickhub.service.IHoaDonService;
import com.pickhub.service.impl.CaBanHangServiceImpl;
import com.pickhub.service.impl.HoaDonServiceImpl;
import com.pickhub.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Hoa don da ban tai quay: GET /pos/hoa-don?tuKhoa=&tuNgay=&denNgay=&tatCa=1&maCa=
 * Nhan vien thuong chi xem hoa don CUA MINH; QUAN_TRI / QUAN_LY xem duoc cua tat ca (tick "tatCa").
 */
@WebServlet("/pos/hoa-don")
public class HoaDonTaiQuayServlet extends HttpServlet {

    private final IHoaDonService hoaDonService = new HoaDonServiceImpl();
    private final ICaBanHangService caService = new CaBanHangServiceImpl();

    @Override
    protected void doGet(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws ServletException, IOException {
        NhanVien nhanVien = (NhanVien) yeuCau.getSession().getAttribute("nhanVien");
        boolean laQuanLy = "QUAN_TRI".equals(nhanVien.getVaiTro()) || "QUAN_LY".equals(nhanVien.getVaiTro());
        boolean xemTatCa = laQuanLy && "1".equals(ServletUtil.docChuoi(yeuCau, "tatCa"));
        Long locNhanVien = xemTatCa ? null : nhanVien.getMaNhanVien();       // chan nhan vien thuong xem hoa don nguoi khac

        LocalDate homNay = LocalDate.now();
        LocalDate tuNgay = docNgay(ServletUtil.docChuoi(yeuCau, "tuNgay"), homNay);
        LocalDate denNgay = docNgay(ServletUtil.docChuoi(yeuCau, "denNgay"), homNay);
        if (denNgay.isBefore(tuNgay)) {
            denNgay = tuNgay;
        }

        List<HoaDonQuayDongDTO> danhSach = hoaDonService.timHoaDonTaiQuay(ServletUtil.docChuoi(yeuCau, "tuKhoa"), tuNgay, denNgay, locNhanVien);
        TongKetNgayDTO tongKet;
        Long maCa = docMaCa(ServletUtil.docChuoi(yeuCau, "maCa"));
        if (maCa == null) {
            tongKet = hoaDonService.tongKet(tuNgay, denNgay, locNhanVien);      // "Tat ca ca": giu nguyen cach tinh cu
        } else {
            // note code nhu nay nhe ban: loc theo ca ngay o Java tren danh sach da co (moi hoa don da mang maCaBanHang), KHONG them SQL.
            //   So hoa don + doanh thu cua ca duoc tinh lai tu danh sach da loc (chi tinh hoa don HOAN_THANH, giong cach tinh cu)
            List<HoaDonQuayDongDTO> theoCa = new ArrayList<HoaDonQuayDongDTO>();
            long soHoaDon = 0;
            BigDecimal doanhThu = BigDecimal.ZERO;
            for (HoaDonQuayDongDTO dong : danhSach) {
                if (maCa.equals(dong.getMaCaBanHang())) {
                    theoCa.add(dong);
                    if ("HOAN_THANH".equals(dong.getTrangThai())) {
                        soHoaDon++;
                        doanhThu = doanhThu.add(dong.getTongTien());
                    }
                }
            }
            danhSach = theoCa;
            tongKet = new TongKetNgayDTO(soHoaDon, doanhThu);
        }
        yeuCau.setAttribute("danhSach", danhSach);
        yeuCau.setAttribute("tongKet", tongKet);
        // note code nhu nay nhe ban: danh sach ca de do vao o loc; JSP / JS se chi hien nhung ca nam trong ngay dang chon
        yeuCau.setAttribute("danhSachCa", caService.layCaDeLoc(locNhanVien));
        yeuCau.setAttribute("maCaChon", maCa);
        yeuCau.setAttribute("tuNgay", tuNgay.toString());
        yeuCau.setAttribute("denNgay", denNgay.toString());
        yeuCau.setAttribute("laQuanLy", laQuanLy);
        yeuCau.setAttribute("xemTatCa", xemTatCa);
        yeuCau.getRequestDispatcher("/jsp/pos/hoa-don.jsp").forward(yeuCau, phanHoi);
    }

    private Long docMaCa(String chuoi) {
        if (chuoi.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(chuoi);
        } catch (NumberFormatException loi) {
            return null;
        }
    }

    private LocalDate docNgay(String chuoi, LocalDate macDinh) {
        if (chuoi.isEmpty()) {
            return macDinh;
        }
        try {
            return LocalDate.parse(chuoi);
        } catch (DateTimeParseException loi) {
            return macDinh;
        }
    }
}

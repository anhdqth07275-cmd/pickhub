package controller;

import dto.BoLoc;
import dto.PhanTrang;
import entity.HoaDon;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.pickhub.service.ICaBanHangService;
import com.pickhub.service.impl.CaBanHangServiceImpl;
import repository.HoaDonRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Danh sach don hang: /wp-admin/don-hang  (module M7).
 * Bang lien quan: HoaDon. Loc theo trang thai, tim theo ma tra cuu / ten nguoi nhan / SDT.
 */
@WebServlet("/wp-admin/don-hang")
public class HoaDonServlet extends BaseServlet {

    private final HoaDonRepository hoaDonRepo = new HoaDonRepository();
    private final ICaBanHangService caService = new CaBanHangServiceImpl();

    private LocalDate docNgay(String chuoi) {
        try {
            return chuoi.isEmpty() ? null : LocalDate.parse(chuoi);
        } catch (DateTimeParseException loi) {
            return null;
        }
    }

    private Long docMaCa(String chuoi) {
        try {
            return chuoi.isEmpty() ? null : Long.valueOf(chuoi);
        } catch (NumberFormatException loi) {
            return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String trangThai = docChuoi(req, "trangThai");

        BoLoc loc = new BoLoc()
                .cotTim("maTraCuu,tenNguoiNhan,soDienThoaiNguoiNhan")
                .tuKhoa(docChuoi(req, "tuKhoa"))
                .cotTrangThai("trangThai")
                .trangThai(trangThai)
                .sapXep("x.maHoaDon desc")
                .trang(docSo(req, "trang", 1))
                .kichThuoc(10);

        // note code nhu nay nhe ban: GIO_HANG la gio hang cua khach, chua phai don -> chi hien khi admin chu dong chon loc "Gio hang"
        StringBuilder dieuKien = new StringBuilder();
        if (trangThai.isEmpty()) dieuKien.append("x.trangThai not in ('GIO_HANG','CHO_THANH_TOAN')");

        // note code nhu nay nhe ban: loc theo NGAY (khong bat buoc) va theo CA LAM VIEC, giong man hinh Hoa don POS.
        //   Ngay doc bang LocalDate.parse (sai dinh dang thi bo qua), ma ca doc bang Long -> khong the chen HQL; gia tri di qua tham so.
        LocalDate tuNgay = docNgay(docChuoi(req, "tuNgay"));
        LocalDate denNgay = docNgay(docChuoi(req, "denNgay"));
        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) denNgay = tuNgay;
        if (tuNgay != null) {
            dieuKien.append(dieuKien.length() > 0 ? " and " : "").append("x.ngayDatHang >= :tuNgay");
            loc.thamSo("tuNgay", tuNgay.atStartOfDay());
        }
        if (denNgay != null) {
            dieuKien.append(dieuKien.length() > 0 ? " and " : "").append("x.ngayDatHang < :denNgay");
            loc.thamSo("denNgay", denNgay.plusDays(1).atStartOfDay());
        }
        Long maCa = docMaCa(docChuoi(req, "maCa"));
        if (maCa != null) {
            dieuKien.append(dieuKien.length() > 0 ? " and " : "").append("x.maCaBanHang = :maCa");
            loc.thamSo("maCa", maCa);
        }
        if (dieuKien.length() > 0) loc.dieuKienThem(dieuKien.toString());
        req.setAttribute("danhSachCa", caService.layCaDeLoc(null));       // Admin thay ca cua moi nhan vien
        req.setAttribute("maCaChon", maCa);
        req.setAttribute("tuNgay", tuNgay == null ? "" : tuNgay.toString());
        req.setAttribute("denNgay", denNgay == null ? "" : denNgay.toString());

        PhanTrang<HoaDon> pt = hoaDonRepo.timKiem(loc);
        req.setAttribute("pt", pt);
        req.setAttribute("duongDan", "/wp-admin/don-hang");
        req.setAttribute("soChoXacNhan", hoaDonRepo.demCoDieuKien("x.trangThai = 'CHO_XAC_NHAN'"));
        hienThi(req, resp, "don-hang/danh-sach", "don-hang", "Đơn hàng");
    }
}

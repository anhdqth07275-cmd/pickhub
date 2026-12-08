package com.pickhub.controller;

import com.pickhub.dto.KetQuaPhieuDTO;
import com.pickhub.dto.PhieuKhaDungDTO;
import com.pickhub.dto.QuyTacDiem;
import com.pickhub.dto.VoucherDoiDiemDTO;
import com.pickhub.entity.PhieuGiamGia;
import com.pickhub.entity.ViVoucherKhach;
import com.pickhub.service.IThanhVienService;
import com.pickhub.service.impl.ThanhVienServiceImpl;
import com.pickhub.util.DinhDangUtil;
import com.pickhub.util.JsonUtil;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.ThanhVienUtil;
import com.pickhub.util.ServletUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * API the tich diem + voucher cho POS (cung cach tra JSON voi cac API POS khac):
 *   GET  ?thaoTac=cauHinh                              -> gia tri 1 diem, so tab toi da
 *   GET  ?thaoTac=dsDoi&maKhach=                       -> voucher dang chay co the doi bang diem
 *   GET  ?thaoTac=dsVoucher&maKhach=&tamTinh=          -> voucher dung duoc cho khach nay (thuong + trong vi)
 *   GET  ?thaoTac=xemTruoc&maKhach=&ma=&tamTinh=       -> xem truoc so tien giam cua 1 ma (co kiem tra khach)
 *   POST thaoTac=doi (maKhach, maPhieu)                -> DOI DIEM LAY VOUCHER (tru diem ngay, cap vao vi)
 */
@WebServlet("/pos/api/diem")
public class PosDiemApiServlet extends HttpServlet {

    private final IThanhVienService thanhVienService = new ThanhVienServiceImpl();

    @Override
    protected void doGet(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        try {
            String thaoTac = ServletUtil.docChuoi(yeuCau, "thaoTac");
            Long maKhach = ServletUtil.docLong(yeuCau, "maKhach");
            if ("cauHinh".equals(thaoTac)) {
                QuyTacDiem q = thanhVienService.layQuyTacDiem();
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"giaTriDiem\":" + JsonUtil.so(q.getGiaTriDiem())
                        + ",\"diemToiThieu\":" + q.getDiemToiThieu() + ",\"tyLeToiDa\":" + q.getTyLeToiDa()
                        + ",\"soTabToiDa\":" + ThanhVienUtil.SO_TAB_TOI_DA + "}");
            } else if ("dsDoi".equals(thaoTac)) {
                List<VoucherDoiDiemDTO> ds = thanhVienService.layVoucherDoiDiem(maKhach);
                StringBuilder json = new StringBuilder("{\"ok\":true,\"ds\":[");
                for (int i = 0; i < ds.size(); i++) {
                    VoucherDoiDiemDTO d = ds.get(i);
                    if (i > 0) json.append(',');
                    json.append("{\"maPhieu\":").append(d.getMaPhieu()).append(",\"ma\":").append(JsonUtil.chuoi(d.getMa()))
                            .append(",\"ten\":").append(JsonUtil.chuoi(d.getTen())).append(",\"moTa\":").append(JsonUtil.chuoi(d.getMoTaGiam()))
                            .append(",\"diemCan\":").append(d.getDiemCan()).append(",\"duDiem\":").append(d.getDuDiem())
                            .append(",\"hanDung\":").append(JsonUtil.chuoi(d.getHanDung()))
                            .append(",\"donToiThieu\":").append(JsonUtil.so(d.getDonToiThieu())).append('}');
                }
                ServletUtil.guiJson(phanHoi, 200, json.append("]}").toString());
            } else if ("dsVoucher".equals(thaoTac)) {
                BigDecimal tamTinh = docTien(yeuCau);
                List<PhieuKhaDungDTO> ds = thanhVienService.layVoucherChoPos(maKhach, tamTinh);
                Set<Long> trongVi = thanhVienService.layPhieuTrongVi(maKhach);
                StringBuilder json = new StringBuilder("{\"ok\":true,\"ds\":[");
                for (int i = 0; i < ds.size(); i++) {
                    PhieuKhaDungDTO d = ds.get(i);
                    PhieuGiamGia p = d.getPhieu();
                    if (i > 0) json.append(',');
                    // cung cac truong voi API voucher cu de pos.js dung lai ham ve, them "vi" = voucher khach da doi bang diem
                    json.append("{\"ma\":").append(JsonUtil.chuoi(p.getMaGiamGia()))
                            .append(",\"ten\":").append(JsonUtil.chuoi(p.getTenPhieu()))
                            .append(",\"loai\":").append(JsonUtil.chuoi(p.getLoaiGiam()))
                            .append(",\"giaTri\":").append(JsonUtil.so(p.getGiaTriGiam()))
                            .append(",\"giamToiDa\":").append(JsonUtil.so(p.getGiamToiDa()))
                            .append(",\"donToiThieu\":").append(JsonUtil.so(p.getGiaTriDonToiThieu()))
                            .append(",\"hanDung\":").append(JsonUtil.chuoi(DinhDangUtil.ngayGio(p.getNgayKetThuc())))
                            .append(",\"moiNguoi\":").append(p.getGioiHanMoiNguoi() == null ? "null" : String.valueOf(p.getGioiHanMoiNguoi()))
                            .append(",\"conLuot\":").append(p.getGioiHanSuDung() == null ? "null" : String.valueOf(Math.max(0, p.getGioiHanSuDung() - p.getSoLanDaSuDung())))
                            .append(",\"vi\":").append(trongVi.contains(p.getMaPhieuGiamGia()))
                            .append(",\"duDieuKien\":").append(d.isDuDieuKien())
                            .append(",\"soTienGiam\":").append(JsonUtil.so(d.getSoTienGiam()))
                            .append(",\"canThem\":").append(JsonUtil.so(d.getCanThemTien())).append('}');
                }
                ServletUtil.guiJson(phanHoi, 200, json.append("]}").toString());
            } else if ("xemTruoc".equals(thaoTac)) {
                KetQuaPhieuDTO kq = thanhVienService.xemTruocVoucher(maKhach, ServletUtil.docChuoi(yeuCau, "ma"), docTien(yeuCau));
                ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"ma\":" + JsonUtil.chuoi(kq.getPhieu().getMaGiamGia())
                        + ",\"ten\":" + JsonUtil.chuoi(kq.getPhieu().getTenPhieu()) + ",\"soTienGiam\":" + JsonUtil.so(kq.getSoTienGiam()) + "}");
            } else {
                ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi("Thao tác không hợp lệ"));
            }
        } catch (NghiepVuException loi) {
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi(loi.getMessage()));
        } catch (RuntimeException loi) {
            loi.printStackTrace();
            ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(PosKhachApiServlet.soLoiCsdl(loi)));
        }
    }

    @Override
    protected void doPost(HttpServletRequest yeuCau, HttpServletResponse phanHoi) throws IOException {
        try {
            if (!"doi".equals(ServletUtil.docChuoi(yeuCau, "thaoTac"))) {
                ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi("Thao tác không hợp lệ"));
                return;
            }
            Long maKhach = ServletUtil.docLong(yeuCau, "maKhach");
            ViVoucherKhach vi = thanhVienService.doiDiemLayVoucher(maKhach, ServletUtil.docLong(yeuCau, "maPhieu"));
            int diemConLai = thanhVienService.timTheoId(maKhach).getDiem();      // doc lai diem that sau khi tru
            ServletUtil.guiJson(phanHoi, 200, "{\"ok\":true,\"ma\":" + JsonUtil.chuoi(vi.getPhieuGiamGia().getMaGiamGia())
                    + ",\"ten\":" + JsonUtil.chuoi(vi.getPhieuGiamGia().getTenPhieu()) + ",\"diemConLai\":" + diemConLai + "}");
        } catch (NghiepVuException loi) {
            ServletUtil.guiJson(phanHoi, 200, JsonUtil.loi(loi.getMessage()));
        } catch (RuntimeException loi) {
            loi.printStackTrace();
            ServletUtil.guiJson(phanHoi, 500, JsonUtil.loi(PosKhachApiServlet.soLoiCsdl(loi)));
        }
    }

    private BigDecimal docTien(HttpServletRequest yeuCau) {
        BigDecimal t = DinhDangUtil.docTien(ServletUtil.docChuoi(yeuCau, "tamTinh"), "Tạm tính");
        return t == null ? BigDecimal.ZERO : t;
    }
}

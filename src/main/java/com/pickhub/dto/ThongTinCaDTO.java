package com.pickhub.dto;

import com.pickhub.entity.CaBanHang;
import com.pickhub.util.DinhDangUtil;
import com.pickhub.util.JsonUtil;

import java.math.BigDecimal;

/** Thong tin ca DANG MO cua thu ngan, tra cho man hinh POS (popup chot ca). */
public class ThongTinCaDTO {

    /** Chua mo ca: pos-ca.js thay dangMo = false thi bat popup "Mo ca". */
    public static final String JSON_CHUA_MO = "{\"ok\":true,\"dangMo\":false}";

    private final CaBanHang ca;
    private final SoLieuCaDTO soLieu;
    private final BigDecimal tienDuKien;

    public ThongTinCaDTO(CaBanHang ca, SoLieuCaDTO soLieu, BigDecimal tienDuKien) {
        this.ca = ca;
        this.soLieu = soLieu;
        this.tienDuKien = tienDuKien;
    }

    /** Cua hang chua mo ca. duocQuanLy = true: hien popup MO CA; false (nhan vien): hien popup CHAN "Ca chua mo". */
    public static String jsonChuaMo(boolean duocQuanLy) {
        return "{\"ok\":true,\"dangMo\":false,\"duocQuanLy\":" + duocQuanLy + "}";
    }

    /** Nhu toJson() nhung them co duocQuanLy de pos-ca.js biet an nut "Chot ca" voi nhan vien. */
    public String toJson(boolean duocQuanLy) {
        String json = toJson();
        return json.substring(0, json.length() - 1) + ",\"duocQuanLy\":" + duocQuanLy + "}";
    }

    public String toJson() {
        return "{\"ok\":true,\"dangMo\":true"
                + ",\"maCa\":" + ca.getMaCaBanHang()
                + ",\"moLuc\":" + JsonUtil.chuoi(DinhDangUtil.ngayGio(ca.getNgayMoCa()))
                + ",\"tienDauCa\":" + JsonUtil.so(ca.getTienDauCa())
                + ",\"doanhThu\":" + JsonUtil.so(soLieu.getTongDoanhThu())
                + ",\"tienMat\":" + JsonUtil.so(soLieu.getTongTienMat())
                + ",\"chuyenKhoan\":" + JsonUtil.so(soLieu.getTongChuyenKhoan())
                + ",\"tongThu\":" + JsonUtil.so(soLieu.getTongThu())
                + ",\"tongChi\":" + JsonUtil.so(soLieu.getTongChi())
                + ",\"tienThua\":" + JsonUtil.so(soLieu.getTienThuaTraKhach())
                + ",\"tienMatNhan\":" + JsonUtil.so(soLieu.getTienMatNhan())
                + ",\"tongThe\":" + JsonUtil.so(soLieu.getTongThe())
                + ",\"thuKhac\":" + JsonUtil.so(soLieu.getTongThuKhac())
                + ",\"chiKhac\":" + JsonUtil.so(soLieu.getTongChiKhac())
                + ",\"tienDuKien\":" + JsonUtil.so(tienDuKien) + "}";
    }
}
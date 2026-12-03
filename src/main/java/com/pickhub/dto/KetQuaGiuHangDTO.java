package com.pickhub.dto;

import com.pickhub.util.JsonUtil;

import java.util.Map;
import java.util.TreeMap;

/**
 * Ket qua cua thao tac giu / tra hang tren gio POS, tra ve cho pos.js cap nhat man hinh:
 *   ton = maChiTietSanPham -> soLuongTon CON LAI trong database (da tru phan MOI gio dang giu),
 *   giu = maChiTietSanPham -> so luong gio hang nay dang giu.
 * Ca 2 map chi chua cac bien the lien quan toi thao tac (khong tra ca kho).
 */
public class KetQuaGiuHangDTO {

    private final Map<Long, Integer> ton;
    private final Map<Long, Integer> giu;

    public KetQuaGiuHangDTO(Map<Long, Integer> ton, Map<Long, Integer> giu) {
        this.ton = ton == null ? new TreeMap<Long, Integer>() : ton;
        this.giu = giu == null ? new TreeMap<Long, Integer>() : giu;
    }

    public Map<Long, Integer> getTon() {
        return ton;
    }

    public Map<Long, Integer> getGiu() {
        return giu;
    }

    /** {"ok":true,"ton":{"12":5},"giu":{"12":2}} */
    public String toJson() {
        return "{\"ok\":true,\"ton\":" + mapJson(ton) + ",\"giu\":" + mapJson(giu) + "}";
    }

    /**
     * {"ok":false,"thongBao":"...","ton":{...},"giu":{...}}: thao tac bi tu choi (het hang...), kem so luong DANG GIU that
     * tren server de man hinh tu sua lai gio cho khop.
     */
    public String toJsonLoi(String thongBao) {
        return "{\"ok\":false,\"thongBao\":" + JsonUtil.chuoi(thongBao) + ",\"ton\":" + mapJson(ton) + ",\"giu\":" + mapJson(giu) + "}";
    }

    private static String mapJson(Map<Long, Integer> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean dau = true;
        for (Map.Entry<Long, Integer> e : map.entrySet()) {
            if (!dau) {
                sb.append(',');
            }
            dau = false;
            sb.append('"').append(e.getKey()).append("\":").append(e.getValue());
        }
        return sb.append('}').toString();
    }
}

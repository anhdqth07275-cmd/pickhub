package com.pickhub.dto;

import com.pickhub.util.JsonUtil;

import java.util.ArrayList;
import java.util.List;

/** Du lieu tra ve khi thu ngan MO LAI 1 hoa don cho: thong tin khach / ghi chu / ma giam gia + cac dong hang. */
public class HoaDonChoMoLaiDTO {

    private String tenKhach = "";
    private String soDienThoai = "";
    private String ghiChu = "";
    private String maGiamGia = "";
    private List<DongBanDTO> dong = new ArrayList<DongBanDTO>();                       // (maChiTietSanPham, soLuong) do repository doc tu DB
    private List<DongHoaDonChoDTO> chiTiet = new ArrayList<DongHoaDonChoDTO>();        // dong day du (ten, gia, ton) do service them vao

    public String getTenKhach() {
        return tenKhach;
    }

    public void setTenKhach(String tenKhach) {
        this.tenKhach = tenKhach;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getMaGiamGia() {
        return maGiamGia;
    }

    public void setMaGiamGia(String maGiamGia) {
        this.maGiamGia = maGiamGia;
    }

    public List<DongBanDTO> getDong() {
        return dong;
    }

    public void setDong(List<DongBanDTO> dong) {
        this.dong = dong;
    }

    public List<DongHoaDonChoDTO> getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(List<DongHoaDonChoDTO> chiTiet) {
        this.chiTiet = chiTiet;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder("{\"ok\":true");
        sb.append(",\"khach\":").append(JsonUtil.chuoi(tenKhach));
        sb.append(",\"sdt\":").append(JsonUtil.chuoi(soDienThoai));
        sb.append(",\"ghiChu\":").append(JsonUtil.chuoi(ghiChu));
        sb.append(",\"maGiamGia\":").append(JsonUtil.chuoi(maGiamGia));
        sb.append(",\"dong\":[");
        for (int i = 0; i < chiTiet.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(chiTiet.get(i).toJson());
        }
        return sb.append("]}").toString();
    }
}

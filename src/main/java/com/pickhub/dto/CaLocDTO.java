package com.pickhub.dto;

/**
 * 1 ca ban hang dung de do vao o loc "Ca lam viec" o man hinh Hoa don da ban (POS).
 * Ngay luu dang yyyy-MM-dd de JavaScript so sanh voi o chon ngay (input type=date).
 */
public class CaLocDTO {

    private final Long maCa;
    private final String ngayMo;       // yyyy-MM-dd
    private final String ngayDong;     // yyyy-MM-dd, rong neu ca dang mo
    private final String gioMo;        // HH:mm
    private final String gioDong;      // HH:mm, rong neu ca dang mo
    private final String tenNhanVien;
    private final boolean dangMo;
    private final int soThuTu;         // ca thu may trong ngay mo ca (Ca 1, Ca 2...)

    public CaLocDTO(Long maCa, String ngayMo, String ngayDong, String gioMo, String gioDong, String tenNhanVien, boolean dangMo, int soThuTu) {
        this.maCa = maCa;
        this.ngayMo = ngayMo;
        this.ngayDong = ngayDong;
        this.gioMo = gioMo;
        this.gioDong = gioDong;
        this.tenNhanVien = tenNhanVien;
        this.dangMo = dangMo;
        this.soThuTu = soThuTu;
    }

    public Long getMaCa() { return maCa; }
    public String getNgayMo() { return ngayMo; }
    public String getNgayDong() { return ngayDong; }
    public String getGioMo() { return gioMo; }
    public String getGioDong() { return gioDong; }
    public String getTenNhanVien() { return tenNhanVien; }
    public boolean isDangMo() { return dangMo; }
    public int getSoThuTu() { return soThuTu; }
}

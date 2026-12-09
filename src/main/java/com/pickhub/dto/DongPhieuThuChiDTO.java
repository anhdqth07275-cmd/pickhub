package com.pickhub.dto;

import java.math.BigDecimal;

/** 1 dong phieu thu / chi trong man hinh chi tiet ca (admin). Ngay gio da dinh dang san de JSP in thang. */
public class DongPhieuThuChiDTO {

    private final String loai;              // THU | CHI
    private final String phuongThuc;        // nhan tieng Viet: Tien mat / Chuyen khoan / The
    private final boolean tienMat;          // true = di qua ket (tinh vao tien du kien)
    private final BigDecimal soTien;
    private final String lyDo;
    private final String nguoiTao;
    private final String thoiGian;

    public DongPhieuThuChiDTO(String loai, String phuongThuc, boolean tienMat, BigDecimal soTien, String lyDo, String nguoiTao, String thoiGian) {
        this.loai = loai;
        this.phuongThuc = phuongThuc;
        this.tienMat = tienMat;
        this.soTien = soTien;
        this.lyDo = lyDo;
        this.nguoiTao = nguoiTao;
        this.thoiGian = thoiGian;
    }

    public String getLoai() { return loai; }
    public String getPhuongThuc() { return phuongThuc; }
    public boolean isTienMat() { return tienMat; }
    public BigDecimal getSoTien() { return soTien; }
    public String getLyDo() { return lyDo; }
    public String getNguoiTao() { return nguoiTao; }
    public String getThoiGian() { return thoiGian; }
}

package com.pickhub.dto;

import java.math.BigDecimal;

/** Quy tac TIEU diem doc tu bang CauHinhHeThong. */
public class QuyTacDiem {
    private final BigDecimal giaTriDiem;   // 1 diem = bao nhieu dong
    private final int diemToiThieu;        // min_points_to_redeem
    private final int tyLeToiDa;           // max_redeem_percent (% tien hang)

    public QuyTacDiem(BigDecimal giaTriDiem, int diemToiThieu, int tyLeToiDa) {
        this.giaTriDiem = giaTriDiem;
        this.diemToiThieu = diemToiThieu;
        this.tyLeToiDa = tyLeToiDa;
    }

    public BigDecimal getGiaTriDiem() { return giaTriDiem; }

    public int getDiemToiThieu() { return diemToiThieu; }

    public int getTyLeToiDa() { return tyLeToiDa; }
}

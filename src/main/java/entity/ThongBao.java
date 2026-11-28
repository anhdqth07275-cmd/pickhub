package entity; // cung package voi cac entity khac

import jakarta.persistence.*; // neu cac entity cu dung javax.persistence thi doi lai cho giong
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ThongBao")
public class ThongBao {
    public static final String DON_HANG_MOI = "DON_HANG_MOI";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maThongBao")
    private Long maThongBao;

    @Column(name = "loaiThongBao", nullable = false, length = 30)
    private String loaiThongBao = DON_HANG_MOI;

    @Column(name = "tieuDe", nullable = false, length = 150)
    private String tieuDe;

    @Column(name = "noiDung", length = 500)
    private String noiDung;

    @Column(name = "maHoaDon")
    private Long maHoaDon;

    @Column(name = "maTraCuu", length = 20)
    private String maTraCuu;

    @Column(name = "kenhBan", length = 10)
    private String kenhBan;

    @Column(name = "tongTien", precision = 12, scale = 0)
    private BigDecimal tongTien;

    @Column(name = "duongDan", length = 255)
    private String duongDan;

    @Column(name = "daDoc", nullable = false)
    private boolean daDoc = false;

    @Column(name = "thoiGianTao", nullable = false)
    private LocalDateTime thoiGianTao = LocalDateTime.now().withNano(0);

    public Long getMaThongBao() { return maThongBao; }
    public String getLoaiThongBao() { return loaiThongBao; }
    public void setLoaiThongBao(String v) { this.loaiThongBao = v; }
    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String v) { this.tieuDe = v; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String v) { this.noiDung = v; }
    public Long getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(Long v) { this.maHoaDon = v; }
    public String getMaTraCuu() { return maTraCuu; }
    public void setMaTraCuu(String v) { this.maTraCuu = v; }
    public String getKenhBan() { return kenhBan; }
    public void setKenhBan(String v) { this.kenhBan = v; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal v) { this.tongTien = v; }
    public String getDuongDan() { return duongDan; }
    public void setDuongDan(String v) { this.duongDan = v; }
    public boolean isDaDoc() { return daDoc; }
    public void setDaDoc(boolean v) { this.daDoc = v; }
    public LocalDateTime getThoiGianTao() { return thoiGianTao; }
    public void setThoiGianTao(LocalDateTime v) { this.thoiGianTao = v; }
}

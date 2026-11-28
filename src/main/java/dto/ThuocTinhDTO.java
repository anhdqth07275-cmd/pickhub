package dto;

import java.time.LocalDateTime;

/** Dung chung cho 4 thuoc tinh: mau sac, chat lieu, khoi luong, chu vi tay cam. */
public class ThuocTinhDTO {
    private final Long ma;
    private final String giaTri;
    private final String trangThai;
    private final LocalDateTime ngayTao;
    private String giaTriTho;      // gia tri goc dung de ghep ma hang (VD "240", "4.375"); chi co khi tao tu ThuocTinhService
    private String maVietTat;      // chi dung cho MAU SAC (VD BK)

    public ThuocTinhDTO(Long ma, String giaTri, String trangThai, LocalDateTime ngayTao) {
        this.ma = ma; this.giaTri = giaTri; this.trangThai = trangThai; this.ngayTao = ngayTao;
    }

    // Thêm constructor 5 tham số để tương thích với các lệnh gọi trong ThuocTinhService
    public ThuocTinhDTO(Long ma, String giaTri, String boQua, String trangThai, LocalDateTime ngayTao) {
        this(ma, giaTri, trangThai, ngayTao);
        this.giaTriTho = boQua;
    }

    public Long getMa() { return ma; }
    public String getGiaTri() { return giaTri; }
    public String getTrangThai() { return trangThai; }
    public LocalDateTime getNgayTao() { return ngayTao; }
    public String getGiaTriTho() { return giaTriTho; }
    public String getMaVietTat() { return maVietTat; }
    public ThuocTinhDTO voiMaVietTat(String ma) { this.maVietTat = ma; return this; }
}
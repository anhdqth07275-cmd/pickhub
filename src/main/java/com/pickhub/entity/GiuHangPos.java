package com.pickhub.entity;

import jakarta.persistence.*;

/**
 * 1 dong "giu hang" cua man hinh POS (them bang sql/06_Migration_GiuTonKhoPOS_HoaDonCho.sql).
 * note code nhu nay nhe ban: ton kho (ChiTietSanPham.soLuongTon) bi tru NGAY khi thu ngan them hang vao gio POS.
 * Dong nay ghi nho gio hang (khoaGioHang = ma tab hoa don) dang giu bao nhieu cai cua bien the nao, de:
 *   - F5 / gui lai request khong tru dup (server so sanh voi so luong DA GIU roi chi tru / cong phan chenh lech),
 *   - giam / xoa dong / huy don thi hoan tra DUNG so luong da giu,
 *   - luc thanh toan KHONG tru lan thu hai (chi xoa dong giu).
 */
@Entity
@Table(name = "GiuHangPos")
public class GiuHangPos extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long maGiuHang;

    private String khoaGioHang;

    private Long maNhanVien;

    private Long maChiTietSanPham;

    private Integer soLuong;

    // ===== getter / setter viet tuong minh (khong dung Lombok) =====
    public Long getMaGiuHang() {
        return maGiuHang;
    }

    public void setMaGiuHang(Long maGiuHang) {
        this.maGiuHang = maGiuHang;
    }

    public String getKhoaGioHang() {
        return khoaGioHang;
    }

    public void setKhoaGioHang(String khoaGioHang) {
        this.khoaGioHang = khoaGioHang;
    }

    public Long getMaNhanVien() {
        return maNhanVien;
    }

    public void setMaNhanVien(Long maNhanVien) {
        this.maNhanVien = maNhanVien;
    }

    public Long getMaChiTietSanPham() {
        return maChiTietSanPham;
    }

    public void setMaChiTietSanPham(Long maChiTietSanPham) {
        this.maChiTietSanPham = maChiTietSanPham;
    }

    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }
}

package com.pickhub.service;

import com.pickhub.dto.KetQuaPhieuDTO;
import com.pickhub.dto.KhachHang360DTO;
import com.pickhub.dto.KhachThanhVienDTO;
import com.pickhub.dto.PhieuKhaDungDTO;
import com.pickhub.dto.QuyTacDiem;
import com.pickhub.dto.VoucherDoiDiemDTO;
import com.pickhub.entity.CauHinhHang;
import com.pickhub.entity.ViVoucherKhach;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Nghiep vu KHACH HANG THANH VIEN: tim / tao nhanh, phan hang, the tich diem, doi diem lay voucher, man hinh Customer 360, cau hinh. */
public interface IThanhVienService extends IBaseService {

    // ---- khach hang ----
    List<KhachThanhVienDTO> timKiem(String tuKhoa);

    KhachThanhVienDTO timTheoId(Long maKhachHang);

    KhachThanhVienDTO timTheoSoDienThoai(String soDienThoai);

    /** Tao nhanh khach tai quay (can SDT + ho ten). SDT trung thi bao loi. ngaySinh dang yyyy-MM-dd hoac de trong. */
    KhachThanhVienDTO taoNhanh(String hoTen, String soDienThoai, String ngaySinh, String gioiTinh, String ghiChu);

    /** Man hinh xem chi tiet khach (Customer 360). */
    KhachHang360DTO xemChiTiet(Long maKhachHang);

    /**
     * Customer 360 co loc thoi gian: thong ke, lich su giao dich, sao ke diem, lich su thang hang, vi voucher chi lay trong khoang [tu, den].
     * tu / den null = khong gioi han dau do. Diem kha dung va tien do len hang luon la so lieu hien tai.
     */
    KhachHang360DTO xemChiTiet(Long maKhachHang, java.time.LocalDateTime tu, java.time.LocalDateTime den);

    // ---- voucher + diem ----
    /** Voucher dang chay co dat diem doi, kem co du diem hay chua. */
    List<VoucherDoiDiemDTO> layVoucherDoiDiem(Long maKhachHang);

    /** Doi diem lay voucher (1 giao dich). Tra ve voucher da cap vao vi. */
    ViVoucherKhach doiDiemLayVoucher(Long maKhachHang, Long maPhieu);

    /** Voucher dung duoc tren POS cho khach nay: voucher thuong + voucher doi diem khach da co trong vi (khong lo voucher doi diem cua nguoi khac). */
    List<PhieuKhaDungDTO> layVoucherChoPos(Long maKhachHang, BigDecimal tamTinh);

    /** Ma cac phieu khach dang co trong vi (de pos.js danh dau 🎁). */
    Set<Long> layPhieuTrongVi(Long maKhachHang);

    /** Xem truoc ma giam gia tren hoa don cua 1 khach (kiem tra them gioi han moi nguoi + voucher doi diem phai co trong vi). */
    KetQuaPhieuDTO xemTruocVoucher(Long maKhachHang, String maGiamGia, BigDecimal tamTinh);

    // ---- cau hinh ----
    BigDecimal layGiaTriMotDiem();

    QuyTacDiem layQuyTacDiem();

    KhachThanhVienDTO layKhachVangLai();

    List<CauHinhHang> layCauHinhHang();

    /** Admin luu moc hang + ty le tich diem + gia tri 1 diem. thamSo: ten tham so -> gia tri (tu_STANDARD, ty_STANDARD, ..., giaTriDiem, diemToiThieu, tyLeToiDa). */
    void luuCauHinh(Map<String, String> thamSo);
}

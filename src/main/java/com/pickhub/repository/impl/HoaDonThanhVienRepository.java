package com.pickhub.repository.impl;

import com.pickhub.entity.CauHinhHang;
import com.pickhub.entity.ChiTietThanhToanHoaDon;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;
import com.pickhub.entity.KhachHang;
import com.pickhub.entity.LichSuDiem;
import com.pickhub.entity.LichSuHang;
import com.pickhub.entity.LichSuTrangThaiHoaDon;
import com.pickhub.entity.NhanVien;
import com.pickhub.entity.PhieuGiamGia;
import com.pickhub.entity.SuDungPhieuGiamGia;
import com.pickhub.entity.ViVoucherKhach;
import com.pickhub.repository.IHoaDonThanhVienRepository;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.ThanhVienUtil;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class HoaDonThanhVienRepository extends BaseRepository implements IHoaDonThanhVienRepository {

    @Override
    public HoaDon luuHoaDonThanhVien(HoaDon hoaDon, List<HoaDonChiTiet> danhSachDong, List<ChiTietThanhToanHoaDon> danhSachThanhToan,
                                     Long maNhanVien, String khoaGioHang, BigDecimal giaTriMotDiem) {
        Map<Long, Integer> canBan = new TreeMap<Long, Integer>();
        for (HoaDonChiTiet dong : danhSachDong) {
            Integer daCo = canBan.get(dong.getMaChiTietSanPham());
            canBan.put(dong.getMaChiTietSanPham(), (daCo == null ? 0 : daCo) + dong.getSoLuong());
        }
        boolean coKhoa = khoaGioHang != null && !khoaGioHang.isEmpty();
        int diemSuDung = hoaDon.getDiemSuDung() == null ? 0 : hoaDon.getDiemSuDung();
        Long maKhach = hoaDon.getKhachHang().getMaKhachHang();

        Session session = moSession();
        Transaction giaoDich = null;
        try {
            giaoDich = session.beginTransaction();       // ===== BAT DAU 1 TRANSACTION DUY NHAT =====
            LocalDateTime bayGio = LocalDateTime.now();

            // ---- 1. doi chieu ton kho voi phan gio dang giu (giong luong POS cu, khong tru ton lan hai) ----
            ThaoTacTonKho.doiChieuTon(session, maNhanVien, coKhoa ? khoaGioHang : null, canBan, bayGio);

            // ---- 2. KHOA dong khach (UPDLOCK): moi thao tac diem / hang cua khach nay phai xep hang, khong the am diem hay lech hang ----
            KhachHang khach = session.get(KhachHang.class, maKhach, LockMode.PESSIMISTIC_WRITE);
            if (khach == null) {
                throw new NghiepVuException("Không tìm thấy khách hàng");
            }
            boolean vangLai = ThanhVienUtil.laVangLai(khach);
            int diemCo = khach.getDiemHienTai() == null ? 0 : khach.getDiemHienTai();
            if (diemSuDung > diemCo) {
                throw new NghiepVuException("Khách chỉ còn " + diemCo + " điểm, không đủ để dùng " + diemSuDung + " điểm");
            }

            // ---- 3. voucher: ghi nhan luot dung ----
            PhieuGiamGia phieu = null;
            ViVoucherKhach viDung = null;
            if (hoaDon.getPhieuGiamGia() != null) {
                phieu = session.get(PhieuGiamGia.class, hoaDon.getPhieuGiamGia().getMaPhieuGiamGia());
                if (phieu.getDiemCanDoi() != null && phieu.getDiemCanDoi() > 0) {
                    // voucher doi bang diem: bat buoc khach co voucher nay trong vi, dung 1 cai
                    List<ViVoucherKhach> trongVi = session.createQuery("from ViVoucherKhach v where v.maKhachHang = :kh and v.phieuGiamGia.maPhieuGiamGia = :p "
                            + "and v.trangThai = 'CHUA_DUNG' order by v.maViVoucher", ViVoucherKhach.class)
                            .setParameter("kh", maKhach).setParameter("p", phieu.getMaPhieuGiamGia()).setMaxResults(1).list();
                    if (trongVi.isEmpty()) {
                        throw new NghiepVuException("Voucher " + phieu.getMaGiamGia() + " chỉ dùng được sau khi khách đổi bằng điểm");
                    }
                    viDung = trongVi.get(0);
                } else {
                    // voucher thuong: ep gioi han MOI NGUOI (dem trong transaction, da khoa khach nen khong bi dung 2 may cung luc)
                    Long daDung = session.createQuery("select count(s) from SuDungPhieuGiamGia s where s.phieuGiamGia.maPhieuGiamGia = :p "
                            + "and s.khachHang.maKhachHang = :kh and s.trangThai = 'DA_SU_DUNG'", Long.class)
                            .setParameter("p", phieu.getMaPhieuGiamGia()).setParameter("kh", maKhach).uniqueResult();
                    if (!vangLai && phieu.getGioiHanMoiNguoi() != null && daDung != null && daDung >= phieu.getGioiHanMoiNguoi()) {
                        throw new NghiepVuException("Khách đã dùng mã " + phieu.getMaGiamGia() + " tối đa " + phieu.getGioiHanMoiNguoi() + " lần");
                    }
                }
                // tang tong luot dung (UPDATE co dieu kien: chong vuot gioi han khi nhieu may thanh toan cung luc)
                int soDong = session.createQuery("update PhieuGiamGia p set p.soLanDaSuDung = p.soLanDaSuDung + 1, p.ngayCapNhat = :now "
                        + "where p.maPhieuGiamGia = :id and (p.gioiHanSuDung is null or p.soLanDaSuDung < p.gioiHanSuDung)")
                        .setParameter("now", bayGio).setParameter("id", phieu.getMaPhieuGiamGia()).executeUpdate();
                if (soDong == 0) {
                    throw new NghiepVuException("Mã giảm giá " + phieu.getMaGiamGia() + " đã hết lượt sử dụng");
                }
            }

            // ---- 4. TINH DOANH THU + HANG + DIEM MOI (theo dung thu tu de bai) ----
            BigDecimal soTienThucTra = hoaDon.getTongTien();                                  // final_amount = tamTinh - voucher - tien tu diem
            BigDecimal tongChiTieuCu = khach.getTongChiTieu() == null ? BigDecimal.ZERO : khach.getTongChiTieu();
            BigDecimal tongChiTieuMoi = vangLai ? tongChiTieuCu : tongChiTieuCu.add(soTienThucTra);   // khach vang lai khong cong don                      // cong final_amount vao total_spent
            List<CauHinhHang> cauHinh = session.createQuery("from CauHinhHang c order by c.tongChiTieuTu", CauHinhHang.class).list();
            String hangCu = khach.getHangThanhVien() == null ? ThanhVienUtil.STANDARD : khach.getHangThanhVien();
            String hangMoi = ThanhVienUtil.hangTheoChiTieu(tongChiTieuMoi, cauHinh);          // xet nang hang NGAY sau khi cong doanh thu

            // note code nhu nay nhe ban: ban tai quay khong hoan / huy nen total_spent chi tang => chi xet NANG hang, khong bao gio ha hang
            if (vangLai || thuTuHang(cauHinh, hangMoi) < thuTuHang(cauHinh, hangCu)) {
                hangMoi = hangCu;
            }

            // note code nhu nay nhe ban: diem moi chi tinh tren SO TIEN THUC TRA (khong tinh phan duoc giam boi voucher / diem cu), nhan % cua hang MOI (sau khi len hang)
            //   diem = thucTra x ty le % / giaTriMotDiem   (vd 5.000.000 x 2% = 100.000d -> 100 diem khi 1 diem = 1.000d). Lam tron xuong.
            CauHinhHang cauHinhHang = ThanhVienUtil.timCauHinh(cauHinh, hangMoi);
            BigDecimal tyLe = cauHinhHang == null ? BigDecimal.ONE : cauHinhHang.getTyLeTichDiem();
            int diemCong = vangLai ? 0 : ThanhVienUtil.diemTich(soTienThucTra, tyLe, giaTriMotDiem);     // luon lam tron xuong

            // ---- 5. them hoa don ----
            hoaDon.setKhachHang(khach);
            NhanVien nhanVien = session.get(NhanVien.class, maNhanVien);
            hoaDon.setNhanVienXacNhan(nhanVien);
            hoaDon.setPhieuGiamGia(phieu);
            hoaDon.setDiemCong(diemCong);
            hoaDon.setHangLucMua(vangLai ? null : hangMoi);
            session.persist(hoaDon);

            // ---- 6. dong chi tiet (sap theo ma mat hang cho on dinh) ----
            List<HoaDonChiTiet> dongDaSapXep = new ArrayList<HoaDonChiTiet>(danhSachDong);
            Collections.sort(dongDaSapXep, new Comparator<HoaDonChiTiet>() {
                @Override
                public int compare(HoaDonChiTiet a, HoaDonChiTiet b) {
                    return a.getMaChiTietSanPham().compareTo(b.getMaChiTietSanPham());
                }
            });
            for (HoaDonChiTiet dong : dongDaSapXep) {
                dong.setMaHoaDon(hoaDon.getMaHoaDon());
                session.persist(dong);
            }

            // ---- 7. cac khoan thanh toan chia doi ----
            for (ChiTietThanhToanHoaDon khoan : danhSachThanhToan) {
                khoan.setMaHoaDon(hoaDon.getMaHoaDon());
                session.persist(khoan);
            }

            // ---- 8. lich su trang thai ----
            LichSuTrangThaiHoaDon lichSuHoaDon = new LichSuTrangThaiHoaDon();
            lichSuHoaDon.setMaHoaDon(hoaDon.getMaHoaDon());
            lichSuHoaDon.setTuTrangThai(null);
            lichSuHoaDon.setDenTrangThai("HOAN_THANH");
            lichSuHoaDon.setGhiChu("Bán tại quầy (thành viên)");
            lichSuHoaDon.setNguoiThayDoi(nhanVien);
            lichSuHoaDon.setNgayThayDoi(bayGio);
            session.persist(lichSuHoaDon);

            // ---- 9. ghi nhan luot dung voucher + danh dau voucher trong vi da dung ----
            if (phieu != null) {
                SuDungPhieuGiamGia suDung = new SuDungPhieuGiamGia();
                suDung.setPhieuGiamGia(phieu);
                suDung.setKhachHang(khach);
                suDung.setMaHoaDon(hoaDon.getMaHoaDon());
                suDung.setSoTienGiam(hoaDon.getTienGiamVoucher());
                suDung.setNgaySuDung(bayGio);
                suDung.setTrangThai("DA_SU_DUNG");
                session.persist(suDung);
                if (viDung != null) {
                    viDung.setTrangThai("DA_DUNG");
                    viDung.setNgaySuDung(bayGio);
                    viDung.setMaHoaDon(hoaDon.getMaHoaDon());
                }
            }

            // ---- 10. cap nhat khach: tru diem da dung, cong diem moi, tong chi tieu, hang ----
            int diemSauTru = diemCo - diemSuDung;
            int diemSauCong = diemSauTru + diemCong;
            if (diemSuDung > 0) {
                themLichSuDiem(session, maKhach, ThanhVienUtil.POINT_REDEEM_ORDER, -diemSuDung, diemSauTru, hoaDon.getMaHoaDon(), null,
                        "Dùng " + diemSuDung + " điểm trừ tiền đơn " + hoaDon.getMaTraCuu(), bayGio);
            }
            if (diemCong > 0) {
                themLichSuDiem(session, maKhach, ThanhVienUtil.POINT_EARN, diemCong, diemSauCong, hoaDon.getMaHoaDon(), null,
                        "Tích điểm đơn " + hoaDon.getMaTraCuu() + " (" + tyLe.stripTrailingZeros().toPlainString() + "% trên số tiền thực trả)", bayGio);
            }
            if (!hangMoi.equals(hangCu)) {
                LichSuHang lichSuHang = new LichSuHang();
                lichSuHang.setMaKhachHang(maKhach);
                lichSuHang.setTuHang(hangCu);
                lichSuHang.setDenHang(hangMoi);
                lichSuHang.setTongChiTieuLucDo(tongChiTieuMoi);
                lichSuHang.setMaHoaDon(hoaDon.getMaHoaDon());
                lichSuHang.setNgayTao(bayGio);
                session.persist(lichSuHang);
            }
            if (!vangLai) {
                khach.setDiemHienTai(diemSauCong);
                khach.setTongChiTieu(tongChiTieuMoi);
                khach.setHangThanhVien(hangMoi);
            }

            // ---- 11. xoa dong giu ton cua gio nay (ton da tru dung roi nen KHONG hoan ton) ----
            if (coKhoa) {
                ThaoTacTonKho.xoaGiu(session, khoaGioHang);
            }

            giaoDich.commit();           // ===== COMMIT: tat ca cung thanh cong =====
            return hoaDon;
        } catch (RuntimeException loi) {
            hoanTac(giaoDich);           // bat ky loi nao -> rollback het
            throw loi;
        } finally {
            session.close();
        }
    }

    private void themLichSuDiem(Session session, Long maKhach, String loai, int soDiem, int diemSau, Long maHoaDon, Long maPhieu, String ghiChu, LocalDateTime bayGio) {
        LichSuDiem ls = new LichSuDiem();
        ls.setMaKhachHang(maKhach);
        ls.setLoai(loai);
        ls.setSoDiem(soDiem);
        ls.setDiemSauGiaoDich(diemSau);
        ls.setMaHoaDon(maHoaDon);
        ls.setMaPhieuGiamGia(maPhieu);
        ls.setGhiChu(ghiChu.length() > 255 ? ghiChu.substring(0, 255) : ghiChu);
        ls.setNgayTao(bayGio);
        session.persist(ls);
    }

    /** Thu tu hang (0 = thap nhat) theo danh sach cau hinh da sap tang dan. */
    private int thuTuHang(List<CauHinhHang> cauHinh, String hang) {
        for (int i = 0; i < cauHinh.size(); i++) {
            if (cauHinh.get(i).getHang().equals(hang)) {
                return i;
            }
        }
        return 0;
    }
}

package com.pickhub.service.impl;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.DongHoaDonChoDTO;
import com.pickhub.dto.HoaDonChoDTO;
import com.pickhub.dto.HoaDonChoMoLaiDTO;
import com.pickhub.dto.KetQuaGiaDTO;
import com.pickhub.dto.KetQuaPhieuDTO;
import com.pickhub.entity.ChiTietSanPham;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;
import com.pickhub.entity.KhachHang;
import com.pickhub.repository.IChiTietSanPhamRepository;
import com.pickhub.repository.IGiuTonKhoRepository;
import com.pickhub.repository.IHoaDonChoRepository;
import com.pickhub.repository.IKhachHangRepository;
import com.pickhub.repository.impl.ChiTietSanPhamRepository;
import com.pickhub.repository.impl.GiuTonKhoRepository;
import com.pickhub.repository.impl.HoaDonChoRepository;
import com.pickhub.repository.impl.KhachHangRepository;
import com.pickhub.service.IGiuTonKhoService;
import com.pickhub.service.IHoaDonChoService;
import com.pickhub.service.IKhuyenMaiService;
import com.pickhub.service.IPhieuGiamGiaService;
import com.pickhub.util.DinhDangUtil;
import com.pickhub.util.MoTaBienTheUtil;
import com.pickhub.util.NghiepVuException;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HoaDonChoServiceImpl extends BaseServiceImpl implements IHoaDonChoService {

    private static final int SO_LUONG_TOI_DA_MOI_DONG = 999;
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private final IHoaDonChoRepository hoaDonChoRepository = new HoaDonChoRepository();
    private final IGiuTonKhoRepository giuTonKhoRepository = new GiuTonKhoRepository();
    private final IChiTietSanPhamRepository chiTietSanPhamRepository = new ChiTietSanPhamRepository();
    private final IKhachHangRepository khachHangRepository = new KhachHangRepository();
    private final IKhuyenMaiService khuyenMaiService = new KhuyenMaiServiceImpl();
    private final IPhieuGiamGiaService phieuGiamGiaService = new PhieuGiamGiaServiceImpl();
    private final IGiuTonKhoService giuTonKhoService = new GiuTonKhoServiceImpl();

    @Override
    public HoaDon luuHoaDonCho(Long maNhanVien, String khoaGioHang, List<DongBanDTO> dong, String maGiamGia,
                               String tenKhach, String soDienThoaiKhach, String ghiChu) {
        // ---- 1. kiem tra dau vao ----
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        if (!giuTonKhoService.khoaHopLe(khoaGioHang)) {
            throw new NghiepVuException("Mã giỏ hàng không hợp lệ, vui lòng tải lại trang");
        }
        if (dong == null || dong.isEmpty()) {
            throw new NghiepVuException("Hóa đơn chưa có mặt hàng nào để lưu chờ");
        }
        String ten = tenKhach == null ? "" : tenKhach.trim();
        String sdt = soDienThoaiKhach == null ? "" : soDienThoaiKhach.trim();
        String ghiChuSach = ghiChu == null ? "" : ghiChu.trim();
        if (ten.length() > 100) {
            throw new NghiepVuException("Tên khách tối đa 100 ký tự");
        }
        if (!sdt.isEmpty() && !sdt.matches("^0\\d{9,10}$")) {
            throw new NghiepVuException("Số điện thoại khách phải bắt đầu bằng 0 và gồm 10 - 11 chữ số");
        }
        if (ghiChuSach.length() > 500) {
            throw new NghiepVuException("Ghi chú tối đa 500 ký tự");
        }

        // ---- 2. gop cac dong trung mat hang ----
        Map<Long, Integer> soLuongTheoMatHang = new LinkedHashMap<Long, Integer>();
        for (DongBanDTO d : dong) {
            if (d.getMaChiTietSanPham() == null || d.getSoLuong() <= 0) {
                throw new NghiepVuException("Số lượng mỗi mặt hàng phải lớn hơn 0");
            }
            Integer daCo = soLuongTheoMatHang.get(d.getMaChiTietSanPham());
            int tong = (daCo == null ? 0 : daCo) + d.getSoLuong();
            if (tong > SO_LUONG_TOI_DA_MOI_DONG) {
                throw new NghiepVuException("Mỗi mặt hàng tối đa " + SO_LUONG_TOI_DA_MOI_DONG + " cái trên một hóa đơn");
            }
            soLuongTheoMatHang.put(d.getMaChiTietSanPham(), tong);
        }

        // ---- 3. nap mat hang that, kiem tra, tinh gia tu database ----
        List<Long> danhSachMa = new ArrayList<Long>(soLuongTheoMatHang.keySet());
        List<ChiTietSanPham> matHangThat = chiTietSanPhamRepository.timTheoDanhSachId(danhSachMa);
        if (matHangThat.size() != danhSachMa.size()) {
            throw new NghiepVuException("Có mặt hàng không còn tồn tại trong hệ thống, vui lòng tải lại trang");
        }
        Map<Long, KetQuaGiaDTO> bangGia = khuyenMaiService.tinhGiaNhieuMatHang(matHangThat);
        Map<Long, Integer> dangGiu = giuTonKhoRepository.layGiuTheoKhoa(khoaGioHang);

        List<HoaDonChiTiet> dongHoaDon = new ArrayList<HoaDonChiTiet>();
        BigDecimal tamTinh = BigDecimal.ZERO;
        for (ChiTietSanPham matHang : matHangThat) {
            int soLuong = soLuongTheoMatHang.get(matHang.getMaChiTietSanPham());
            String tenMatHang = matHang.getSanPham().getTenSanPham();
            if ("NGUNG_BAN".equals(matHang.getTrangThai())) {
                throw new NghiepVuException("\"" + tenMatHang + "\" (" + matHang.getMaHang() + ") hiện không bán");
            }
            // note code nhu nay nhe ban: ton trong database DA tru phan gio nay dang giu, nen hang kha dung cho gio nay = ton + phan dang giu
            Integer giu = dangGiu.get(matHang.getMaChiTietSanPham());
            int khaDung = (matHang.getSoLuongTon() == null ? 0 : matHang.getSoLuongTon()) + (giu == null ? 0 : giu);
            if (khaDung < soLuong) {
                throw new NghiepVuException("\"" + tenMatHang + "\" (" + matHang.getMaHang() + ") chỉ còn " + khaDung + " cái");
            }
            KetQuaGiaDTO gia = bangGia.get(matHang.getMaChiTietSanPham());

            HoaDonChiTiet dongMoi = new HoaDonChiTiet();
            dongMoi.setMaChiTietSanPham(matHang.getMaChiTietSanPham());
            dongMoi.setMaChiTietChuongTrinhKhuyenMai(gia.getMaChiTietChuongTrinhKhuyenMai());
            dongMoi.setTenSanPham(tenMatHang);
            dongMoi.setMaHang(matHang.getMaHang());
            String moTa = MoTaBienTheUtil.moTa(matHang);
            dongMoi.setMoTaChiTiet(moTa.length() > 300 ? moTa.substring(0, 300) : moTa);
            dongMoi.setDonGiaGoc(gia.getGiaGoc());
            dongMoi.setDonGia(gia.getGiaBan());
            dongMoi.setSoLuong(soLuong);
            dongHoaDon.add(dongMoi);
            tamTinh = tamTinh.add(gia.getGiaBan().multiply(BigDecimal.valueOf(soLuong)));
        }

        // ---- 4. ma giam gia (neu co): khong hop le thi bao de thu ngan bo ma, khong am tham mat giam gia ----
        BigDecimal soTienGiam = BigDecimal.ZERO;
        HoaDon hoaDon = new HoaDon();
        if (maGiamGia != null && !maGiamGia.trim().isEmpty()) {
            KetQuaPhieuDTO ketQuaPhieu = phieuGiamGiaService.tinhGiam(maGiamGia, tamTinh);
            soTienGiam = ketQuaPhieu.getSoTienGiam();
            hoaDon.setPhieuGiamGia(ketQuaPhieu.getPhieu());
        }

        // ---- 5. dung hoa don CHO (khach le tai quay). Chua thanh toan nen KHONG co hinh thuc / tien khach dua / ngay xac nhan ----
        KhachHang khachLe = khachHangRepository.timTheoEmail(BanHangTaiQuayServiceImpl.EMAIL_KHACH_LE);
        if (khachLe == null) {
            throw new NghiepVuException("Chưa có tài khoản \"Khách lẻ\" - hãy chạy file sql/02_Migration_POS.sql");
        }
        LocalDateTime bayGio = LocalDateTime.now();
        hoaDon.setKhachHang(khachLe);
        hoaDon.setMaTraCuu(taoMaHoaDon(bayGio));
        hoaDon.setTenNguoiNhan(ten.isEmpty() ? "Khách lẻ" : ten);
        hoaDon.setSoDienThoaiNguoiNhan(sdt.isEmpty() ? "0000000000" : sdt);
        hoaDon.setTinhThanhGiao("Tại quầy");
        hoaDon.setQuanHuyenGiao("Tại quầy");
        hoaDon.setPhuongXaGiao("Tại quầy");
        hoaDon.setSoNhaDuongGiao("Mua trực tiếp tại quầy");
        hoaDon.setTamTinh(tamTinh);
        hoaDon.setSoTienGiam(soTienGiam);
        hoaDon.setTongTien(tamTinh.subtract(soTienGiam));
        hoaDon.setTrangThai("CHO_THANH_TOAN");
        hoaDon.setGhiChu(ghiChuSach.isEmpty() ? null : ghiChuSach);
        hoaDon.setNgayDatHang(bayGio);
        hoaDon.setKenhBan("TAI_QUAY");

        // ---- 6. luu trong 1 giao dich: doi chieu giu + hoa don + dong + bo dong giu (ton van giu nguyen) ----
        return hoaDonChoRepository.luuHoaDonCho(hoaDon, dongHoaDon, maNhanVien, khoaGioHang);
    }

    @Override
    public List<HoaDonChoDTO> layDanhSach(Long maNhanVien, boolean laQuanLy) {
        List<HoaDon> ds = hoaDonChoRepository.timHoaDonCho(laQuanLy ? null : maNhanVien);
        List<Long> danhSachMa = new ArrayList<Long>();
        for (HoaDon h : ds) {
            danhSachMa.add(h.getMaHoaDon());
        }
        Map<Long, long[]> thongKe = hoaDonChoRepository.thongKeDong(danhSachMa);

        List<HoaDonChoDTO> ketQua = new ArrayList<HoaDonChoDTO>();
        for (HoaDon h : ds) {
            HoaDonChoDTO dto = new HoaDonChoDTO();
            dto.setMaHoaDon(h.getMaHoaDon());
            dto.setMaTraCuu(h.getMaTraCuu());
            dto.setThoiGian(DinhDangUtil.ngayGio(h.getNgayDatHang()));
            dto.setNhanVien(h.getNhanVienXacNhan() == null ? "" : h.getNhanVienXacNhan().getHoTen());
            dto.setTenKhach("Khách lẻ".equals(h.getTenNguoiNhan()) || h.getTenNguoiNhan() == null ? "" : h.getTenNguoiNhan());
            dto.setSoDienThoai("0000000000".equals(h.getSoDienThoaiNguoiNhan()) || h.getSoDienThoaiNguoiNhan() == null ? "" : h.getSoDienThoaiNguoiNhan());
            dto.setGhiChu(h.getGhiChu() == null ? "" : h.getGhiChu());
            long[] tk = thongKe.get(h.getMaHoaDon());
            dto.setSoMatHang(tk == null ? 0 : tk[0]);
            dto.setTongSoLuong(tk == null ? 0 : tk[1]);
            dto.setTongTien(h.getTongTien());
            ketQua.add(dto);
        }
        return ketQua;
    }

    @Override
    public HoaDonChoMoLaiDTO moLai(Long maNhanVien, boolean laQuanLy, Long maHoaDon, String khoaMoi) {
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        if (!giuTonKhoService.khoaHopLe(khoaMoi)) {
            throw new NghiepVuException("Mã giỏ hàng không hợp lệ, vui lòng tải lại trang");
        }
        HoaDonChoMoLaiDTO ketQua = hoaDonChoRepository.moLaiHoaDonCho(maNhanVien, laQuanLy, maHoaDon, khoaMoi);

        // bo sung ten / gia / ton HIEN TAI de dong len gio POS
        List<Long> danhSachMa = new ArrayList<Long>();
        for (DongBanDTO d : ketQua.getDong()) {
            danhSachMa.add(d.getMaChiTietSanPham());
        }
        List<ChiTietSanPham> matHang = chiTietSanPhamRepository.timTheoDanhSachId(danhSachMa);
        Map<Long, ChiTietSanPham> theoMa = new HashMap<Long, ChiTietSanPham>();
        for (ChiTietSanPham m : matHang) {
            theoMa.put(m.getMaChiTietSanPham(), m);
        }
        Map<Long, KetQuaGiaDTO> bangGia = khuyenMaiService.tinhGiaNhieuMatHang(matHang);
        List<DongHoaDonChoDTO> chiTiet = new ArrayList<DongHoaDonChoDTO>();
        for (DongBanDTO d : ketQua.getDong()) {
            ChiTietSanPham m = theoMa.get(d.getMaChiTietSanPham());
            if (m == null) {
                continue;
            }
            KetQuaGiaDTO gia = bangGia.get(m.getMaChiTietSanPham());
            chiTiet.add(new DongHoaDonChoDTO(m.getMaChiTietSanPham(), m.getMaHang(), m.getSanPham().getTenSanPham(), MoTaBienTheUtil.moTa(m),
                    gia.getGiaBan(), gia.getGiaGoc(), m.getSoLuongTon() == null ? 0 : m.getSoLuongTon(), d.getSoLuong()));
        }
        ketQua.setChiTiet(chiTiet);
        return ketQua;
    }

    @Override
    public void xoa(Long maNhanVien, boolean laQuanLy, Long maHoaDon) {
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        hoaDonChoRepository.xoaHoaDonCho(maNhanVien, laQuanLy, maHoaDon);
    }

    /** Ma hoa don dang HDyyMMddHHmmss + 2 so ngau nhien (cung dinh dang hoa don thuong, toi da 20 ky tu theo cot maTraCuu). */
    private String taoMaHoaDon(LocalDateTime bayGio) {
        return "HD" + bayGio.format(DateTimeFormatter.ofPattern("yyMMddHHmmss")) + String.format("%02d", NGAU_NHIEN.nextInt(100));
    }
}

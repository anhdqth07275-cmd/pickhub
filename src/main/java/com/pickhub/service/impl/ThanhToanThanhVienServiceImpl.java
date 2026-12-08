package com.pickhub.service.impl;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.KetQuaGiaDTO;
import com.pickhub.dto.KetQuaPhieuDTO;
import com.pickhub.dto.KhoanThanhToanDTO;
import com.pickhub.dto.QuyTacDiem;
import com.pickhub.entity.ChiTietSanPham;
import com.pickhub.entity.ChiTietThanhToanHoaDon;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;
import com.pickhub.entity.KhachHang;
import com.pickhub.repository.IChiTietSanPhamRepository;
import com.pickhub.repository.IGiuTonKhoRepository;
import com.pickhub.repository.IHoaDonThanhVienRepository;
import com.pickhub.repository.IThanhVienRepository;
import com.pickhub.repository.impl.ChiTietSanPhamRepository;
import com.pickhub.repository.impl.GiuTonKhoRepository;
import com.pickhub.repository.impl.HoaDonThanhVienRepository;
import com.pickhub.repository.impl.ThanhVienRepository;
import com.pickhub.service.ICaBanHangService;                      // === CA BAN HANG === (1) import moi
import com.pickhub.service.IKhuyenMaiService;
import com.pickhub.service.IPhieuGiamGiaService;
import com.pickhub.service.IThanhToanThanhVienService;
import com.pickhub.util.MoTaBienTheUtil;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.ThanhToanUtil;
import com.pickhub.util.ThanhVienUtil;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ThanhToanThanhVienServiceImpl extends BaseServiceImpl implements IThanhToanThanhVienService {

    private static final int SO_LUONG_TOI_DA_MOI_DONG = 999;
    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private final IChiTietSanPhamRepository chiTietSanPhamRepository = new ChiTietSanPhamRepository();
    private final IThanhVienRepository thanhVienRepository = new ThanhVienRepository();
    private final IHoaDonThanhVienRepository hoaDonThanhVienRepository = new HoaDonThanhVienRepository();
    private final IGiuTonKhoRepository giuTonKhoRepository = new GiuTonKhoRepository();
    private final IKhuyenMaiService khuyenMaiService = new KhuyenMaiServiceImpl();
    private final IPhieuGiamGiaService phieuGiamGiaService = new PhieuGiamGiaServiceImpl();
    private final ICaBanHangService caBanHangService = new CaBanHangServiceImpl();

    @Override
    public HoaDon thanhToan(Long maNhanVien, Long maKhachHang, String khoaGioHang, List<DongBanDTO> danhSachDong, String maGiamGia, int diemSuDung,
                            List<KhoanThanhToanDTO> cacKhoanThanhToan, String ghiChu) {

        // ---- 1. kiem tra dau vao ----
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        // === CA BAN HANG === (2) note code nhu nay nhe ban: CHUA MO CA THI KHONG DUOC THANH TOAN; lay ma ca de gan vao hoa don
        Long maCaBanHang = caBanHangService.layMaCaDeBan(maNhanVien);
        // note code nhu nay nhe ban: BAT BUOC co khach hang truoc khi thanh toan (de bai: phai tim / tao khach truoc khi len don)
        if (maKhachHang == null) {
            throw new NghiepVuException("Chưa chọn khách hàng cho hóa đơn này");
        }
        KhachHang khach = thanhVienRepository.timTheoId(maKhachHang);
        if (khach == null) {
            throw new NghiepVuException("Không tìm thấy khách hàng, vui lòng chọn lại");
        }
        if (danhSachDong == null || danhSachDong.isEmpty()) {
            throw new NghiepVuException("Hóa đơn chưa có mặt hàng nào");
        }
        if (diemSuDung < 0) {
            throw new NghiepVuException("Số điểm dùng không hợp lệ");
        }
        String ghiChuSach = ghiChu == null ? "" : ghiChu.trim();
        if (ghiChuSach.length() > 500) {
            throw new NghiepVuException("Ghi chú tối đa 500 ký tự");
        }
        String khoa = khoaGioHang == null ? "" : khoaGioHang.trim();
        if (!khoa.isEmpty() && !khoa.matches("^[A-Za-z0-9_-]{8,40}$")) {
            throw new NghiepVuException("Mã giỏ hàng không hợp lệ, vui lòng tải lại trang");
        }

        // ---- 2. gop dong trung mat hang ----
        Map<Long, Integer> soLuongTheoMatHang = new LinkedHashMap<Long, Integer>();
        for (DongBanDTO dong : danhSachDong) {
            if (dong.getMaChiTietSanPham() == null || dong.getSoLuong() <= 0) {
                throw new NghiepVuException("Số lượng mỗi mặt hàng phải lớn hơn 0");
            }
            Integer daCo = soLuongTheoMatHang.get(dong.getMaChiTietSanPham());
            int tong = (daCo == null ? 0 : daCo) + dong.getSoLuong();
            if (tong > SO_LUONG_TOI_DA_MOI_DONG) {
                throw new NghiepVuException("Mỗi mặt hàng tối đa " + SO_LUONG_TOI_DA_MOI_DONG + " cái trên một hóa đơn");
            }
            soLuongTheoMatHang.put(dong.getMaChiTietSanPham(), tong);
        }

        // ---- 3. nap mat hang that, kiem tra ton, tinh gia (giong luong POS cu) ----
        List<Long> danhSachMa = new ArrayList<Long>(soLuongTheoMatHang.keySet());
        List<ChiTietSanPham> matHangThat = chiTietSanPhamRepository.timTheoDanhSachId(danhSachMa);
        if (matHangThat.size() != danhSachMa.size()) {
            throw new NghiepVuException("Có mặt hàng không còn tồn tại trong hệ thống, vui lòng tải lại trang");
        }
        Map<Long, KetQuaGiaDTO> bangGia = khuyenMaiService.tinhGiaNhieuMatHang(matHangThat);
        Map<Long, Integer> dangGiu = khoa.isEmpty() ? new HashMap<Long, Integer>() : giuTonKhoRepository.layGiuTheoKhoa(khoa);
        List<HoaDonChiTiet> dongHoaDon = new ArrayList<HoaDonChiTiet>();
        BigDecimal tamTinh = BigDecimal.ZERO;                                       // subtotal
        for (ChiTietSanPham matHang : matHangThat) {
            int soLuong = soLuongTheoMatHang.get(matHang.getMaChiTietSanPham());
            String tenMatHang = matHang.getSanPham().getTenSanPham();
            if ("NGUNG_BAN".equals(matHang.getTrangThai())) {
                throw new NghiepVuException("\"" + tenMatHang + "\" (" + matHang.getMaHang() + ") hiện không bán");
            }
            Integer giu = dangGiu.get(matHang.getMaChiTietSanPham());
            int khaDung = (matHang.getSoLuongTon() == null ? 0 : matHang.getSoLuongTon()) + (giu == null ? 0 : giu);
            if (khaDung < soLuong) {
                throw new NghiepVuException("\"" + tenMatHang + "\" (" + matHang.getMaHang() + ") chỉ còn " + khaDung + " cái");
            }
            KetQuaGiaDTO gia = bangGia.get(matHang.getMaChiTietSanPham());
            HoaDonChiTiet dong = new HoaDonChiTiet();
            dong.setMaChiTietSanPham(matHang.getMaChiTietSanPham());
            dong.setMaChiTietChuongTrinhKhuyenMai(gia.getMaChiTietChuongTrinhKhuyenMai());
            dong.setTenSanPham(tenMatHang);
            dong.setMaHang(matHang.getMaHang());
            String moTa = MoTaBienTheUtil.moTa(matHang);
            dong.setMoTaChiTiet(moTa.length() > 300 ? moTa.substring(0, 300) : moTa);
            dong.setDonGiaGoc(gia.getGiaGoc());
            dong.setDonGia(gia.getGiaBan());
            dong.setSoLuong(soLuong);
            dongHoaDon.add(dong);
            tamTinh = tamTinh.add(gia.getGiaBan().multiply(BigDecimal.valueOf(soLuong)));
        }

        // ---- 4. BUOC 1 cua cong thuc: tru giam gia tu Voucher -> voucher_discount ----
        BigDecimal tienGiamVoucher = BigDecimal.ZERO;
        HoaDon hoaDon = new HoaDon();
        if (maGiamGia != null && !maGiamGia.trim().isEmpty()) {
            KetQuaPhieuDTO ketQuaPhieu = phieuGiamGiaService.tinhGiam(maGiamGia, tamTinh);
            // voucher doi bang diem phai co trong vi cua khach; voucher thuong phai con luot moi nguoi (repository kiem tra lai lan nua trong transaction)
            ThanhVienServiceImpl.kiemTraVoucherChoKhach(maKhachHang, ketQuaPhieu.getPhieu(), thanhVienRepository);
            tienGiamVoucher = ketQuaPhieu.getSoTienGiam();
            hoaDon.setPhieuGiamGia(ketQuaPhieu.getPhieu());
        }

        // ---- 5. BUOC 2: tru tien quy doi tu diem -> points_discount = so diem dung x gia tri 1 diem (mac dinh 1.000d) ----
        QuyTacDiem quyTac = thanhVienRepository.layQuyTacDiem();
        BigDecimal giaTriMotDiem = quyTac.getGiaTriDiem();
        int diemCo = khach.getDiemHienTai() == null ? 0 : khach.getDiemHienTai();
        if (diemSuDung > 0) {
            if (ThanhVienUtil.laVangLai(khach)) {
                throw new NghiepVuException("Khách vãng lai không được dùng điểm");
            }
            if (diemCo < quyTac.getDiemToiThieu()) {
                throw new NghiepVuException("Khách có " + diemCo + " điểm, cần tối thiểu " + quyTac.getDiemToiThieu() + " điểm mới được dùng");
            }
            if (diemSuDung < quyTac.getDiemToiThieu()) {
                throw new NghiepVuException("Mỗi lần phải dùng ít nhất " + quyTac.getDiemToiThieu() + " điểm");
            }
            int toiDa = ThanhVienUtil.diemToiDa(tamTinh, tamTinh.subtract(tienGiamVoucher), diemCo, quyTac);
            if (diemSuDung > toiDa) {
                throw new NghiepVuException("Hóa đơn này chỉ được dùng tối đa " + toiDa + " điểm (trần " + quyTac.getTyLeToiDa() + "% tiền hàng)");
            }
        }
        BigDecimal tienGiamDiem = giaTriMotDiem.multiply(BigDecimal.valueOf(diemSuDung));

        // ---- 6. BUOC 3: final_amount = max(0, subtotal - voucher_discount - points_discount) ----
        BigDecimal tongGiam = tienGiamVoucher.add(tienGiamDiem);
        BigDecimal soTienThucTra = tamTinh.subtract(tongGiam).max(BigDecimal.ZERO);

        // ---- 7. thanh toan chia doi tren so tien THUC TRA (final_amount) ----
        BigDecimal tienThua = ThanhToanUtil.kiemTraVaChiaTien(soTienThucTra, cacKhoanThanhToan);
        BigDecimal khachDua = BigDecimal.ZERO;
        List<ChiTietThanhToanHoaDon> dongThanhToan = new ArrayList<ChiTietThanhToanHoaDon>();
        if (cacKhoanThanhToan != null) {
            for (KhoanThanhToanDTO khoan : cacKhoanThanhToan) {
                khachDua = khachDua.add(khoan.getSoTienKhachDua());
                ChiTietThanhToanHoaDon dongTT = new ChiTietThanhToanHoaDon();
                dongTT.setPhuongThuc(khoan.getPhuongThuc());
                dongTT.setSoTien(khoan.getSoTienTinhVaoHoaDon());
                dongTT.setTienKhachDua(ThanhToanUtil.TIEN_MAT.equals(khoan.getPhuongThuc()) ? khoan.getSoTienKhachDua() : null);
                String thamChieu = khoan.getThamChieu() == null ? "" : khoan.getThamChieu().trim();
                dongTT.setMaThamChieu(thamChieu.isEmpty() ? null : thamChieu);
                dongThanhToan.add(dongTT);
            }
        }

        // ---- 8. dung hoa don (gan THANG khach da chon, khong con dung khach le) ----
        LocalDateTime bayGio = LocalDateTime.now();
        hoaDon.setKhachHang(khach);
        hoaDon.setMaTraCuu(taoMaHoaDon(bayGio));
        hoaDon.setTenNguoiNhan(khach.getHoTen());
        hoaDon.setSoDienThoaiNguoiNhan(khach.getSoDienThoai());
        hoaDon.setTinhThanhGiao("Tại quầy");
        hoaDon.setQuanHuyenGiao("Tại quầy");
        hoaDon.setPhuongXaGiao("Tại quầy");
        hoaDon.setSoNhaDuongGiao("Mua trực tiếp tại quầy");
        hoaDon.setTamTinh(tamTinh);
        // note code nhu nay nhe ban: cot cu soTienGiam = TONG giam (voucher + diem) de giu dung CHECK CK_HoaDon_tien: tongTien = tamTinh - soTienGiam
        hoaDon.setSoTienGiam(tongGiam);
        hoaDon.setTienGiamVoucher(tienGiamVoucher);
        hoaDon.setTienGiamDiem(tienGiamDiem);
        hoaDon.setDiemSuDung(diemSuDung);
        hoaDon.setTongTien(soTienThucTra);
        hoaDon.setTrangThai("HOAN_THANH");
        hoaDon.setGhiChu(ghiChuSach.isEmpty() ? null : ghiChuSach);
        hoaDon.setNgayDatHang(bayGio);
        hoaDon.setNgayXacNhan(bayGio);
        hoaDon.setNgayGiaoThanhCong(bayGio);
        hoaDon.setMaCaBanHang(maCaBanHang);                // === CA BAN HANG === (3) gan hoa don vao ca dang mo
        hoaDon.setKenhBan("TAI_QUAY");
        hoaDon.setPhuongThucThanhToan(ThanhToanUtil.phuongThucHoaDon(cacKhoanThanhToan));
        hoaDon.setTienKhachDua(khachDua);
        hoaDon.setTienThua(tienThua);

        // ---- 9. luu TAT CA trong 1 transaction (hoa don, ton kho, voucher, diem, tong chi tieu, hang, diem moi) ----
        return hoaDonThanhVienRepository.luuHoaDonThanhVien(hoaDon, dongHoaDon, dongThanhToan, maNhanVien, khoa, giaTriMotDiem);
    }

    private String taoMaHoaDon(LocalDateTime bayGio) {
        return "HD" + bayGio.format(DateTimeFormatter.ofPattern("yyMMddHHmmss")) + String.format("%02d", NGAU_NHIEN.nextInt(100));
    }
}
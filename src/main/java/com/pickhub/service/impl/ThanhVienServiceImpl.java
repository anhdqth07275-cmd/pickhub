package com.pickhub.service.impl;

import com.pickhub.dto.DongHoaDonKhachDTO;
import com.pickhub.dto.DongLichSuDiemDTO;
import com.pickhub.dto.DongLichSuHangDTO;
import com.pickhub.dto.DongViVoucherDTO;
import com.pickhub.dto.KetQuaPhieuDTO;
import com.pickhub.dto.KhachHang360DTO;
import com.pickhub.dto.KhachThanhVienDTO;
import com.pickhub.dto.PhieuKhaDungDTO;
import com.pickhub.dto.QuyTacDiem;
import com.pickhub.dto.TienDoHangDTO;
import com.pickhub.dto.VoucherDoiDiemDTO;
import com.pickhub.entity.CauHinhHang;
import com.pickhub.entity.HoaDon;
import com.pickhub.entity.HoaDonChiTiet;
import com.pickhub.entity.KhachHang;
import com.pickhub.entity.LichSuDiem;
import com.pickhub.entity.LichSuHang;
import com.pickhub.entity.PhieuGiamGia;
import com.pickhub.entity.ViVoucherKhach;
import com.pickhub.repository.IThanhVienRepository;
import com.pickhub.repository.impl.ThanhVienRepository;
import com.pickhub.service.IPhieuGiamGiaService;
import com.pickhub.service.IThanhVienService;
import com.pickhub.util.DinhDangUtil;
import com.pickhub.util.NghiepVuException;
import com.pickhub.util.ThanhVienUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ThanhVienServiceImpl extends BaseServiceImpl implements IThanhVienService {

    private final IThanhVienRepository thanhVienRepository = new ThanhVienRepository();
    private final IPhieuGiamGiaService phieuGiamGiaService = new PhieuGiamGiaServiceImpl();

    // =====================================================================
    // 1. KHACH HANG
    // =====================================================================
    @Override
    public List<KhachThanhVienDTO> timKiem(String tuKhoa) {
        List<CauHinhHang> cauHinh = thanhVienRepository.layCauHinhHang();
        List<KhachThanhVienDTO> ketQua = new ArrayList<KhachThanhVienDTO>();
        for (KhachHang k : thanhVienRepository.timKiem(tuKhoa, 20)) {
            ketQua.add(taoDto(k, cauHinh));
        }
        return ketQua;
    }

    @Override
    public KhachThanhVienDTO timTheoId(Long maKhachHang) {
        KhachHang k = maKhachHang == null ? null : thanhVienRepository.timTheoId(maKhachHang);
        return k == null ? null : taoDto(k, thanhVienRepository.layCauHinhHang());
    }

    @Override
    public KhachThanhVienDTO timTheoSoDienThoai(String soDienThoai) {
        if (soDienThoai == null || soDienThoai.trim().isEmpty()) {
            return null;
        }
        KhachHang k = thanhVienRepository.timTheoSoDienThoai(soDienThoai.trim());
        if (k != null && "khachle@pickhub.local".equals(k.getThuDienTu())) {
            return null;          // tai khoan he thong "Khach le" khong phai thanh vien
        }
        return k == null ? null : taoDto(k, thanhVienRepository.layCauHinhHang());
    }

    @Override
    public KhachThanhVienDTO taoNhanh(String hoTen, String soDienThoai, String ngaySinh, String gioiTinh, String ghiChu) {
        String ten = hoTen == null ? "" : hoTen.trim();
        String sdt = soDienThoai == null ? "" : soDienThoai.trim();
        String ghiChuSach = ghiChu == null ? "" : ghiChu.trim();
        String gt = gioiTinh == null ? "" : gioiTinh.trim();

        // ---- kiem tra dau vao (ho ten + SDT bat buoc) ----
        if (ten.isEmpty()) {
            throw new NghiepVuException("Họ tên khách không được để trống");
        }
        if (ten.length() > 100) {
            throw new NghiepVuException("Họ tên tối đa 100 ký tự");
        }
        if (!sdt.matches("^0\\d{9,10}$")) {
            throw new NghiepVuException("Số điện thoại phải bắt đầu bằng 0 và gồm 10 - 11 chữ số");
        }
        if (ghiChuSach.length() > 500) {
            throw new NghiepVuException("Ghi chú tối đa 500 ký tự");
        }
        if (!gt.isEmpty() && !gt.equals("Nam") && !gt.equals("Nữ") && !gt.equals("Khác")) {
            throw new NghiepVuException("Giới tính không hợp lệ");
        }
        LocalDate ngaySinhDate = null;
        if (ngaySinh != null && !ngaySinh.trim().isEmpty()) {
            try {
                ngaySinhDate = LocalDate.parse(ngaySinh.trim());
            } catch (DateTimeParseException loi) {
                throw new NghiepVuException("Ngày sinh không hợp lệ");
            }
            if (ngaySinhDate.isAfter(LocalDate.now())) {
                throw new NghiepVuException("Ngày sinh không được ở tương lai");
            }
        }

        // note code nhu nay nhe ban: SDT la khoa tra cuu nhanh nen phai duy nhat. Da co thi bao lai ten khach de thu ngan chon dung nguoi do
        KhachHang daCo = thanhVienRepository.timTheoSoDienThoai(sdt);
        if (daCo != null) {
            throw new NghiepVuException("Số điện thoại này đã có khách: " + daCo.getHoTen() + " — hãy tìm và chọn khách đó");
        }

        KhachHang k = new KhachHang();
        k.setHoTen(ten);
        k.setSoDienThoai(sdt);
        // note code nhu nay nhe ban: bang KhachHang bat buoc co email + mat khau (tai khoan online) nen khach POS dung email gia + mat khau khoa.
        //   Trang thai CHUA_XAC_THUC => khong dang nhap duoc cho den khi khach tu dang ky/xac thuc.
        k.setThuDienTu(ThanhVienUtil.emailPos(sdt));
        k.setMatKhauMaHoa(ThanhVienUtil.MAT_KHAU_KHOA);
        k.setTrangThai("CHUA_XAC_THUC");
        k.setSoLanDangNhapSai(0);
        k.setNgaySinh(ngaySinhDate);
        k.setGioiTinh(gt.isEmpty() ? null : gt);
        k.setGhiChu(ghiChuSach.isEmpty() ? null : ghiChuSach);
        k.setTongChiTieu(BigDecimal.ZERO);
        k.setDiemHienTai(0);
        k.setHangThanhVien(ThanhVienUtil.STANDARD);
        return taoDto(thanhVienRepository.taoKhachNhanh(k), thanhVienRepository.layCauHinhHang());
    }

    // =====================================================================
    // 2. CUSTOMER 360
    // =====================================================================
    @Override
    public KhachHang360DTO xemChiTiet(Long maKhachHang) {
        return xemChiTiet(maKhachHang, null, null);
    }

    @Override
    public KhachHang360DTO xemChiTiet(Long maKhachHang, LocalDateTime tu, LocalDateTime den) {
        if (tu != null && den != null && tu.isAfter(den)) {
            throw new NghiepVuException("Thời gian bắt đầu phải trước thời gian kết thúc");
        }
        KhachHang k = maKhachHang == null ? null : thanhVienRepository.timTheoId(maKhachHang);
        if (k == null) {
            throw new NghiepVuException("Không tìm thấy khách hàng");
        }
        List<CauHinhHang> cauHinh = thanhVienRepository.layCauHinhHang();
        KhachHang360DTO kq = new KhachHang360DTO();
        kq.setKhach(taoDto(k, cauHinh));
        kq.setTienDo(tinhTienDo(k, cauHinh));

        // ---- thong ke (tron doi, hoac trong khoang loc neu co tu / den) ----
        Object[] tk = thanhVienRepository.thongKeKhach(maKhachHang, tu, den);
        long soHoaDon = tk == null || tk[0] == null ? 0 : ((Number) tk[0]).longValue();
        BigDecimal tong = tk == null || tk[1] == null ? BigDecimal.ZERO : (BigDecimal) tk[1];
        kq.setTongHoaDon(soHoaDon);
        kq.setTongTienThucTe(tong);
        kq.setTrungBinhDon(soHoaDon == 0 ? BigDecimal.ZERO : tong.divide(BigDecimal.valueOf(soHoaDon), 0, RoundingMode.HALF_UP));
        kq.setNgayMuaGanNhat(tk == null || tk[2] == null ? "—" : DinhDangUtil.ngayGio((LocalDateTime) tk[2]));

        // ---- toan bo lich su giao dich ----
        List<HoaDon> hoaDon = thanhVienRepository.layHoaDonCuaKhach(maKhachHang, tu, den);
        List<Long> maHoaDon = new ArrayList<Long>();
        for (HoaDon h : hoaDon) {
            maHoaDon.add(h.getMaHoaDon());
        }
        Map<Long, List<HoaDonChiTiet>> dongTheoHoaDon = thanhVienRepository.layDongTheoHoaDon(maHoaDon);
        List<DongHoaDonKhachDTO> dsHoaDon = new ArrayList<DongHoaDonKhachDTO>();
        for (HoaDon h : hoaDon) {
            DongHoaDonKhachDTO d = new DongHoaDonKhachDTO();
            d.setMaHoaDon(h.getMaHoaDon());
            d.setMaTraCuu(h.getMaTraCuu());
            d.setNgay(DinhDangUtil.ngayGio(h.getNgayDatHang()));
            StringBuilder sp = new StringBuilder();
            List<HoaDonChiTiet> dong = dongTheoHoaDon.get(h.getMaHoaDon());
            if (dong != null) {
                for (HoaDonChiTiet x : dong) {
                    if (sp.length() > 0) sp.append("; ");
                    sp.append(x.getTenSanPham()).append(" ×").append(x.getSoLuong());
                }
            }
            d.setSanPham(sp.toString());
            d.setTienHang(h.getTamTinh());
            // hoa don cu (truoc khi co cot tach) tienGiamVoucher = soTienGiam nho script SQL 07, nen luon dung duoc
            d.setGiamVoucher(h.getTienGiamVoucher() == null ? BigDecimal.ZERO : h.getTienGiamVoucher());
            d.setTienTuDiem(h.getTienGiamDiem() == null ? BigDecimal.ZERO : h.getTienGiamDiem());
            d.setThucTra(h.getTongTien());
            d.setDiemDung(h.getDiemSuDung() == null ? 0 : h.getDiemSuDung());
            d.setDiemCong(h.getDiemCong() == null ? 0 : h.getDiemCong());
            dsHoaDon.add(d);
        }
        kq.setDsHoaDon(dsHoaDon);

        // ---- sao ke diem ----
        List<DongLichSuDiemDTO> dsDiem = new ArrayList<DongLichSuDiemDTO>();
        for (LichSuDiem l : thanhVienRepository.layLichSuDiem(maKhachHang, tu, den)) {
            DongLichSuDiemDTO d = new DongLichSuDiemDTO();
            d.setNgay(DinhDangUtil.ngayGio(l.getNgayTao()));
            d.setLoai(ThanhVienUtil.tenLoaiDiem(l.getLoai()));
            d.setSoDiem(l.getSoDiem());
            d.setDiemSau(l.getDiemSauGiaoDich());
            d.setGhiChu(l.getGhiChu());
            dsDiem.add(d);
        }
        kq.setDsDiem(dsDiem);

        // ---- lich su thang hang ----
        List<DongLichSuHangDTO> dsHang = new ArrayList<DongLichSuHangDTO>();
        for (LichSuHang l : thanhVienRepository.layLichSuHang(maKhachHang, tu, den)) {
            DongLichSuHangDTO d = new DongLichSuHangDTO();
            d.setNgay(DinhDangUtil.ngayGio(l.getNgayTao()));
            d.setTuHang(ThanhVienUtil.tenHang(cauHinh, l.getTuHang()));
            d.setDenHang(ThanhVienUtil.tenHang(cauHinh, l.getDenHang()));
            d.setTongChiTieu(l.getTongChiTieuLucDo());
            dsHang.add(d);
        }
        kq.setDsHang(dsHang);

        // ---- vi voucher ----
        List<DongViVoucherDTO> dsVi = new ArrayList<DongViVoucherDTO>();
        for (ViVoucherKhach v : thanhVienRepository.layToanBoVi(maKhachHang, tu, den)) {
            DongViVoucherDTO d = new DongViVoucherDTO();
            d.setMa(v.getPhieuGiamGia().getMaGiamGia());
            d.setTen(v.getPhieuGiamGia().getTenPhieu());
            d.setTrangThai("CHUA_DUNG".equals(v.getTrangThai()) ? "Chưa dùng" : "Đã dùng");
            d.setNgayDoi(DinhDangUtil.ngayGio(v.getNgayDoi()));
            d.setDiem(v.getDiemDaDung() == null ? 0 : v.getDiemDaDung());
            dsVi.add(d);
        }
        kq.setDsVi(dsVi);
        return kq;
    }

    // =====================================================================
    // 3. VOUCHER + DIEM
    // =====================================================================
    @Override
    public List<VoucherDoiDiemDTO> layVoucherDoiDiem(Long maKhachHang) {
        KhachHang khach = thanhVienRepository.timTheoId(maKhachHang);
        if (khach == null) {
            throw new NghiepVuException("Không tìm thấy khách hàng");
        }
        int diemCo = khach.getDiemHienTai() == null ? 0 : khach.getDiemHienTai();
        List<VoucherDoiDiemDTO> ketQua = new ArrayList<VoucherDoiDiemDTO>();
        for (PhieuGiamGia p : thanhVienRepository.layVoucherDoiDiem(LocalDateTime.now())) {
            VoucherDoiDiemDTO d = new VoucherDoiDiemDTO();
            d.setMaPhieu(p.getMaPhieuGiamGia());
            d.setMa(p.getMaGiamGia());
            d.setTen(p.getTenPhieu());
            d.setMoTaGiam("PHAN_TRAM".equals(p.getLoaiGiam())
                    ? "Giảm " + p.getGiaTriGiam().stripTrailingZeros().toPlainString() + "%" + (p.getGiamToiDa() == null ? "" : " (tối đa " + DinhDangUtil.tien(p.getGiamToiDa()) + ")")
                    : "Giảm " + DinhDangUtil.tien(p.getGiaTriGiam()));
            d.setDiemCan(p.getDiemCanDoi());
            d.setDuDiem(diemCo >= p.getDiemCanDoi());
            d.setHanDung(DinhDangUtil.ngayGio(p.getNgayKetThuc()));
            d.setDonToiThieu(p.getGiaTriDonToiThieu());
            ketQua.add(d);
        }
        return ketQua;
    }

    @Override
    public ViVoucherKhach doiDiemLayVoucher(Long maKhachHang, Long maPhieu) {
        if (maKhachHang == null || maPhieu == null) {
            throw new NghiepVuException("Thiếu thông tin khách hoặc voucher");
        }
        return thanhVienRepository.doiDiemLayVoucher(maKhachHang, maPhieu);      // toan bo kiem tra + tru diem nam trong 1 transaction cua repository
    }

    @Override
    public List<PhieuKhaDungDTO> layVoucherChoPos(Long maKhachHang, BigDecimal tamTinh) {
        Set<Long> trongVi = layPhieuTrongVi(maKhachHang);
        List<PhieuKhaDungDTO> ketQua = new ArrayList<PhieuKhaDungDTO>();
        for (PhieuKhaDungDTO d : phieuGiamGiaService.layDanhSachKhaDung(tamTinh)) {
            PhieuGiamGia p = d.getPhieu();
            boolean doiDiem = p.getDiemCanDoi() != null && p.getDiemCanDoi() > 0;
            // note code nhu nay nhe ban: voucher doi bang diem CHI hien khi khach da doi (co trong vi). Voucher thuong hien binh thuong.
            if (!doiDiem || trongVi.contains(p.getMaPhieuGiamGia())) {
                ketQua.add(d);
            }
        }
        return ketQua;
    }

    @Override
    public Set<Long> layPhieuTrongVi(Long maKhachHang) {
        Set<Long> ketQua = new LinkedHashSet<Long>();
        if (maKhachHang == null) {
            return new HashSet<Long>();
        }
        for (ViVoucherKhach v : thanhVienRepository.layViChuaDung(maKhachHang)) {
            ketQua.add(v.getPhieuGiamGia().getMaPhieuGiamGia());
        }
        return ketQua;
    }

    @Override
    public KetQuaPhieuDTO xemTruocVoucher(Long maKhachHang, String maGiamGia, BigDecimal tamTinh) {
        KetQuaPhieuDTO kq = phieuGiamGiaService.tinhGiam(maGiamGia, tamTinh);       // kiem tra co ban: ton tai, thoi gian, don toi thieu, tong luot
        kiemTraVoucherChoKhach(maKhachHang, kq.getPhieu());
        return kq;
    }

    /** Dung chung cho xem truoc va luc thanh toan: voucher doi diem phai co trong vi; voucher thuong phai con luot moi nguoi. */
    static void kiemTraVoucherChoKhach(Long maKhachHang, PhieuGiamGia phieu, IThanhVienRepository repo) {
        if (phieu.getDiemCanDoi() != null && phieu.getDiemCanDoi() > 0) {
            if (maKhachHang == null || repo.timViChuaDung(maKhachHang, phieu.getMaPhieuGiamGia()) == null) {
                throw new NghiepVuException("Voucher " + phieu.getMaGiamGia() + " chỉ dùng được sau khi khách đổi bằng điểm");
            }
        } else if (maKhachHang != null && phieu.getGioiHanMoiNguoi() != null
                && !ThanhVienUtil.laVangLai(repo.timTheoId(maKhachHang))      // tai khoan dung chung: khong tinh luot moi nguoi
                && repo.demLuotDungPhieu(phieu.getMaPhieuGiamGia(), maKhachHang) >= phieu.getGioiHanMoiNguoi()) {
            throw new NghiepVuException("Khách đã dùng mã " + phieu.getMaGiamGia() + " tối đa " + phieu.getGioiHanMoiNguoi() + " lần");
        }
    }

    private void kiemTraVoucherChoKhach(Long maKhachHang, PhieuGiamGia phieu) {
        kiemTraVoucherChoKhach(maKhachHang, phieu, thanhVienRepository);
    }

    // =====================================================================
    // 4. CAU HINH
    // =====================================================================
    @Override
    public BigDecimal layGiaTriMotDiem() {
        return thanhVienRepository.layGiaTriMotDiem();
    }

    @Override
    public QuyTacDiem layQuyTacDiem() {
        return thanhVienRepository.layQuyTacDiem();
    }

    @Override
    public KhachThanhVienDTO layKhachVangLai() {
        return taoDto(thanhVienRepository.layHoacTaoVangLai(), thanhVienRepository.layCauHinhHang());
    }

    @Override
    public List<CauHinhHang> layCauHinhHang() {
        return thanhVienRepository.layCauHinhHang();
    }

    @Override
    public void luuCauHinh(Map<String, String> thamSo) {
        List<CauHinhHang> hienTai = thanhVienRepository.layCauHinhHang();     // da sap tang dan theo moc
        List<CauHinhHang> moi = new ArrayList<CauHinhHang>();
        BigDecimal moCTruoc = null;
        for (CauHinhHang c : hienTai) {
            BigDecimal moc = docSo(thamSo.get("tu_" + c.getHang()), "Mốc chi tiêu hạng " + c.getTenHang());
            BigDecimal tyLe = docPhanTram(thamSo.get("ty_" + c.getHang()), "Tỷ lệ tích điểm hạng " + c.getTenHang());
            // note code nhu nay nhe ban: hang thap nhat bat dau tu 0; cac moc phai TANG DAN thi phan hang moi khong bi dao nguoc
            if (moCTruoc == null && moc.signum() != 0) {
                throw new NghiepVuException("Hạng thấp nhất (" + c.getTenHang() + ") phải bắt đầu từ 0 đ");
            }
            if (moCTruoc != null && moc.compareTo(moCTruoc) <= 0) {
                throw new NghiepVuException("Mốc chi tiêu hạng " + c.getTenHang() + " phải lớn hơn mốc của hạng liền trước");
            }
            if (tyLe.signum() < 0 || tyLe.compareTo(new BigDecimal("100")) > 0) {
                throw new NghiepVuException("Tỷ lệ tích điểm hạng " + c.getTenHang() + " phải từ 0 đến 100%");
            }
            CauHinhHang n = new CauHinhHang();
            n.setHang(c.getHang());
            n.setTongChiTieuTu(moc.setScale(0, RoundingMode.HALF_UP));
            n.setTyLeTichDiem(tyLe.setScale(2, RoundingMode.HALF_UP));
            moi.add(n);
            moCTruoc = moc;
        }
        BigDecimal giaTriDiem = docSo(thamSo.get("giaTriDiem"), "Giá trị 1 điểm");
        if (giaTriDiem.compareTo(BigDecimal.ONE) < 0) {
            throw new NghiepVuException("1 điểm phải quy đổi được ít nhất 1 đ");
        }
        int diemToiThieu = docSoNguyen(thamSo.get("diemToiThieu"), "Số điểm tối thiểu", 1000000);
        int tyLeToiDa = docSoNguyen(thamSo.get("tyLeToiDa"), "Trần giảm bằng điểm (%)", 100);
        thanhVienRepository.luuCauHinh(moi, new QuyTacDiem(giaTriDiem.setScale(0, RoundingMode.HALF_UP), diemToiThieu, tyLeToiDa));
    }

    // =====================================================================
    // TIEN ICH
    // =====================================================================
    private BigDecimal docSo(String chuoi, String tenTruong) {
        if (chuoi == null || chuoi.trim().isEmpty()) {
            throw new NghiepVuException(tenTruong + " không được để trống");
        }
        try {
            return new BigDecimal(chuoi.trim().replace(".", "").replace(",", "."));
        } catch (NumberFormatException loi) {
            throw new NghiepVuException(tenTruong + " không hợp lệ");
        }
    }

    /** Phan tram: chap nhan ca "1,5" lan "1.5". */
    private BigDecimal docPhanTram(String chuoi, String tenTruong) {
        return docSo(chuoi == null ? null : chuoi.trim().replace(".", ","), tenTruong);
    }

    private int docSoNguyen(String chuoi, String tenTruong, int toiDa) {
        String s = chuoi == null ? "" : chuoi.trim();
        if (!s.matches("\\d{1,7}") || Integer.parseInt(s) > toiDa) {
            throw new NghiepVuException(tenTruong + " phải là số nguyên từ 0 đến " + toiDa);
        }
        return Integer.parseInt(s);
    }

    private KhachThanhVienDTO taoDto(KhachHang k, List<CauHinhHang> cauHinh) {
        KhachThanhVienDTO d = new KhachThanhVienDTO();
        d.setId(k.getMaKhachHang());
        d.setVangLai(ThanhVienUtil.laVangLai(k));
        d.setHoTen(k.getHoTen());
        d.setSoDienThoai(k.getSoDienThoai());
        d.setMaThe(k.getMaTheTichDiem());
        String hang = k.getHangThanhVien() == null ? ThanhVienUtil.STANDARD : k.getHangThanhVien();
        d.setHang(hang);
        d.setTenHang(ThanhVienUtil.tenHang(cauHinh, hang));
        d.setDiem(k.getDiemHienTai() == null ? 0 : k.getDiemHienTai());
        d.setTongChiTieu(k.getTongChiTieu() == null ? BigDecimal.ZERO : k.getTongChiTieu());
        CauHinhHang c = ThanhVienUtil.timCauHinh(cauHinh, hang);
        d.setTyLe(c == null ? BigDecimal.ONE : c.getTyLeTichDiem());
        d.setNgaySinh(k.getNgaySinh() == null ? "" : k.getNgaySinh().toString());
        d.setGioiTinh(k.getGioiTinh() == null ? "" : k.getGioiTinh());
        d.setGhiChu(k.getGhiChu() == null ? "" : k.getGhiChu());
        d.setNgayTao(k.getNgayTao() == null ? "" : DinhDangUtil.ngayGio(k.getNgayTao()));
        return d;
    }

    /** Thanh tien trinh: con thieu bao nhieu tien de len hang ke tiep. */
    private TienDoHangDTO tinhTienDo(KhachHang k, List<CauHinhHang> cauHinh) {
        String hang = k.getHangThanhVien() == null ? ThanhVienUtil.STANDARD : k.getHangThanhVien();
        BigDecimal tong = k.getTongChiTieu() == null ? BigDecimal.ZERO : k.getTongChiTieu();
        TienDoHangDTO t = new TienDoHangDTO();
        t.setHang(hang);
        t.setTenHang(ThanhVienUtil.tenHang(cauHinh, hang));
        CauHinhHang hienTai = ThanhVienUtil.timCauHinh(cauHinh, hang);
        t.setTyLe(hienTai == null ? BigDecimal.ONE : hienTai.getTyLeTichDiem());
        int vt = cauHinh.indexOf(hienTai);
        if (hienTai == null || vt < 0 || vt >= cauHinh.size() - 1) {
            t.setDaToiDa(true);                                 // dang o hang cao nhat
            t.setPhanTram(100);
            t.setCanThem(BigDecimal.ZERO);
            return t;
        }
        CauHinhHang ke = cauHinh.get(vt + 1);
        t.setHangKe(ke.getHang());
        t.setTenHangKe(ke.getTenHang());
        BigDecimal canThem = ke.getTongChiTieuTu().subtract(tong);
        t.setCanThem(canThem.signum() < 0 ? BigDecimal.ZERO : canThem);
        BigDecimal doDai = ke.getTongChiTieuTu().subtract(hienTai.getTongChiTieuTu());
        int phanTram = doDai.signum() <= 0 ? 100
                : tong.subtract(hienTai.getTongChiTieuTu()).multiply(new BigDecimal("100")).divide(doDai, 0, RoundingMode.DOWN).intValue();
        t.setPhanTram(Math.max(0, Math.min(100, phanTram)));
        return t;
    }
}

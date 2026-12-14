package com.pickhub.service.impl;

import com.pickhub.dto.ChiTietCaDTO;
import com.pickhub.dto.CaLocDTO;
import com.pickhub.dto.DongCaBanHangDTO;
import com.pickhub.dto.DongHoaDonCaDTO;
import com.pickhub.dto.DongPhieuThuChiDTO;
import com.pickhub.dto.SoLieuCaDTO;
import com.pickhub.dto.ThongTinCaDTO;
import com.pickhub.entity.CaBanHang;
import com.pickhub.entity.PhieuThuChi;
import com.pickhub.repository.ICaBanHangRepository;
import com.pickhub.repository.impl.CaBanHangRepository;
import com.pickhub.service.ICaBanHangService;
import com.pickhub.util.DinhDangUtil;
import com.pickhub.util.NghiepVuException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class CaBanHangServiceImpl extends BaseServiceImpl implements ICaBanHangService {

    private static final BigDecimal TIEN_TOI_DA = new BigDecimal("1000000000");     // 1 ty, chan nhap nham them so 0
    private static final int SO_CA_TOI_DA_TREN_TRANG = 200;
    // note code nhu nay nhe ban: cau thong bao khi nhan vien vao POS ma cua hang chua mo ca (dung chung cho popup va khi thanh toan)
    public static final String THONG_BAO_CHUA_MO_CA = "Ca chưa mở, hãy liên hệ quản lí/ quản trị viên";

    private final ICaBanHangRepository caRepository = new CaBanHangRepository();

    @Override
    public CaBanHang layCaDangMo(Long maNhanVien) {
        return caRepository.timCaDangMo(maNhanVien);
    }

    @Override
    public Long layMaCaDeBan(Long maNhanVien) {
        // note code nhu nay nhe ban: nhan vien khong tu mo ca => ban duoi ca ma quan ly / quan tri da mo (xem timCaDeBan)
        CaBanHang ca = timCaDeBan(maNhanVien);
        // note code nhu nay nhe ban: CHUA MO CA THI KHONG DUOC THANH TOAN. Chan o server (khong chi o popup) de khong lach duoc bang F5 / goi API truc tiep
        if (ca == null) {
            throw new NghiepVuException(THONG_BAO_CHUA_MO_CA);
        }
        return ca.getMaCaBanHang();
    }

    @Override
    public ThongTinCaDTO xemCaHienTai(Long maNhanVien) {
        CaBanHang ca = caRepository.timCaDangMo(maNhanVien);
        if (ca == null) {
            return null;
        }
        SoLieuCaDTO soLieu = caRepository.tinhSoLieu(ca.getMaCaBanHang());
        return new ThongTinCaDTO(ca, soLieu, tinhTienDuKien(ca, soLieu));
    }

    @Override
    public ThongTinCaDTO xemCaDeBan(Long maNhanVien) {
        CaBanHang ca = timCaDeBan(maNhanVien);
        if (ca == null) {
            return null;
        }
        SoLieuCaDTO soLieu = caRepository.tinhSoLieu(ca.getMaCaBanHang());
        return new ThongTinCaDTO(ca, soLieu, tinhTienDuKien(ca, soLieu));
    }

    /**
     * note code nhu nay nhe ban (PHAN QUYEN CA): chi QUAN_LY / QUAN_TRI moi mo + chot ca, nhan vien thuong chi BAN.
     * Ca de ban cua 1 nguoi = ca dang mo cua chinh ho (du lieu cu), khong co thi lay ca dang mo moi nhat cua cua hang.
     */
    private CaBanHang timCaDeBan(Long maNhanVien) {
        CaBanHang caCuaMinh = caRepository.timCaDangMo(maNhanVien);
        if (caCuaMinh != null) {
            return caCuaMinh;
        }
        return caRepository.timCaDangMoCuaHang();
    }

    // ==================== MO CA ====================
    @Override
    public CaBanHang moCa(Long maNhanVien, BigDecimal tienDauCa) {
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        kiemTraTien(tienDauCa, "Tiền đầu ca", true);
        if (caRepository.timCaDangMo(maNhanVien) != null) {
            throw new NghiepVuException("Bạn đang có ca chưa chốt");
        }
        // note code nhu nay nhe ban: ca la cua CA CUA HANG, nhan vien ban chung 1 ca => dang co ca mo (do quan ly khac mo) thi khong mo them
        if (caRepository.timCaDangMoCuaHang() != null) {
            throw new NghiepVuException("Cửa hàng đang có ca chưa chốt, hãy chốt ca đó trước khi mở ca mới");
        }
        CaBanHang ca = new CaBanHang();
        ca.setMaNhanVien(maNhanVien);
        ca.setTienDauCa(tienDauCa);
        // cac cot tong la NOT NULL trong DB va Hibernate insert NULL neu khong gan => gan 0 o day
        ca.setTongDoanhThu(BigDecimal.ZERO);
        ca.setTongTienMat(BigDecimal.ZERO);
        ca.setTongChuyenKhoan(BigDecimal.ZERO);
        ca.setTongThu(BigDecimal.ZERO);
        ca.setTongChi(BigDecimal.ZERO);
        ca.setTrangThai("MO");
        ca.setNgayMoCa(LocalDateTime.now());
        return caRepository.themCa(ca);
    }

    // ==================== PHIEU THU / CHI ====================
    @Override
    public void themPhieuThuChi(Long maNhanVien, String loai, BigDecimal soTien, String lyDo) {
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        CaBanHang ca = timCaDeBan(maNhanVien);
        if (ca == null) {
            throw new NghiepVuException(THONG_BAO_CHUA_MO_CA);
        }
        String loaiSach = loai == null ? "" : loai.trim().toUpperCase();
        if (!"THU".equals(loaiSach) && !"CHI".equals(loaiSach)) {
            throw new NghiepVuException("Loại phiếu không hợp lệ");
        }
        kiemTraTien(soTien, "Số tiền", false);
        String lyDoSach = lyDo == null ? "" : lyDo.trim();
        if (lyDoSach.isEmpty()) {
            throw new NghiepVuException("Vui lòng nhập lý do thu / chi");
        }
        if (lyDoSach.length() > 255) {
            throw new NghiepVuException("Lý do tối đa 255 ký tự");
        }

        // note code nhu nay nhe ban: phieu CHI khong duoc vuot qua tien mat DANG CO trong ket (neu khong tien du kien se am)
        if ("CHI".equals(loaiSach)) {
            BigDecimal tienTrongKet = tinhTienDuKien(ca, caRepository.tinhSoLieu(ca.getMaCaBanHang()));
            if (soTien.compareTo(tienTrongKet) > 0) {
                throw new NghiepVuException("Tiền mặt trong két chỉ còn " + DinhDangUtil.tien(tienTrongKet) + " đ, không thể chi quá số này");
            }
        }

        PhieuThuChi phieu = new PhieuThuChi();
        phieu.setMaCaBanHang(ca.getMaCaBanHang());
        phieu.setLoai(loaiSach);
        phieu.setSoTien(soTien);
        phieu.setLyDo(lyDoSach);
        phieu.setMaNguoiTao(maNhanVien);
        caRepository.themPhieuThuChi(phieu);
    }

    // ==================== PHIEU THU / CHI TU TRANG QUAN LY (/wp-admin) ====================
    @Override
    public void themPhieuThuChiChoCa(Long maCa, Long maNguoiTao, String loai, String phuongThuc, BigDecimal soTien, String lyDo) {
        if (maNguoiTao == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        CaBanHang ca = caRepository.timCaTheoId(maCa);
        if (ca == null) {
            throw new NghiepVuException("Không tìm thấy ca bán hàng");
        }
        // note code nhu nay nhe ban: ca DA DONG thi khong them / sua phieu nua - giu nguyen so lieu lich su da chup luc chot ca
        if (!"MO".equals(ca.getTrangThai())) {
            throw new NghiepVuException("Ca đã chốt, không thể thêm phiếu thu / chi");
        }
        String loaiSach = loai == null ? "" : loai.trim().toUpperCase();
        if (!"THU".equals(loaiSach) && !"CHI".equals(loaiSach)) {
            throw new NghiepVuException("Loại phiếu không hợp lệ");
        }
        String ptSach = phuongThuc == null || phuongThuc.trim().isEmpty() ? "TIEN_MAT" : phuongThuc.trim().toUpperCase();
        if (!"TIEN_MAT".equals(ptSach) && !"CHUYEN_KHOAN".equals(ptSach) && !"THE".equals(ptSach)) {
            throw new NghiepVuException("Phương thức / dòng tiền không hợp lệ");
        }
        kiemTraTien(soTien, "Số tiền", false);
        String lyDoSach = lyDo == null ? "" : lyDo.trim();
        if (lyDoSach.isEmpty()) {
            throw new NghiepVuException("Vui lòng nhập lý do thu / chi");
        }
        if (lyDoSach.length() > 255) {
            throw new NghiepVuException("Lý do tối đa 255 ký tự");
        }
        // note code nhu nay nhe ban: chi phieu CHI TIEN MAT moi bi gioi han boi tien dang co trong ket (chuyen khoan / the khong dung ket)
        if ("CHI".equals(loaiSach) && "TIEN_MAT".equals(ptSach)) {
            BigDecimal tienTrongKet = tinhTienDuKien(ca, caRepository.tinhSoLieu(ca.getMaCaBanHang()));
            if (soTien.compareTo(tienTrongKet) > 0) {
                throw new NghiepVuException("Tiền mặt trong két chỉ còn " + DinhDangUtil.tien(tienTrongKet) + " đ, không thể chi quá số này");
            }
        }
        PhieuThuChi phieu = new PhieuThuChi();
        phieu.setMaCaBanHang(ca.getMaCaBanHang());
        phieu.setLoai(loaiSach);
        phieu.setPhuongThuc(ptSach);
        phieu.setSoTien(soTien);
        phieu.setLyDo(lyDoSach);
        phieu.setMaNguoiTao(maNguoiTao);
        caRepository.themPhieuThuChi(phieu);
    }

    // ==================== XEM CHI TIET CA (admin) ====================
    @Override
    public ChiTietCaDTO xemChiTietCa(Long maCa) {
        Object[] kq = caRepository.timCaKemTen(maCa);
        if (kq == null) {
            return null;
        }
        CaBanHang ca = (CaBanHang) kq[0];
        SoLieuCaDTO soLieu;
        BigDecimal tienDuKien;
        if ("DONG".equals(ca.getTrangThai())) {
            // note code nhu nay nhe ban: ca DA DONG doc lai so da CHUP luc chot (khong tinh lai) de lich su khong doi
            soLieu = new SoLieuCaDTO(ca.getTongDoanhThu(), ca.getTongTienMat(), ca.getTongChuyenKhoan(), ca.getTongThu(), ca.getTongChi(),
                    ca.getTongTienThua(), ca.getTongTienNhan(), ca.getTongThe(), ca.getTongThuKhac(), ca.getTongChiKhac());
            tienDuKien = ca.getTienDuKien();
        } else {
            soLieu = caRepository.tinhSoLieu(ca.getMaCaBanHang());
            tienDuKien = tinhTienDuKien(ca, soLieu);
        }

        List<DongPhieuThuChiDTO> dsPhieu = new ArrayList<DongPhieuThuChiDTO>();
        for (Object[] dong : caRepository.layPhieuTheoCa(maCa)) {
            PhieuThuChi p = (PhieuThuChi) dong[0];
            dsPhieu.add(new DongPhieuThuChiDTO(p.getLoai(), nhanPhuongThuc(p.getPhuongThuc()), "TIEN_MAT".equals(p.getPhuongThuc()),
                    p.getSoTien(), p.getLyDo(), (String) dong[1], DinhDangUtil.ngayGio(p.getNgayTao())));
        }
        List<DongHoaDonCaDTO> dsHoaDon = new ArrayList<DongHoaDonCaDTO>();
        for (Object[] dong : caRepository.layHoaDonTheoCa(maCa)) {
            dsHoaDon.add(new DongHoaDonCaDTO((Long) dong[0], (String) dong[1], DinhDangUtil.ngayGio((LocalDateTime) dong[2]),
                    nhanPhuongThuc((String) dong[6]), (BigDecimal) dong[3], (BigDecimal) dong[4], (BigDecimal) dong[5]));
        }
        return new ChiTietCaDTO(ca, (String) kq[1], (String) kq[2], soLieu, tienDuKien, dsPhieu, dsHoaDon);
    }

    private String nhanPhuongThuc(String ma) {
        if (ma == null) {
            return "";
        }
        switch (ma) {
            case "TIEN_MAT": return "Tiền mặt";
            case "CHUYEN_KHOAN": return "Chuyển khoản / QR";
            case "THE": return "Thẻ";
            case "NHIEU_HINH_THUC": return "Nhiều hình thức";
            default: return ma;
        }
    }

    // ==================== CHOT CA ====================
    @Override
    public CaBanHang chotCa(Long maNhanVien, BigDecimal tienThucTe, String ghiChu) {
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        // note code nhu nay nhe ban: chi chot ca DANG MO (lay theo nhan vien dang nhap, khong nhan ma ca tu trinh duyet).
        //   Quyen QUAN_LY / QUAN_TRI duoc kiem tra o PosCaApiServlet; ca cua cua hang co the do quan ly khac mo nen dung timCaDeBan
        CaBanHang ca = timCaDeBan(maNhanVien);
        if (ca == null) {
            throw new NghiepVuException("Cửa hàng chưa mở ca bán hàng");
        }
        return dongCa(ca, tienThucTe, ghiChu, maNhanVien, false);
    }

    @Override
    public CaBanHang dongCuongChe(Long maCa, Long maNguoiDong, String ghiChu) {
        if (maNguoiDong == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        CaBanHang ca = caRepository.timCaTheoId(maCa);
        if (ca == null) {
            throw new NghiepVuException("Không tìm thấy ca bán hàng");
        }
        return dongCa(ca, null, ghiChu, maNguoiDong, true);
    }

    /** Phan chung cua chot ca va dong cuong che. */
    private CaBanHang dongCa(CaBanHang ca, BigDecimal tienThucTe, String ghiChu, Long maNguoiDong, boolean cuongChe) {
        if (!"MO".equals(ca.getTrangThai())) {
            throw new NghiepVuException("Ca này đã được chốt");
        }
        // note code nhu nay nhe ban: QUY TAC NGHIEP VU - chi NGUOI MO CA moi duoc dong ca do, khong ai dong ho (ke ca quan ly / quan tri).
        //   Dat o ham dong CHUNG nen chan duoc ca 2 duong: chot ca o POS (chotCa) va dong cuong che o trang admin (dongCuongChe)
        if (ca.getMaNhanVien() == null || !ca.getMaNhanVien().equals(maNguoiDong)) {
            throw new NghiepVuException("Chỉ người mở ca mới có quyền đóng ca này");
        }
        String ghiChuSach = ghiChu == null ? "" : ghiChu.trim();
        if (ghiChuSach.length() > 400) {
            throw new NghiepVuException("Ghi chú tối đa 400 ký tự");
        }

        // note code nhu nay nhe ban: tinh lai so lieu ngay luc chot tu database, KHONG tin so tren man hinh
        SoLieuCaDTO soLieu = caRepository.tinhSoLieu(ca.getMaCaBanHang());
        BigDecimal tienDuKien = tinhTienDuKien(ca, soLieu);

        if (cuongChe) {
            // dong cuong che: quan ly khong dem tien => coi nhu khop, ghi ro vao ghi chu de truy vet
            tienThucTe = tienDuKien;
            ghiChuSach = "Đóng cưỡng bức bởi quản lý" + (ghiChuSach.isEmpty() ? "" : ": " + ghiChuSach);
        } else {
            kiemTraTien(tienThucTe, "Tiền thực tế", true);
        }

        // note code nhu nay nhe ban: chenh lech = thuc te - du kien (am = THIEU tien, duong = THUA tien)
        BigDecimal chenhLech = tienThucTe.subtract(tienDuKien);
        // lech tien thi BAT BUOC giai trinh
        if (chenhLech.signum() != 0 && ghiChuSach.isEmpty()) {
            throw new NghiepVuException("Tiền thực tế lệch " + DinhDangUtil.tien(chenhLech) + " đ so với dự kiến, vui lòng nhập ghi chú giải trình");
        }

        ca.setTongDoanhThu(soLieu.getTongDoanhThu());
        ca.setTongTienMat(soLieu.getTongTienMat());
        ca.setTongChuyenKhoan(soLieu.getTongChuyenKhoan());
        ca.setTongThu(soLieu.getTongThu());
        ca.setTongChi(soLieu.getTongChi());
        // note code nhu nay nhe ban: chup lai TOAN BO thanh phan luc chot ca (tien nhan, tien tra lai, the, thu chi khac) de doi chieu ve sau
        ca.setTongTienNhan(soLieu.getTienMatNhan());
        ca.setTongTienThua(soLieu.getTienThuaTraKhach());
        ca.setTongThe(soLieu.getTongThe());
        ca.setTongThuKhac(soLieu.getTongThuKhac());
        ca.setTongChiKhac(soLieu.getTongChiKhac());
        ca.setTienDuKien(tienDuKien);
        ca.setTienThucTe(tienThucTe);
        ca.setChenhLech(chenhLech);
        ca.setGhiChu(ghiChuSach.isEmpty() ? null : ghiChuSach);
        ca.setMaNguoiDong(maNguoiDong);

        if (!caRepository.dongCa(ca)) {
            throw new NghiepVuException("Ca này vừa được chốt ở nơi khác, vui lòng tải lại trang");
        }
        return ca;
    }

    // ==================== DANH SACH CHO QUAN LY ====================
    @Override
    public List<DongCaBanHangDTO> layDanhSach() {
        List<DongCaBanHangDTO> ketQua = new ArrayList<DongCaBanHangDTO>();
        for (Object[] dong : caRepository.layDanhSachCa(SO_CA_TOI_DA_TREN_TRANG)) {
            CaBanHang ca = (CaBanHang) dong[0];
            DongCaBanHangDTO dto = new DongCaBanHangDTO(ca, (String) dong[1]);
            // note code nhu nay nhe ban: ca dang mo chua luu so lieu vao DB => tinh truc tiep de quan ly thay doanh thu hien tai
            if ("MO".equals(ca.getTrangThai())) {
                SoLieuCaDTO soLieu = caRepository.tinhSoLieu(ca.getMaCaBanHang());
                dto.capNhatSoLieuTrucTiep(soLieu, tinhTienDuKien(ca, soLieu));
            }
            ketQua.add(dto);
        }
        return ketQua;
    }

    // ==================== LOC CA O MAN HINH HOA DON POS ====================
    @Override
    public List<CaLocDTO> layCaDeLoc(Long maNhanVien) {
        List<CaLocDTO> ketQua = new ArrayList<CaLocDTO>();
        // note code nhu nay nhe ban: TAN DUNG lai ham layDanhSachCa co san (khong viet them SQL). Ham tra ca moi nhat truoc nen duyet nguoc de ca cu nam truoc
        List<Object[]> dsCa = caRepository.layDanhSachCa(SO_CA_TOI_DA_TREN_TRANG);
        // note code nhu nay nhe ban: danh so "Ca 1, Ca 2..." theo NGAY MO CA tren TAT CA cac ca (truoc khi loc nhan vien),
        //   nen so ca cua 1 ngay luon giong nhau du ai xem (POS hay Admin, co tick "tat ca nhan vien" hay khong)
        Map<String, Integer> demTheoNgay = new HashMap<String, Integer>();
        for (int i = dsCa.size() - 1; i >= 0; i--) {
            CaBanHang ca = (CaBanHang) dsCa.get(i)[0];
            String ngayMo = ca.getNgayMoCa().toLocalDate().toString();
            Integer stt = demTheoNgay.get(ngayMo);
            stt = stt == null ? 1 : stt + 1;
            demTheoNgay.put(ngayMo, stt);
            // nhan vien thuong chi thay ca CUA MINH (khop voi viec chi xem hoa don cua minh)
            if (maNhanVien != null && !maNhanVien.equals(ca.getMaNhanVien())) {
                continue;
            }
            ketQua.add(new CaLocDTO(ca.getMaCaBanHang(),
                    ca.getNgayMoCa().toLocalDate().toString(),
                    ca.getNgayDongCa() == null ? "" : ca.getNgayDongCa().toLocalDate().toString(),
                    DinhDangUtil.gioPhut(ca.getNgayMoCa()),
                    DinhDangUtil.gioPhut(ca.getNgayDongCa()),
                    (String) dsCa.get(i)[1],
                    "MO".equals(ca.getTrangThai()), stt));
        }
        return ketQua;
    }

    // ==================== TIEN ICH ====================
    /**
     * CONG THUC CHOT CA (nghiep vu quan trong):
     * tien mat du kien trong ket = tien dau ca + tien mat thu tu hoa don + phieu thu - phieu chi
     * (chuyen khoan / the khong nam trong ket nen khong cong vao).
     */
    private BigDecimal tinhTienDuKien(CaBanHang ca, SoLieuCaDTO soLieu) {
        // note code nhu nay nhe ban: tien mat du kien trong ket = tien dau ca + TIEN MAT KHACH DUA + thu tien mat - chi tien mat - TIEN THUA TRA KHACH.
        //   LUU Y tranh tru 2 lan: tongTienMat (soTien dong TIEN_MAT) la phan tien mat DA TRU tien thua roi, nen phai dung tienMatNhan
        //   (= tongTienMat + tien thua) o ve cong, roi moi tru tien thua o ve tru. Chuyen khoan / the va phieu thu chi khong phai tien mat KHONG vao ket.
        BigDecimal tienThua = soLieu.getTienThuaTraKhach() == null ? BigDecimal.ZERO : soLieu.getTienThuaTraKhach();
        return ca.getTienDauCa().add(soLieu.getTienMatNhan()).add(soLieu.getTongThu()).subtract(soLieu.getTongChi()).subtract(tienThua);
    }

    private void kiemTraTien(BigDecimal soTien, String ten, boolean choPhepBangKhong) {
        if (soTien == null) {
            throw new NghiepVuException(ten + " không được để trống");
        }
        if (soTien.signum() < 0) {
            throw new NghiepVuException(ten + " không được âm");
        }
        if (!choPhepBangKhong && soTien.signum() == 0) {
            throw new NghiepVuException(ten + " phải lớn hơn 0");
        }
        if (soTien.remainder(BigDecimal.ONE).signum() != 0) {
            throw new NghiepVuException(ten + " phải là số nguyên (đồng)");
        }
        if (soTien.compareTo(TIEN_TOI_DA) > 0) {
            throw new NghiepVuException(ten + " tối đa " + DinhDangUtil.tien(TIEN_TOI_DA) + " đ");
        }
    }
}
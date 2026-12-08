package com.pickhub.service.impl;

import com.pickhub.dto.DongCaBanHangDTO;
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
import java.util.List;

public class CaBanHangServiceImpl extends BaseServiceImpl implements ICaBanHangService {

    private static final BigDecimal TIEN_TOI_DA = new BigDecimal("1000000000");     // 1 ty, chan nhap nham them so 0
    private static final int SO_CA_TOI_DA_TREN_TRANG = 200;

    private final ICaBanHangRepository caRepository = new CaBanHangRepository();

    @Override
    public CaBanHang layCaDangMo(Long maNhanVien) {
        return caRepository.timCaDangMo(maNhanVien);
    }

    @Override
    public Long layMaCaDeBan(Long maNhanVien) {
        CaBanHang ca = caRepository.timCaDangMo(maNhanVien);
        // note code nhu nay nhe ban: CHUA MO CA THI KHONG DUOC THANH TOAN. Chan o server (khong chi o popup) de khong lach duoc bang F5 / goi API truc tiep
        if (ca == null) {
            throw new NghiepVuException("Bạn chưa mở ca bán hàng. Hãy mở ca trước khi thanh toán");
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
        CaBanHang ca = caRepository.timCaDangMo(maNhanVien);
        if (ca == null) {
            throw new NghiepVuException("Bạn chưa mở ca bán hàng");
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

    // ==================== CHOT CA ====================
    @Override
    public CaBanHang chotCa(Long maNhanVien, BigDecimal tienThucTe, String ghiChu) {
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        // note code nhu nay nhe ban: thu ngan chi chot duoc ca DANG MO CUA CHINH MINH (lay theo nhan vien dang nhap, khong nhan ma ca tu trinh duyet)
        CaBanHang ca = caRepository.timCaDangMo(maNhanVien);
        if (ca == null) {
            throw new NghiepVuException("Bạn chưa mở ca bán hàng");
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

    // ==================== TIEN ICH ====================
    /**
     * CONG THUC CHOT CA (nghiep vu quan trong):
     * tien mat du kien trong ket = tien dau ca + tien mat thu tu hoa don + phieu thu - phieu chi
     * (chuyen khoan / the khong nam trong ket nen khong cong vao).
     */
    private BigDecimal tinhTienDuKien(CaBanHang ca, SoLieuCaDTO soLieu) {
        return ca.getTienDauCa().add(soLieu.getTongTienMat()).add(soLieu.getTongThu()).subtract(soLieu.getTongChi());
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
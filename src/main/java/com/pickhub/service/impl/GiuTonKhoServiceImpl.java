package com.pickhub.service.impl;

import com.pickhub.dto.DongBanDTO;
import com.pickhub.dto.KetQuaGiuHangDTO;
import com.pickhub.repository.IGiuTonKhoRepository;
import com.pickhub.repository.impl.GiuTonKhoRepository;
import com.pickhub.service.IGiuTonKhoService;
import com.pickhub.util.NghiepVuException;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GiuTonKhoServiceImpl extends BaseServiceImpl implements IGiuTonKhoService {

    private static final int SO_LUONG_TOI_DA_MOI_DONG = 999;

    /**
     * note code nhu nay nhe ban: gio khong duoc cap nhat qua so gio nay (tab bi bo quen, may POS tat dot ngot...) se tu duoc tra lai hang
     * moi lan co may POS tai trang. Doi so nay neu ca ban hang qua dai.
     */
    private static final int SO_GIO_GIU_TOI_DA = 12;

    private final IGiuTonKhoRepository giuTonKhoRepository = new GiuTonKhoRepository();

    @Override
    public KetQuaGiuHangDTO datGiuHang(Long maNhanVien, String khoaGioHang, List<DongBanDTO> dong) {
        kiemTraDauVao(maNhanVien, khoaGioHang);
        Map<Long, Integer> mongMuon = new TreeMap<Long, Integer>();
        if (dong != null) {
            for (DongBanDTO d : dong) {
                if (d.getMaChiTietSanPham() == null || d.getSoLuong() <= 0) {
                    throw new NghiepVuException("Số lượng mỗi mặt hàng phải lớn hơn 0");
                }
                Integer daCo = mongMuon.get(d.getMaChiTietSanPham());
                int tong = (daCo == null ? 0 : daCo) + d.getSoLuong();
                if (tong > SO_LUONG_TOI_DA_MOI_DONG) {
                    throw new NghiepVuException("Mỗi mặt hàng tối đa " + SO_LUONG_TOI_DA_MOI_DONG + " cái trên một hóa đơn");
                }
                mongMuon.put(d.getMaChiTietSanPham(), tong);
            }
        }
        return giuTonKhoRepository.datGiuHang(maNhanVien, khoaGioHang, mongMuon);
    }

    @Override
    public KetQuaGiuHangDTO huyGiuHang(Long maNhanVien, String khoaGioHang) {
        kiemTraDauVao(maNhanVien, khoaGioHang);
        return giuTonKhoRepository.datGiuHang(maNhanVien, khoaGioHang, new TreeMap<Long, Integer>());
    }

    @Override
    public int doiChieuKhiTai(Long maNhanVien, Collection<String> cacKhoaDangDung) {
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        int soGio = giuTonKhoRepository.giaiPhongQuaHan(LocalDateTime.now().minusHours(SO_GIO_GIU_TOI_DA));
        soGio += giuTonKhoRepository.giaiPhongMoCoi(maNhanVien, cacKhoaDangDung);
        return soGio;
    }

    @Override
    public KetQuaGiuHangDTO xemTrangThai(String khoaGioHang, Collection<Long> them) {
        return giuTonKhoRepository.xemTrangThai(khoaGioHang, them);
    }

    @Override
    public boolean khoaHopLe(String khoaGioHang) {
        return khoaGioHang != null && khoaGioHang.matches("^[A-Za-z0-9_-]{8,40}$");
    }

    private void kiemTraDauVao(Long maNhanVien, String khoaGioHang) {
        if (maNhanVien == null) {
            throw new NghiepVuException("Chưa đăng nhập");
        }
        if (!khoaHopLe(khoaGioHang)) {
            throw new NghiepVuException("Mã giỏ hàng không hợp lệ, vui lòng tải lại trang");
        }
    }
}

package com.pickhub.repository;

import com.pickhub.dto.SoLieuCaDTO;
import com.pickhub.entity.CaBanHang;
import com.pickhub.entity.PhieuThuChi;

import java.util.List;

public interface ICaBanHangRepository extends IBaseRepository {

    CaBanHang timCaDangMo(Long maNhanVien);

    CaBanHang timCaTheoId(Long maCa);

    /** Nhan vien da co ca MO roi (vi pham unique index) -> NghiepVuException. */
    CaBanHang themCa(CaBanHang ca);

    void themPhieuThuChi(PhieuThuChi phieu);

    SoLieuCaDTO tinhSoLieu(Long maCa);

    /** Tra false neu ca khong con o trang thai MO (da bi nguoi khac dong truoc). */
    boolean dongCa(CaBanHang ca);

    /** Moi phan tu = {CaBanHang, tenNhanVien}, ca moi nhat truoc. */
    List<Object[]> layDanhSachCa(int toiDa);
}
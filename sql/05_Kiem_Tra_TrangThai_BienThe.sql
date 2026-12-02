/* =====================================================================
   PICKHUB - Kiem tra + sua: san pham "Dang ban" o trang admin nhung KHONG hien o man hinh POS
   Chay lai nhieu lan van an toan. CACH CHAY: SSMS, chon dung database PickHub, chay TUNG BUOC.

   Vi sao: POS chi lay bien the co trangThai = 'DANG_BAN' VA soLuongTon > 0 (ChiTietSanPhamRepository.taoDieuKienLoc).
   Trang admin cot "Hien thi" = SanPham.dangHienThi, cot "Ton" = tong ton cua MOI bien the (ke ca bien the NGUNG_BAN).
   Nen neu bien the dang NGUNG_BAN / HET_HANG thi admin van ghi "Dang ban" + co ton, nhung POS khong thay.
   Hay gap: bam "Ngung KD" (chuyen TAT CA bien the sang NGUNG_BAN) roi bam "Hien" (chi bat lai dangHienThi, KHONG bat lai bien the).
   ===================================================================== */
USE PickHub;
GO

-- BUOC 1: xem san pham dang HIEN THI nhung khong co bien the nao ban duoc o POS (ket qua cho thay trangThai tung bien the)
SELECT sp.maSanPham, sp.tenSanPham, sp.dangHienThi,
       c.maChiTietSanPham, c.maHang, c.soLuongTon, c.trangThai
FROM dbo.SanPham sp
JOIN dbo.ChiTietSanPham c ON c.maSanPham = sp.maSanPham
WHERE sp.dangHienThi = 1
  AND NOT EXISTS (SELECT 1 FROM dbo.ChiTietSanPham x
                  WHERE x.maSanPham = sp.maSanPham AND x.trangThai = 'DANG_BAN' AND x.soLuongTon > 0)
ORDER BY sp.maSanPham, c.maChiTietSanPham;
GO

-- BUOC 2: sua cho 2 san pham dang bi (doi ten o dong IN (...) neu can).
-- Quy tac giong TonKhoService.dongBoTrangThai: ton > 0 -> DANG_BAN, ton = 0 -> HET_HANG.
UPDATE c
SET c.trangThai = CASE WHEN c.soLuongTon > 0 THEN 'DANG_BAN' ELSE 'HET_HANG' END,
    c.ngayCapNhat = SYSDATETIME()
FROM dbo.ChiTietSanPham c
JOIN dbo.SanPham sp ON sp.maSanPham = c.maSanPham
WHERE sp.dangHienThi = 1
  AND c.trangThai <> CASE WHEN c.soLuongTon > 0 THEN 'DANG_BAN' ELSE 'HET_HANG' END
  AND sp.tenSanPham IN (N'Bóng thi đấu Franklin X-40 Outdoor (hộp 3 quả)', N'Vợt_Demo');
GO

-- BUOC 3: kiem tra lai (cac bien the cua 2 san pham phai la DANG_BAN neu con ton)
SELECT sp.tenSanPham, c.maHang, c.soLuongTon, c.trangThai
FROM dbo.SanPham sp JOIN dbo.ChiTietSanPham c ON c.maSanPham = sp.maSanPham
WHERE sp.tenSanPham IN (N'Bóng thi đấu Franklin X-40 Outdoor (hộp 3 quả)', N'Vợt_Demo');
GO

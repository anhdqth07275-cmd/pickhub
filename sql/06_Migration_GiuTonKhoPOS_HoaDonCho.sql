/* =====================================================================
   PICKHUB POS - Script bo sung cho:
     (4) DONG BO TRU / HOAN TON KHO THEO THOI GIAN THUC giua gio hang POS va Quan ly san pham
     (5) LUU HOA DON CHO (trangThai = 'CHO_THANH_TOAN')
   CACH CHAY: mo SSMS, CHON DUNG DATABASE (dropdown phia tren) roi Execute ca file. Chay lai nhieu lan van an toan.
   Chay SAU 02_Migration_POS.sql va 03_Migration_ThanhToanChiaDoi.sql, va chay TRUOC khi chay ban Java moi.

   Script nay chi THEM bang moi va NOI RONG 2 rang buoc CHECK cua HoaDon, khong xoa cot / bang / du lieu cu:
   1. Bang GiuHangPos: moi dong = "gio hang (tab hoa don) X dang giu N cai cua bien the Y". Ton kho (ChiTietSanPham.soLuongTon)
      bi tru NGAY khi them vao gio, bang nay ghi nho phan da tru de F5 / gui lai KHONG tru dup va de hoan tra dung so luong.
   2. CK_HoaDon_trangThai: them gia tri CHO_THANH_TOAN (hoa don cho). Script tu doc dinh nghia hien co roi noi them,
      nen khong lam mat cac trang thai cu du file SQL goc co sua.
   3. CK_HoaDon_thanhToanTaiQuay: hoa don tai quay DANG CHO chua co hinh thuc / tien khach dua nen phai duoc bo qua kiem tra nay.
   ===================================================================== */
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- 1. Bang GiuHangPos -------------------------------------------------------
IF OBJECT_ID('dbo.GiuHangPos', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.GiuHangPos (
        maGiuHang          BIGINT       IDENTITY(1,1) NOT NULL,
        khoaGioHang        VARCHAR(40)  NOT NULL,                      -- ma ngau nhien cua 1 tab hoa don tren POS (do trinh duyet tao)
        maNhanVien         BIGINT       NOT NULL,                      -- thu ngan dang giu
        maChiTietSanPham   BIGINT       NOT NULL,                      -- bien the (mat hang) dang giu
        soLuong            INT          NOT NULL,                      -- so luong DA TRU khoi soLuongTon cho gio nay
        ngayTao            DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
        ngayCapNhat        DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT PK_GiuHangPos PRIMARY KEY (maGiuHang),
        CONSTRAINT FK_GiuHangPos_NhanVien FOREIGN KEY (maNhanVien) REFERENCES dbo.NhanVien (maNhanVien),
        CONSTRAINT FK_GiuHangPos_ChiTietSanPham FOREIGN KEY (maChiTietSanPham) REFERENCES dbo.ChiTietSanPham (maChiTietSanPham),
        CONSTRAINT UQ_GiuHangPos_khoa_bienThe UNIQUE (khoaGioHang, maChiTietSanPham),   -- 1 gio chi co 1 dong cho moi bien the
        CONSTRAINT CK_GiuHangPos_soLuong CHECK (soLuong > 0)
    );
END
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_GiuHangPos_nhanVien' AND object_id = OBJECT_ID('dbo.GiuHangPos'))
    CREATE INDEX IX_GiuHangPos_nhanVien ON dbo.GiuHangPos (maNhanVien, khoaGioHang);
GO

-- 2. Cho phep trangThai = 'CHO_THANH_TOAN' o HoaDon ------------------------
--    Doc dinh nghia CHECK hien co roi noi them "OR trangThai = 'CHO_THANH_TOAN'" (giu nguyen cac trang thai cu).
DECLARE @def NVARCHAR(MAX), @sql NVARCHAR(MAX);
SELECT @def = definition FROM sys.check_constraints
WHERE name = 'CK_HoaDon_trangThai' AND parent_object_id = OBJECT_ID('dbo.HoaDon');

IF @def IS NULL
    PRINT N'CANH BAO: khong thay CK_HoaDon_trangThai tren dbo.HoaDon. Neu CHECK trang thai co ten khac, xem danh sach o BUOC 4 va sua tay.';
ELSE IF @def LIKE '%CHO_THANH_TOAN%'
    PRINT N'CK_HoaDon_trangThai da co CHO_THANH_TOAN - bo qua.';
ELSE
BEGIN
    ALTER TABLE dbo.HoaDon DROP CONSTRAINT CK_HoaDon_trangThai;
    SET @sql = N'ALTER TABLE dbo.HoaDon ADD CONSTRAINT CK_HoaDon_trangThai CHECK (' + @def + N' OR trangThai = ''CHO_THANH_TOAN'')';
    EXEC sys.sp_executesql @sql;
    PRINT N'Da them CHO_THANH_TOAN vao CK_HoaDon_trangThai.';
END
GO

-- 3. Hoa don tai quay DANG CHO chua co phuongThucThanhToan / tienKhachDua / tienThua -> bo qua CK_HoaDon_thanhToanTaiQuay
DECLARE @def2 NVARCHAR(MAX), @sql2 NVARCHAR(MAX);
SELECT @def2 = definition FROM sys.check_constraints
WHERE name = 'CK_HoaDon_thanhToanTaiQuay' AND parent_object_id = OBJECT_ID('dbo.HoaDon');

IF @def2 IS NULL
    PRINT N'Khong co CK_HoaDon_thanhToanTaiQuay - bo qua (chay 02_Migration_POS.sql neu chua chay).';
ELSE IF @def2 LIKE '%CHO_THANH_TOAN%'
    PRINT N'CK_HoaDon_thanhToanTaiQuay da bo qua CHO_THANH_TOAN - bo qua.';
ELSE
BEGIN
    ALTER TABLE dbo.HoaDon DROP CONSTRAINT CK_HoaDon_thanhToanTaiQuay;
    SET @sql2 = N'ALTER TABLE dbo.HoaDon ADD CONSTRAINT CK_HoaDon_thanhToanTaiQuay CHECK (trangThai = ''CHO_THANH_TOAN'' OR (' + @def2 + N'))';
    EXEC sys.sp_executesql @sql2;
    PRINT N'Da noi long CK_HoaDon_thanhToanTaiQuay cho hoa don cho.';
END
GO

-- 4. KIEM TRA: liet ke moi CHECK con lai cua HoaDon (de doi chieu neu luu hoa don cho bao loi rang buoc) ----------
SELECT name AS tenRangBuoc, definition AS dinhNghia
FROM sys.check_constraints
WHERE parent_object_id = OBJECT_ID('dbo.HoaDon')
ORDER BY name;
GO

PRINT N'PICKHUB POS: da them bang GiuHangPos va cho phep hoa don CHO_THANH_TOAN.';
GO

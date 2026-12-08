/* =====================================================================
   PICKHUB - Script bo sung THANH VIEN + PHAN HANG + THE TICH DIEM + DOI VOUCHER + POS DA TAB
   CACH CHAY: mo SSMS, CHON DUNG DATABASE (dropdown phia tren) roi Execute ca file. Chay lai nhieu lan van an toan.
   Chay SAU 02 -> 06 va TRUOC khi chay ban Java moi.
   Script chi THEM cot / bang moi, KHONG xoa hay doi cot cu.

   Doi chieu ten trong de bai (tieng Anh) voi CSDL cua nhom (tieng Viet):
     customers.phone / full_name / card_code / total_spent / current_points / tier
        -> KhachHang.soDienThoai / hoTen / maTheTichDiem / tongChiTieu / diemHienTai / hangThanhVien
     vouchers.required_points -> PhieuGiamGia.diemCanDoi
     point_transactions       -> LichSuDiem  (POINT_EARN / POINT_REDEEM_ORDER / POINT_EXCHANGE_VOUCHER)
     tier_history             -> LichSuHang
     voucher wallet           -> ViVoucherKhach
     tier config              -> CauHinhHangThanhVien + CauHinhHeThong (1 diem = bao nhieu dong)
   ===================================================================== */
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- 1. KhachHang: them cot thanh vien ---------------------------------------------
IF COL_LENGTH('dbo.KhachHang', 'maTheTichDiem') IS NULL ALTER TABLE dbo.KhachHang ADD maTheTichDiem VARCHAR(20) NULL;
IF COL_LENGTH('dbo.KhachHang', 'gioiTinh')      IS NULL ALTER TABLE dbo.KhachHang ADD gioiTinh NVARCHAR(10) NULL;
IF COL_LENGTH('dbo.KhachHang', 'ghiChu')        IS NULL ALTER TABLE dbo.KhachHang ADD ghiChu NVARCHAR(500) NULL;
IF COL_LENGTH('dbo.KhachHang', 'tongChiTieu')   IS NULL ALTER TABLE dbo.KhachHang ADD tongChiTieu DECIMAL(14,0) NOT NULL CONSTRAINT DF_KhachHang_tongChiTieu DEFAULT 0;
IF COL_LENGTH('dbo.KhachHang', 'diemHienTai')   IS NULL ALTER TABLE dbo.KhachHang ADD diemHienTai INT NOT NULL CONSTRAINT DF_KhachHang_diemHienTai DEFAULT 0;
IF COL_LENGTH('dbo.KhachHang', 'hangThanhVien') IS NULL ALTER TABLE dbo.KhachHang ADD hangThanhVien VARCHAR(10) NOT NULL CONSTRAINT DF_KhachHang_hang DEFAULT 'STANDARD';
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_KhachHang_hang')
    ALTER TABLE dbo.KhachHang ADD CONSTRAINT CK_KhachHang_hang CHECK (hangThanhVien IN ('STANDARD','SILVER','VIP','VVIP'));
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_KhachHang_diem')
    ALTER TABLE dbo.KhachHang ADD CONSTRAINT CK_KhachHang_diem CHECK (diemHienTai >= 0 AND tongChiTieu >= 0);   -- chong am diem o muc CSDL
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_KhachHang_maTheTichDiem')
    CREATE UNIQUE INDEX UX_KhachHang_maTheTichDiem ON dbo.KhachHang (maTheTichDiem) WHERE maTheTichDiem IS NOT NULL;
GO

-- 2. Cau hinh hang thanh vien (admin sua duoc tren man hinh Cai dat tich diem) -----
IF OBJECT_ID('dbo.CauHinhHangThanhVien', 'U') IS NULL
CREATE TABLE dbo.CauHinhHangThanhVien (
    hang           VARCHAR(10)   NOT NULL,
    tenHang        NVARCHAR(30)  NOT NULL,
    tongChiTieuTu  DECIMAL(14,0) NOT NULL,          -- moc chi tieu TOI THIEU de dat hang nay
    tyLeTichDiem   DECIMAL(5,2)  NOT NULL,          -- % tich diem tren so tien thuc tra
    thuTu          INT           NOT NULL,
    CONSTRAINT PK_CauHinhHangThanhVien PRIMARY KEY (hang),
    CONSTRAINT CK_CauHinhHang_hang CHECK (hang IN ('STANDARD','SILVER','VIP','VVIP')),
    CONSTRAINT CK_CauHinhHang_gia_tri CHECK (tongChiTieuTu >= 0 AND tyLeTichDiem >= 0 AND tyLeTichDiem <= 100)
);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.CauHinhHangThanhVien)
    INSERT INTO dbo.CauHinhHangThanhVien (hang, tenHang, tongChiTieuTu, tyLeTichDiem, thuTu) VALUES
        ('STANDARD', N'Thường', 0,        1, 1),
        ('SILVER',   N'Bạc',    5000000,  2, 2),
        ('VIP',      N'VIP',    15000000, 3, 3),
        ('VVIP',     N'VVIP',   50000000, 5, 4);
GO

-- 3. Cau hinh chung (khoa - gia tri) ---------------------------------------------
IF OBJECT_ID('dbo.CauHinhHeThong', 'U') IS NULL
CREATE TABLE dbo.CauHinhHeThong (
    khoa   VARCHAR(50)   NOT NULL,
    giaTri NVARCHAR(100) NOT NULL,
    moTa   NVARCHAR(200) NULL,
    CONSTRAINT PK_CauHinhHeThong PRIMARY KEY (khoa)
);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.CauHinhHeThong WHERE khoa = 'GIA_TRI_1_DIEM')
    INSERT INTO dbo.CauHinhHeThong (khoa, giaTri, moTa) VALUES ('GIA_TRI_1_DIEM', '1000', N'1 điểm tích lũy quy đổi được bao nhiêu đồng');
GO

-- 4. PhieuGiamGia: so diem can de doi voucher -------------------------------------
IF COL_LENGTH('dbo.PhieuGiamGia', 'diemCanDoi') IS NULL ALTER TABLE dbo.PhieuGiamGia ADD diemCanDoi INT NULL;   -- NULL hoac 0 = khong doi bang diem
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_PGG_diemCanDoi')
    ALTER TABLE dbo.PhieuGiamGia ADD CONSTRAINT CK_PGG_diemCanDoi CHECK (diemCanDoi IS NULL OR diemCanDoi >= 0);
GO

-- 5. HoaDon: tach ro cac khoan giam + diem ------------------------------------------
--    Quy uoc: soTienGiam (cot cu) = tienGiamVoucher + tienGiamDiem, tongTien = tamTinh - soTienGiam  => CHECK CK_HoaDon_tien van dung.
--    tongTien chinh la "so tien thuc tra" (final_amount).
IF COL_LENGTH('dbo.HoaDon', 'diemSuDung')      IS NULL ALTER TABLE dbo.HoaDon ADD diemSuDung INT NOT NULL CONSTRAINT DF_HoaDon_diemSuDung DEFAULT 0;
IF COL_LENGTH('dbo.HoaDon', 'tienGiamVoucher') IS NULL ALTER TABLE dbo.HoaDon ADD tienGiamVoucher DECIMAL(12,0) NOT NULL CONSTRAINT DF_HoaDon_tienGiamVoucher DEFAULT 0;
IF COL_LENGTH('dbo.HoaDon', 'tienGiamDiem')    IS NULL ALTER TABLE dbo.HoaDon ADD tienGiamDiem DECIMAL(12,0) NOT NULL CONSTRAINT DF_HoaDon_tienGiamDiem DEFAULT 0;
IF COL_LENGTH('dbo.HoaDon', 'diemCong')        IS NULL ALTER TABLE dbo.HoaDon ADD diemCong INT NOT NULL CONSTRAINT DF_HoaDon_diemCong DEFAULT 0;
IF COL_LENGTH('dbo.HoaDon', 'hangLucMua')      IS NULL ALTER TABLE dbo.HoaDon ADD hangLucMua VARCHAR(10) NULL;
GO
-- hoa don cu: toan bo soTienGiam la giam tu voucher
UPDATE dbo.HoaDon SET tienGiamVoucher = soTienGiam WHERE soTienGiam > 0 AND tienGiamVoucher = 0 AND tienGiamDiem = 0;
GO

-- 6. Lich su bien dong diem ---------------------------------------------------------
IF OBJECT_ID('dbo.LichSuDiem', 'U') IS NULL
CREATE TABLE dbo.LichSuDiem (
    maLichSuDiem     BIGINT        IDENTITY(1,1) NOT NULL,
    maKhachHang      BIGINT        NOT NULL,
    loai             VARCHAR(30)   NOT NULL,           -- POINT_EARN | POINT_REDEEM_ORDER | POINT_EXCHANGE_VOUCHER
    soDiem           INT           NOT NULL,           -- cong (+) hoac tru (-)
    diemSauGiaoDich  INT           NOT NULL,
    maHoaDon         BIGINT        NULL,
    maPhieuGiamGia   BIGINT        NULL,
    ghiChu           NVARCHAR(255) NULL,
    ngayTao          DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT PK_LichSuDiem PRIMARY KEY (maLichSuDiem),
    CONSTRAINT FK_LichSuDiem_KhachHang FOREIGN KEY (maKhachHang) REFERENCES dbo.KhachHang (maKhachHang),
    CONSTRAINT FK_LichSuDiem_HoaDon FOREIGN KEY (maHoaDon) REFERENCES dbo.HoaDon (maHoaDon),
    CONSTRAINT FK_LichSuDiem_Phieu FOREIGN KEY (maPhieuGiamGia) REFERENCES dbo.PhieuGiamGia (maPhieuGiamGia),
    CONSTRAINT CK_LichSuDiem_loai CHECK (loai IN ('POINT_EARN','POINT_REDEEM_ORDER','POINT_EXCHANGE_VOUCHER')),
    CONSTRAINT CK_LichSuDiem_so CHECK (soDiem <> 0 AND diemSauGiaoDich >= 0)
);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_LichSuDiem_khach')
    CREATE INDEX IX_LichSuDiem_khach ON dbo.LichSuDiem (maKhachHang, ngayTao DESC);
GO

-- 7. Lich su thang hang ---------------------------------------------------------------
IF OBJECT_ID('dbo.LichSuHang', 'U') IS NULL
CREATE TABLE dbo.LichSuHang (
    maLichSuHang      BIGINT        IDENTITY(1,1) NOT NULL,
    maKhachHang       BIGINT        NOT NULL,
    tuHang            VARCHAR(10)   NOT NULL,
    denHang           VARCHAR(10)   NOT NULL,
    tongChiTieuLucDo  DECIMAL(14,0) NOT NULL,
    maHoaDon          BIGINT        NULL,
    ngayTao           DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT PK_LichSuHang PRIMARY KEY (maLichSuHang),
    CONSTRAINT FK_LichSuHang_KhachHang FOREIGN KEY (maKhachHang) REFERENCES dbo.KhachHang (maKhachHang),
    CONSTRAINT FK_LichSuHang_HoaDon FOREIGN KEY (maHoaDon) REFERENCES dbo.HoaDon (maHoaDon)
);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_LichSuHang_khach')
    CREATE INDEX IX_LichSuHang_khach ON dbo.LichSuHang (maKhachHang, ngayTao DESC);
GO

-- 8. Vi voucher cua khach (voucher da doi bang diem, chua dung) --------------------
IF OBJECT_ID('dbo.ViVoucherKhach', 'U') IS NULL
CREATE TABLE dbo.ViVoucherKhach (
    maViVoucher     BIGINT       IDENTITY(1,1) NOT NULL,
    maKhachHang     BIGINT       NOT NULL,
    maPhieuGiamGia  BIGINT       NOT NULL,
    diemDaDung      INT          NOT NULL,
    trangThai       VARCHAR(10)  NOT NULL DEFAULT 'CHUA_DUNG',
    ngayDoi         DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    ngaySuDung      DATETIME2(0) NULL,
    maHoaDon        BIGINT       NULL,
    ngayTao         DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    ngayCapNhat     DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT PK_ViVoucherKhach PRIMARY KEY (maViVoucher),
    CONSTRAINT FK_ViVoucher_KhachHang FOREIGN KEY (maKhachHang) REFERENCES dbo.KhachHang (maKhachHang),
    CONSTRAINT FK_ViVoucher_Phieu FOREIGN KEY (maPhieuGiamGia) REFERENCES dbo.PhieuGiamGia (maPhieuGiamGia),
    CONSTRAINT FK_ViVoucher_HoaDon FOREIGN KEY (maHoaDon) REFERENCES dbo.HoaDon (maHoaDon),
    CONSTRAINT CK_ViVoucher_trangThai CHECK (trangThai IN ('CHUA_DUNG','DA_DUNG')),
    CONSTRAINT CK_ViVoucher_diem CHECK (diemDaDung > 0)
);
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_ViVoucher_khach')
    CREATE INDEX IX_ViVoucher_khach ON dbo.ViVoucherKhach (maKhachHang, trangThai);
GO

-- 9. Du lieu cu: ma the + tong chi tieu + hang cho khach da co (bo qua khach le tai quay) ----------
UPDATE dbo.KhachHang SET maTheTichDiem = 'PH' + RIGHT('00000000' + CAST(maKhachHang AS VARCHAR(20)), 8)
WHERE maTheTichDiem IS NULL AND thuDienTu <> 'khachle@pickhub.local';
GO
UPDATE k SET tongChiTieu = ISNULL(x.tong, 0)
FROM dbo.KhachHang k
OUTER APPLY (SELECT SUM(h.tongTien) AS tong FROM dbo.HoaDon h WHERE h.maKhachHang = k.maKhachHang AND h.trangThai = 'HOAN_THANH') x
WHERE k.thuDienTu <> 'khachle@pickhub.local' AND k.tongChiTieu = 0;
GO
UPDATE k SET hangThanhVien = ISNULL((SELECT TOP 1 c.hang FROM dbo.CauHinhHangThanhVien c WHERE c.tongChiTieuTu <= k.tongChiTieu ORDER BY c.tongChiTieuTu DESC), 'STANDARD')
FROM dbo.KhachHang k
WHERE k.thuDienTu <> 'khachle@pickhub.local';
GO

-- 10. Dat 1 voucher mau co the doi bang diem (khong bat buoc, xoa neu khong can) --------------------
IF NOT EXISTS (SELECT 1 FROM dbo.PhieuGiamGia WHERE maGiamGia = 'DOIDIEM50K')
    INSERT INTO dbo.PhieuGiamGia (maGiamGia, tenPhieu, loaiGiam, giaTriGiam, giamToiDa, giaTriDonToiThieu, gioiHanSuDung, soLanDaSuDung, gioiHanMoiNguoi, ngayBatDau, ngayKetThuc, trangThai, diemCanDoi, ngayTao, ngayCapNhat)
    VALUES ('DOIDIEM50K', N'Đổi 50 điểm lấy voucher 50.000đ', 'SO_TIEN', 50000, NULL, 300000, NULL, 0, 99, '2026-01-01T00:00:00', '2030-12-31T23:59:59', 'DANG_CHAY', 50, SYSDATETIME(), SYSDATETIME());
GO

PRINT N'PICKHUB: da them thanh vien / the tich diem / doi voucher / lich su diem + hang.';
GO

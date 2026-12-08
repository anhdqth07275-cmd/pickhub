USE PickHub;
GO
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- 1. Bảng ca bán hàng
IF OBJECT_ID('dbo.CaBanHang', 'U') IS NULL
CREATE TABLE dbo.CaBanHang (
                               maCaBanHang      BIGINT        IDENTITY(1,1) NOT NULL,
                               maNhanVien       BIGINT        NOT NULL,                 -- thu ngân mở ca
                               tienDauCa        DECIMAL(12,0) NOT NULL,
                               tongDoanhThu     DECIMAL(12,0) NOT NULL DEFAULT 0,
                               tongTienMat      DECIMAL(12,0) NOT NULL DEFAULT 0,
                               tongChuyenKhoan  DECIMAL(12,0) NOT NULL DEFAULT 0,       -- gồm cả thanh toán thẻ
                               tongThu          DECIMAL(12,0) NOT NULL DEFAULT 0,
                               tongChi          DECIMAL(12,0) NOT NULL DEFAULT 0,
                               tienDuKien       DECIMAL(12,0) NULL,
                               tienThucTe       DECIMAL(12,0) NULL,
                               chenhLech        DECIMAL(12,0) NULL,                     -- thực tế - dự kiến
                               trangThai        VARCHAR(10)   NOT NULL DEFAULT 'MO',    -- MO | DONG
                               ghiChu           NVARCHAR(500) NULL,
                               maNguoiDong      BIGINT        NULL,                     -- khác maNhanVien nếu quản lý đóng cưỡng bức
                               ngayMoCa         DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
                               ngayDongCa       DATETIME2(0)  NULL,
                               ngayTao          DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
                               ngayCapNhat      DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
                               CONSTRAINT PK_CaBanHang PRIMARY KEY (maCaBanHang),
                               CONSTRAINT FK_CaBanHang_NhanVien FOREIGN KEY (maNhanVien) REFERENCES dbo.NhanVien (maNhanVien),
                               CONSTRAINT FK_CaBanHang_NguoiDong FOREIGN KEY (maNguoiDong) REFERENCES dbo.NhanVien (maNhanVien),
                               CONSTRAINT CK_CaBanHang_trangThai CHECK (trangThai IN ('MO','DONG')),
                               CONSTRAINT CK_CaBanHang_tienDauCa CHECK (tienDauCa >= 0),
                               CONSTRAINT CK_CaBanHang_dong CHECK (trangThai = 'MO'
                                   OR (ngayDongCa IS NOT NULL AND tienThucTe IS NOT NULL AND tienDuKien IS NOT NULL AND maNguoiDong IS NOT NULL))
);
GO

-- mỗi nhân viên chỉ có tối đa 1 ca đang mở
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_CaBanHang_dangMo')
    CREATE UNIQUE INDEX UX_CaBanHang_dangMo ON dbo.CaBanHang (maNhanVien) WHERE trangThai = 'MO';
GO

-- 2. Bảng phiếu thu / chi tại két
IF OBJECT_ID('dbo.PhieuThuChi', 'U') IS NULL
CREATE TABLE dbo.PhieuThuChi (
                                 maPhieuThuChi  BIGINT        IDENTITY(1,1) NOT NULL,
                                 maCaBanHang    BIGINT        NOT NULL,
                                 loai           VARCHAR(5)    NOT NULL,                   -- THU | CHI
                                 soTien         DECIMAL(12,0) NOT NULL,
                                 lyDo           NVARCHAR(255) NOT NULL,
                                 maNguoiTao     BIGINT        NOT NULL,
                                 ngayTao        DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
                                 CONSTRAINT PK_PhieuThuChi PRIMARY KEY (maPhieuThuChi),
                                 CONSTRAINT FK_PhieuThuChi_Ca FOREIGN KEY (maCaBanHang) REFERENCES dbo.CaBanHang (maCaBanHang),
                                 CONSTRAINT FK_PhieuThuChi_NhanVien FOREIGN KEY (maNguoiTao) REFERENCES dbo.NhanVien (maNhanVien),
                                 CONSTRAINT CK_PhieuThuChi_loai CHECK (loai IN ('THU','CHI')),
                                 CONSTRAINT CK_PhieuThuChi_soTien CHECK (soTien > 0)
);
GO

-- 3. HoaDon thêm cột maCaBanHang (chỉ THÊM, không đổi cột cũ)
IF COL_LENGTH('dbo.HoaDon', 'maCaBanHang') IS NULL
ALTER TABLE dbo.HoaDon ADD maCaBanHang BIGINT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = 'FK_HoaDon_CaBanHang')
ALTER TABLE dbo.HoaDon ADD CONSTRAINT FK_HoaDon_CaBanHang FOREIGN KEY (maCaBanHang) REFERENCES dbo.CaBanHang (maCaBanHang);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_HoaDon_CaBanHang')
    CREATE INDEX IX_HoaDon_CaBanHang ON dbo.HoaDon (maCaBanHang);
GO
PRINT N'PICKHUB: da them CaBanHang, PhieuThuChi, HoaDon.maCaBanHang.';
GO
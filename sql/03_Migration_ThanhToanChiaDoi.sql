/* =====================================================================
   PICKHUB POS - Script bo sung THANH TOAN HOP NHAT (CHIA DOI)
   Chay SAU khi da co bang HoaDon (co cot kenhBan / phuongThucThanhToan / tienKhachDua / tienThua cua 02_Migration_POS.sql).
   Chay lai nhieu lan van an toan.
   CACH CHAY: mo SSMS, CHON DUNG DATABASE CUA BAN (o dropdown phia tren) roi bam Execute ca file nay.
   (Neu khong chay file nay, bam HOAN TAT thanh toan se bao "Loi he thong khi luu hoa don".)

   Vi sao can sua CSDL: bang HoaDon chi co 1 cot phuongThucThanhToan nen khong luu duoc
   "500.000 tien mat + 1.000.000 chuyen khoan + 300.000 the" tren cung 1 hoa don.
   Script nay:
   (1) them bang ChiTietThanhToanHoaDon: moi dong = 1 hinh thuc khach da tra cho hoa don,
   (2) cho phep HoaDon.phuongThucThanhToan = 'NHIEU_HINH_THUC' (hoa don tra bang tu 2 hinh thuc tro len),
   (3) tao dong thanh toan cho cac hoa don tai quay cu (de in lai hoa don cu van dung).
   Script chi THEM, khong xoa cot / bang cu.
   ===================================================================== */
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- 1. Bang ChiTietThanhToanHoaDon -----------------------------------------
IF OBJECT_ID('dbo.ChiTietThanhToanHoaDon', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.ChiTietThanhToanHoaDon (
        maChiTietThanhToan  BIGINT        IDENTITY(1,1) NOT NULL,
        maHoaDon            BIGINT        NOT NULL,
        phuongThuc          VARCHAR(20)   NOT NULL,                     -- TIEN_MAT | CHUYEN_KHOAN | THE
        soTien              DECIMAL(12,0) NOT NULL,                     -- so tien TINH VAO hoa don (tien mat: da tru tien thua)
        tienKhachDua        DECIMAL(12,0) NULL,                         -- chi dung cho TIEN_MAT: so tien khach dua thuc te
        maThamChieu         NVARCHAR(50)  NULL,                         -- ma giao dich chuyen khoan / 4 so cuoi the (khong bat buoc)
        ngayTao             DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
        ngayCapNhat         DATETIME2(0)  NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT PK_ChiTietThanhToanHoaDon PRIMARY KEY (maChiTietThanhToan),
        CONSTRAINT FK_CTTT_HoaDon FOREIGN KEY (maHoaDon) REFERENCES dbo.HoaDon (maHoaDon) ON DELETE CASCADE,
        CONSTRAINT UQ_CTTT_hoaDon_phuongThuc UNIQUE (maHoaDon, phuongThuc),      -- 1 hoa don moi hinh thuc toi da 1 dong
        CONSTRAINT CK_CTTT_phuongThuc CHECK (phuongThuc IN ('TIEN_MAT', 'CHUYEN_KHOAN', 'THE')),
        CONSTRAINT CK_CTTT_soTien CHECK (soTien > 0),
        CONSTRAINT CK_CTTT_tienKhachDua CHECK (tienKhachDua IS NULL OR tienKhachDua >= soTien)
    );
END
GO

-- 2. Cho phep gia tri NHIEU_HINH_THUC o HoaDon (xoa rang buoc cu, tao lai)
IF EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_HoaDon_phuongThucThanhToan')
    ALTER TABLE dbo.HoaDon DROP CONSTRAINT CK_HoaDon_phuongThucThanhToan;
GO
ALTER TABLE dbo.HoaDon ADD CONSTRAINT CK_HoaDon_phuongThucThanhToan CHECK (
    phuongThucThanhToan IS NULL OR phuongThucThanhToan IN ('TIEN_MAT', 'CHUYEN_KHOAN', 'THE', 'NHIEU_HINH_THUC'));
GO

-- 3. Chuyen du lieu cu: moi hoa don tai quay da co 1 hinh thuc -> tao 1 dong thanh toan tuong ung
INSERT INTO dbo.ChiTietThanhToanHoaDon (maHoaDon, phuongThuc, soTien, tienKhachDua, ngayTao, ngayCapNhat)
SELECT h.maHoaDon, h.phuongThucThanhToan, h.tongTien,
       CASE WHEN h.phuongThucThanhToan = 'TIEN_MAT' THEN h.tienKhachDua END,
       h.ngayDatHang, h.ngayDatHang
FROM dbo.HoaDon h
WHERE h.kenhBan = 'TAI_QUAY'
  AND h.phuongThucThanhToan IN ('TIEN_MAT', 'CHUYEN_KHOAN', 'THE')
  AND h.tongTien > 0
  AND NOT EXISTS (SELECT 1 FROM dbo.ChiTietThanhToanHoaDon t WHERE t.maHoaDon = h.maHoaDon);
GO

PRINT N'PICKHUB POS: da them bang ChiTietThanhToanHoaDon (thanh toan chia doi).';
GO

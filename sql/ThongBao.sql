/* =====================================================================
   PICKHUB - Bang THONGBAO (thong bao cho khu vuc admin)
   Chay trong SSMS tren CSDL PickHub. Chay lai nhieu lan van an toan.
   ===================================================================== */
USE PickHub;
GO
SET QUOTED_IDENTIFIER ON;  -- can cho chi muc co dieu kien WHERE
SET ANSI_NULLS ON;
GO

IF OBJECT_ID('dbo.ThongBao', 'U') IS NULL
CREATE TABLE dbo.ThongBao (
    maThongBao    BIGINT         IDENTITY(1,1) NOT NULL,
    loaiThongBao  VARCHAR(30)    NOT NULL DEFAULT 'DON_HANG_MOI',   -- sau nay: HET_HANG, DAT_SAN...
    tieuDe        NVARCHAR(150)  NOT NULL,
    noiDung       NVARCHAR(500)  NULL,
    maHoaDon      BIGINT         NULL,
    maTraCuu      VARCHAR(20)    NULL,
    kenhBan       VARCHAR(10)    NULL,                               -- TAI_QUAY | ONLINE
    tongTien      DECIMAL(12,0)  NULL,
    duongDan      VARCHAR(255)   NULL,                               -- link tuong doi, vi du /wp-admin/don-hang/chi-tiet?id=12
    daDoc         BIT            NOT NULL DEFAULT 0,
    thoiGianTao   DATETIME2(0)   NOT NULL DEFAULT SYSDATETIME(),     -- chinh xac toi giay
    CONSTRAINT PK_ThongBao PRIMARY KEY (maThongBao),
    CONSTRAINT FK_ThongBao_HoaDon FOREIGN KEY (maHoaDon) REFERENCES dbo.HoaDon (maHoaDon),
    CONSTRAINT CK_ThongBao_kenhBan CHECK (kenhBan IS NULL OR kenhBan IN ('TAI_QUAY','ONLINE'))
);
GO

-- danh sach moi nhat + dem chua doc
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'IX_ThongBao_daDoc_thoiGian')
    CREATE INDEX IX_ThongBao_daDoc_thoiGian ON dbo.ThongBao (daDoc, thoiGianTao DESC);
-- moi hoa don chi co 1 thong bao moi loai (chong tao trung khi bam thanh toan 2 lan)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_ThongBao_hoaDon_loai')
    CREATE UNIQUE INDEX UX_ThongBao_hoaDon_loai ON dbo.ThongBao (maHoaDon, loaiThongBao) WHERE maHoaDon IS NOT NULL;
GO

/* Thu nhanh (xoa dau chu thich de chay): tao 1 thong bao mau cho hoa don so 1
INSERT INTO dbo.ThongBao (tieuDe, noiDung, maHoaDon, maTraCuu, kenhBan, tongTien, duongDan)
VALUES (N'Đơn hàng mới', N'Thử nghiệm', 1, 'HD2601140001', 'TAI_QUAY', 4322500, '/wp-admin/don-hang/chi-tiet?id=1');
*/

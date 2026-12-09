/* =====================================================================
   PICKHUB - Script bo sung CHI TIET CA BAN HANG (tien nhan / tien thua / the / thu chi khac)
   CACH CHAY: mo SSMS, CHON DUNG DATABASE (dropdown phia tren) roi Execute ca file. Chay lai nhieu lan van an toan.
   Chay SAU 08_Migration_CaBanHang.sql va TRUOC khi chay ban Java moi.
   Script chi THEM cot, KHONG xoa / doi cot cu.

   CaBanHang them cac cot "chup lai" luc chot ca (de doi chieu ket thuc te va tra cuu ve sau):
     tongTienNhan  : tong tien MAT khach dua (chua tru tien thua)
     tongTienThua  : tong tien thua da tra lai khach
     tongThe       : doanh thu quet the (nam trong tongChuyenKhoan, tach rieng de bao cao)
     tongThuKhac / tongChiKhac : phieu thu / chi KHONG phai tien mat (chuyen khoan, the) - khong anh huong ket
   PhieuThuChi them phuongThuc (TIEN_MAT | CHUYEN_KHOAN | THE), phieu cu mac dinh TIEN_MAT.
   ===================================================================== */
USE PickHub;
GO
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- 1. CaBanHang: them cot
IF COL_LENGTH('dbo.CaBanHang', 'tongTienNhan') IS NULL ALTER TABLE dbo.CaBanHang ADD tongTienNhan DECIMAL(12,0) NOT NULL CONSTRAINT DF_CaBanHang_tongTienNhan DEFAULT 0;
IF COL_LENGTH('dbo.CaBanHang', 'tongTienThua') IS NULL ALTER TABLE dbo.CaBanHang ADD tongTienThua DECIMAL(12,0) NOT NULL CONSTRAINT DF_CaBanHang_tongTienThua DEFAULT 0;
IF COL_LENGTH('dbo.CaBanHang', 'tongThe')      IS NULL ALTER TABLE dbo.CaBanHang ADD tongThe      DECIMAL(12,0) NOT NULL CONSTRAINT DF_CaBanHang_tongThe DEFAULT 0;
IF COL_LENGTH('dbo.CaBanHang', 'tongThuKhac')  IS NULL ALTER TABLE dbo.CaBanHang ADD tongThuKhac  DECIMAL(12,0) NOT NULL CONSTRAINT DF_CaBanHang_tongThuKhac DEFAULT 0;
IF COL_LENGTH('dbo.CaBanHang', 'tongChiKhac')  IS NULL ALTER TABLE dbo.CaBanHang ADD tongChiKhac  DECIMAL(12,0) NOT NULL CONSTRAINT DF_CaBanHang_tongChiKhac DEFAULT 0;
GO

-- 2. PhieuThuChi: phuong thuc / dong tien
IF COL_LENGTH('dbo.PhieuThuChi', 'phuongThuc') IS NULL ALTER TABLE dbo.PhieuThuChi ADD phuongThuc VARCHAR(20) NOT NULL CONSTRAINT DF_PhieuThuChi_phuongThuc DEFAULT 'TIEN_MAT';
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_PhieuThuChi_phuongThuc')
    ALTER TABLE dbo.PhieuThuChi ADD CONSTRAINT CK_PhieuThuChi_phuongThuc CHECK (phuongThuc IN ('TIEN_MAT', 'CHUYEN_KHOAN', 'THE'));
GO

-- 3. Dien san du lieu cho cac ca DA DONG truoc day (tinh lai tu hoa don de xem chi tiet / bao cao khong bi 0)
UPDATE c SET
    c.tongTienThua = ISNULL((SELECT SUM(h.tienThua) FROM dbo.HoaDon h
                             WHERE h.maCaBanHang = c.maCaBanHang AND h.kenhBan = 'TAI_QUAY' AND h.trangThai = 'HOAN_THANH' AND h.tienThua > 0), 0),
    c.tongThe = ISNULL((SELECT SUM(t.soTien) FROM dbo.ChiTietThanhToanHoaDon t JOIN dbo.HoaDon h ON h.maHoaDon = t.maHoaDon
                        WHERE h.maCaBanHang = c.maCaBanHang AND h.kenhBan = 'TAI_QUAY' AND h.trangThai = 'HOAN_THANH' AND t.phuongThuc = 'THE'), 0)
FROM dbo.CaBanHang c
WHERE c.trangThai = 'DONG' AND c.tongTienNhan = 0 AND c.tongTienThua = 0 AND c.tongThe = 0;
GO
-- tien mat khach dua = doanh thu tien mat (da tru thua) + tien thua
UPDATE dbo.CaBanHang SET tongTienNhan = tongTienMat + tongTienThua WHERE trangThai = 'DONG' AND tongTienNhan = 0;
GO

PRINT N'PICKHUB: da them chi tiet ca ban hang (tongTienNhan, tongTienThua, tongThe, tongThuKhac, tongChiKhac, PhieuThuChi.phuongThuc).';
GO

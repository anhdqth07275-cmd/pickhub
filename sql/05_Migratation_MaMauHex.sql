/* =====================================================================
   PICKHUB - Script bo sung MA MAU HEX cho MauSac (chay lai nhieu lan van an toan)
   CACH CHAY: mo SSMS, CHON DUNG DATABASE (dropdown phia tren) roi Execute ca file.
   Chay TRUOC khi chay ban Java moi.
   KHONG xoa cot maVietTat cu (ma hang cu van dung); code Java moi khong dung cot do nua.
   ===================================================================== */
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- 1. Them cot (VARCHAR(7) vua du chuoi #RRGGBB)
IF COL_LENGTH('dbo.MauSac', 'maHex') IS NULL
ALTER TABLE dbo.MauSac ADD maHex VARCHAR(7) NULL;
GO

-- 2. Dien san hex cho cac mau mau (mau nao ten khac se duoc liet ke o cuoi file de nhap tay tren giao dien)
UPDATE dbo.MauSac SET maHex = '#000000' WHERE maHex IS NULL AND tenMauSac = N'Đen';
UPDATE dbo.MauSac SET maHex = '#FFFFFF' WHERE maHex IS NULL AND tenMauSac = N'Trắng';
UPDATE dbo.MauSac SET maHex = '#FF0000' WHERE maHex IS NULL AND tenMauSac = N'Đỏ';
UPDATE dbo.MauSac SET maHex = '#0000FF' WHERE maHex IS NULL AND tenMauSac = N'Xanh dương';
UPDATE dbo.MauSac SET maHex = '#008000' WHERE maHex IS NULL AND tenMauSac = N'Xanh lá';
UPDATE dbo.MauSac SET maHex = '#FFFF00' WHERE maHex IS NULL AND tenMauSac = N'Vàng';
UPDATE dbo.MauSac SET maHex = '#FFA500' WHERE maHex IS NULL AND tenMauSac = N'Cam';
UPDATE dbo.MauSac SET maHex = '#FFC0CB' WHERE maHex IS NULL AND tenMauSac = N'Hồng';
UPDATE dbo.MauSac SET maHex = '#800080' WHERE maHex IS NULL AND tenMauSac = N'Tím';
UPDATE dbo.MauSac SET maHex = '#808080' WHERE maHex IS NULL AND tenMauSac = N'Xám';
UPDATE dbo.MauSac SET maHex = '#39FF14' WHERE maHex IS NULL AND tenMauSac = N'Xanh neon';
UPDATE dbo.MauSac SET maHex = '#C0C0C0' WHERE maHex IS NULL AND tenMauSac = N'Bạc';
GO

-- 3. Rang buoc: dung dinh dang #RRGGBB (so sanh BIN de phan biet hoa / thuong, pattern 7 ky tu nen vua kiem tra do dai)
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_MauSac_maHex')
ALTER TABLE dbo.MauSac ADD CONSTRAINT CK_MauSac_maHex CHECK (
        maHex IS NULL
        OR maHex COLLATE Latin1_General_BIN LIKE '#[0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F][0-9A-F]');
GO

-- 4. Unique (filtered de cho phep nhieu dong NULL)
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_MauSac_maHex')
    CREATE UNIQUE INDEX UX_MauSac_maHex ON dbo.MauSac (maHex) WHERE maHex IS NOT NULL;
GO

-- 5. Bao cao: mau nao con thieu hex thi vao Thuoc tinh san pham > Mau sac de nhap
SELECT N'Mau chua co ma Hex' AS canXuLy, maMauSac AS id, tenMauSac AS ten FROM dbo.MauSac WHERE maHex IS NULL;
GO

PRINT N'PICKHUB: da them MauSac.maHex.';
GO
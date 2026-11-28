/* =====================================================================
   PICKHUB - Script bo sung MA SAN PHAM + MA VIET TAT MAU (de tu sinh ma hang bien the)
   Chay lai nhieu lan van an toan. Chay TRUOC khi chay ban Java moi.
   CACH CHAY: mo SSMS, CHON DUNG DATABASE (o dropdown phia tren) roi Execute ca file.

   Quy uoc ma hang (do nhom truong yeu cau):
       [Ma san pham cha] - [Ma mau] - [Khoi luong]G - [Chu vi]      VD: JOL-PER-BK-240G-4375
   Script nay:
   (1) them SanPham.maVietTat (ma san pham cha, VD JOL-PER) va MauSac.maVietTat (VD BK) - cho phep NULL,
   (2) them UNIQUE (chi tren gia tri khac NULL) + CHECK dinh dang,
   (3) dien san ma mau cho cac mau dang co,
   (4) dien san ma san pham bang cach TACH nguoc tu ma hang dang co (JOL-PER-BK-240G-4375 -> JOL-PER),
   (5) in ra nhung san pham / mau con thieu ma de nhap tay trong giao dien.
   KHONG doi ma hang (ChiTietSanPham.maHang) da co.
   ===================================================================== */
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;
GO

-- 1. Them cot ---------------------------------------------------------------
IF COL_LENGTH('dbo.SanPham', 'maVietTat') IS NULL
    ALTER TABLE dbo.SanPham ADD maVietTat VARCHAR(30) NULL;
IF COL_LENGTH('dbo.MauSac', 'maVietTat') IS NULL
    ALTER TABLE dbo.MauSac ADD maVietTat VARCHAR(10) NULL;
GO

-- 2. Rang buoc (nam sau GO de cot da ton tai) --------------------------------
-- SQL Server: UNIQUE thuong chi cho 1 gia tri NULL => dung filtered unique index
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_SanPham_maVietTat')
    CREATE UNIQUE INDEX UX_SanPham_maVietTat ON dbo.SanPham (maVietTat) WHERE maVietTat IS NOT NULL;
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'UX_MauSac_maVietTat')
    CREATE UNIQUE INDEX UX_MauSac_maVietTat ON dbo.MauSac (maVietTat) WHERE maVietTat IS NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_SanPham_maVietTat')
    ALTER TABLE dbo.SanPham ADD CONSTRAINT CK_SanPham_maVietTat CHECK (
        maVietTat IS NULL OR (maVietTat COLLATE Latin1_General_BIN NOT LIKE '%[^A-Z0-9-]%'
                              AND maVietTat NOT LIKE '-%' AND maVietTat NOT LIKE '%-' AND maVietTat NOT LIKE '%--%'));
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_MauSac_maVietTat')
    ALTER TABLE dbo.MauSac ADD CONSTRAINT CK_MauSac_maVietTat CHECK (
        maVietTat IS NULL OR maVietTat COLLATE Latin1_General_BIN NOT LIKE '%[^A-Z0-9]%');
GO

-- 3. Dien san ma viet tat cho cac mau dang co (BK, BL, RD, SV, OR, GR lay tu ma hang dang dung;
--    cac mau con lai la de xuat - doi o man hinh Thuoc tinh san pham neu nhom truong muon ma khac)
UPDATE dbo.MauSac SET maVietTat = 'BK' WHERE maVietTat IS NULL AND tenMauSac = N'Đen'        AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'BK');
UPDATE dbo.MauSac SET maVietTat = 'WH' WHERE maVietTat IS NULL AND tenMauSac = N'Trắng'      AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'WH');
UPDATE dbo.MauSac SET maVietTat = 'RD' WHERE maVietTat IS NULL AND tenMauSac = N'Đỏ'         AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'RD');
UPDATE dbo.MauSac SET maVietTat = 'BL' WHERE maVietTat IS NULL AND tenMauSac = N'Xanh dương'  AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'BL');
UPDATE dbo.MauSac SET maVietTat = 'GR' WHERE maVietTat IS NULL AND tenMauSac = N'Xanh lá'     AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'GR');
UPDATE dbo.MauSac SET maVietTat = 'YL' WHERE maVietTat IS NULL AND tenMauSac = N'Vàng'        AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'YL');
UPDATE dbo.MauSac SET maVietTat = 'OR' WHERE maVietTat IS NULL AND tenMauSac = N'Cam'         AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'OR');
UPDATE dbo.MauSac SET maVietTat = 'PK' WHERE maVietTat IS NULL AND tenMauSac = N'Hồng'        AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'PK');
UPDATE dbo.MauSac SET maVietTat = 'PU' WHERE maVietTat IS NULL AND tenMauSac = N'Tím'         AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'PU');
UPDATE dbo.MauSac SET maVietTat = 'GY' WHERE maVietTat IS NULL AND tenMauSac = N'Xám'         AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'GY');
UPDATE dbo.MauSac SET maVietTat = 'NE' WHERE maVietTat IS NULL AND tenMauSac = N'Xanh neon'   AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'NE');
UPDATE dbo.MauSac SET maVietTat = 'SV' WHERE maVietTat IS NULL AND tenMauSac = N'Bạc'         AND NOT EXISTS (SELECT 1 FROM dbo.MauSac x WHERE x.maVietTat = 'SV');
GO

-- 4. Dien san ma san pham cha bang cach tach nguoc tu ma hang dang co:
--    bo "-4375" (chu vi, 4 so) -> bo "-240G" (khoi luong) -> bo doan cuoi (ma mau).
--    Chi dien khi MOI bien the cua san pham cho CUNG 1 ket qua va ket qua do chua san pham nao khac dung.
;WITH t AS (
    SELECT c.maSanPham, p.ma
    FROM dbo.ChiTietSanPham c
    CROSS APPLY (SELECT CASE WHEN c.maHang LIKE '%-[0-9][0-9][0-9][0-9]'
                             THEN LEFT(c.maHang, LEN(c.maHang) - 5) ELSE c.maHang END AS s) a
    CROSS APPLY (SELECT CASE WHEN a.s LIKE '%-[0-9][0-9][0-9]G'
                             THEN LEFT(a.s, LEN(a.s) - 5) ELSE a.s END AS s) b
    CROSS APPLY (SELECT CASE WHEN CHARINDEX('-', b.s) > 0
                             THEN LEFT(b.s, LEN(b.s) - CHARINDEX('-', REVERSE(b.s))) ELSE b.s END AS ma) p
), g AS (
    SELECT maSanPham, MIN(ma) AS ma
    FROM t
    GROUP BY maSanPham
    HAVING COUNT(DISTINCT ma) = 1
)
UPDATE s SET s.maVietTat = g.ma
FROM dbo.SanPham s
JOIN g ON g.maSanPham = s.maSanPham
WHERE s.maVietTat IS NULL
  AND g.ma <> ''
  AND NOT EXISTS (SELECT 1 FROM g g2 WHERE g2.ma = g.ma AND g2.maSanPham <> g.maSanPham)
  AND NOT EXISTS (SELECT 1 FROM dbo.SanPham x WHERE x.maVietTat = g.ma);
GO

-- 5. Bao cao: nhung dong con thieu ma (nhap tay trong giao dien: Sua san pham / Thuoc tinh san pham > Mau sac)
SELECT N'San pham chua co ma' AS canXuLy, maSanPham AS id, tenSanPham AS ten FROM dbo.SanPham WHERE maVietTat IS NULL
UNION ALL
SELECT N'Mau chua co ma viet tat', maMauSac, tenMauSac FROM dbo.MauSac WHERE maVietTat IS NULL;
GO

PRINT N'PICKHUB: da them maVietTat cho SanPham va MauSac. Kiem tra bang ket qua ben tren.';
GO

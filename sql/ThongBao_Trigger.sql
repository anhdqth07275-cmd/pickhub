/* =====================================================================
   PHUONG AN KHONG CAN SUA CODE JAVA: trigger tu tao thong bao.
   Chay SAU ThongBao.sql va 02_Migration_POS.sql (can cot HoaDon.kenhBan). Chay lai nhieu lan van an toan.
   - POS     (TAI_QUAY): khi hoa don chuyen sang HOAN_THANH  (tuc thanh toan tai quay thanh cong)
   - ONLINE            : khi don chuyen sang CHO_XAC_NHAN     (tuc khach vua dat hang)
   Moi hoa don chi co 1 thong bao. Neu dung trigger nay thi KHONG can goi ThongBaoService.taoThongBaoDonHang trong Java
   (neu lo goi ca hai cung khong bi trung).
   ===================================================================== */
USE PickHub;
GO
CREATE OR ALTER TRIGGER dbo.trg_HoaDon_TaoThongBao
ON dbo.HoaDon
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO dbo.ThongBao (loaiThongBao, tieuDe, noiDung, maHoaDon, maTraCuu, kenhBan, tongTien, duongDan, thoiGianTao)
    SELECT 'DON_HANG_MOI',
           N'Đơn hàng mới #' + i.maTraCuu,
           N'[' + CASE i.kenhBan WHEN 'TAI_QUAY' THEN N'Tại quầy' ELSE N'Online' END + N'] đơn #' + i.maTraCuu + N' đã thanh toán thành công',
           i.maHoaDon, i.maTraCuu, i.kenhBan, i.tongTien,
           '/wp-admin/don-hang/chi-tiet?id=' + CAST(i.maHoaDon AS VARCHAR(20)),
           SYSDATETIME()
    FROM inserted i
    LEFT JOIN deleted d ON d.maHoaDon = i.maHoaDon
    WHERE i.maTraCuu IS NOT NULL
      AND ( (i.kenhBan = 'TAI_QUAY' AND i.trangThai = 'HOAN_THANH'  AND (d.maHoaDon IS NULL OR d.trangThai <> 'HOAN_THANH'))
         OR (i.kenhBan = 'ONLINE'   AND i.trangThai = 'CHO_XAC_NHAN' AND (d.maHoaDon IS NULL OR d.trangThai <> 'CHO_XAC_NHAN')) )
      AND NOT EXISTS (SELECT 1 FROM dbo.ThongBao t WHERE t.maHoaDon = i.maHoaDon AND t.loaiThongBao = 'DON_HANG_MOI');
END
GO

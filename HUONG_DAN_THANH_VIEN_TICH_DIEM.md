# BIG UPDATE: Thành viên · Phân hạng · Thẻ tích điểm · Đổi voucher · POS đa tab

## 1. Việc phải làm trước khi chạy
1. Mở SSMS, chọn database `PickHub`, **Execute file `sql/07_Migration_ThanhVien_TichDiem_Voucher.sql`** (chạy lại nhiều lần vẫn an toàn; chạy sau 02 → 06).
2. Build lại project (Maven), chạy Tomcat 10+. Không cần cấu hình gì thêm (servlet dùng `@WebServlet`).

## 2. SQL (file mới `sql/07_...sql`)
- `KhachHang` thêm: `maTheTichDiem`, `gioiTinh`, `ghiChu`, `tongChiTieu` (total_spent), `diemHienTai` (current_points), `hangThanhVien` (tier: STANDARD/SILVER/VIP/VVIP).
- `PhieuGiamGia` thêm `diemCanDoi` (required_points).
- `HoaDon` thêm: `diemSuDung`, `tienGiamVoucher`, `tienGiamDiem`, `diemCong`, `hangLucMua`. Quy ước: `soTienGiam` (cột cũ) = voucher + điểm, `tongTien` = số tiền thực trả (final_amount).
- Bảng mới: `CauHinhHangThanhVien` (mốc + % tích điểm, admin sửa), `CauHinhHeThong` (1 điểm = ? đ, mặc định 1.000), `LichSuDiem` (POINT_EARN / POINT_REDEEM_ORDER / POINT_EXCHANGE_VOUCHER), `LichSuHang`, `ViVoucherKhach` (ví voucher).
- Backfill: sinh mã thẻ + tổng chi tiêu + hạng cho khách cũ; thêm 1 voucher mẫu `DOIDIEM50K` (đổi 50 điểm).
- Dùng bảng `KhachHang` có sẵn làm bảng `customers` (không tạo bảng trùng).

## 3. File MỚI (đúng cấu trúc `com.pickhub.*`)
- entity: `CauHinhHang`, `CauHinhHeThong`, `LichSuDiem`, `LichSuHang`, `ViVoucherKhach`
- dto: `KhachThanhVienDTO`, `KhachHang360DTO`, `TienDoHangDTO`, `DongHoaDonKhachDTO`, `DongLichSuDiemDTO`, `DongLichSuHangDTO`, `DongViVoucherDTO`, `VoucherDoiDiemDTO`
- repository: `IThanhVienRepository` + `impl/ThanhVienRepository`, `IHoaDonThanhVienRepository` + `impl/HoaDonThanhVienRepository` (**transaction thanh toán**)
- service: `IThanhVienService` + `ThanhVienServiceImpl`, `IThanhToanThanhVienService` + `ThanhToanThanhVienServiceImpl` (**công thức tiền + tích điểm**)
- util: `ThanhVienUtil`
- controller: `PosKhachApiServlet` (`/pos/api/khach-hang`), `PosDiemApiServlet` (`/pos/api/diem`), `PosThanhToanThanhVienServlet` (`/pos/api/thanh-toan-thanh-vien`), `PosKhachHangServlet` (`/pos/khach-hang`, `/pos/khach-hang/chi-tiet`), `PosCaiDatThanhVienServlet` (`/pos/cai-dat-thanh-vien`)
- webapp: `jsp/pos/khach-hang.jsp`, `jsp/pos/khach-hang-chi-tiet.jsp` (Customer 360), `jsp/pos/cai-dat-thanh-vien.jsp`, `assets/pos-thanh-vien.css`

## 4. File ĐÃ SỬA (chỉ thêm, không đổi logic cũ)
- `entity/KhachHang`, `entity/HoaDon`, `entity/PhieuGiamGia` (com.pickhub): thêm field + getter/setter (có giá trị mặc định để luồng cũ không insert NULL).
- `util/HibernateUtil`: khai báo 5 entity mới.
- `assets/pos.js`, `jsp/pos/ban-hang.jsp`: POS đa tab (tối đa 10), bắt buộc chọn/tạo khách, thẻ khách + điểm, đổi điểm lấy voucher, thanh toán qua API mới.
- Admin voucher: `entity/PhieuGiamGia` (gốc), `controller/PhieuGiamGiaServlet`, `service/PhieuGiamGiaService`, `phieu-giam-gia/form.jsp` + `danh-sach.jsp` (ô "Số điểm cần để đổi"); `layout/header.jspf` (1 link menu "Khách hàng thành viên").
- Các servlet/service thanh toán POS cũ (`/pos/api/thanh-toan`, `BanHangTaiQuayServiceImpl`) **giữ nguyên**, chỉ không còn được `pos.js` gọi.

## 5. Quy tắc nghiệp vụ đã cài
- `final_amount = max(0, subtotal − voucher − điểm×giá trị 1 điểm)` → cộng vào `tongChiTieu` → nâng hạng (chỉ nâng, không hạ) → tích điểm = `final_amount × %hạng hiện tại ÷ giá trị 1 điểm` (làm tròn xuống; 5.000.000 × 2% = 100.000đ = 100 điểm). Tích điểm tính theo hạng **sau khi nâng**.
- Tất cả (tồn kho, hóa đơn, trừ điểm, ghi voucher, cộng chi tiêu, nâng hạng, cộng điểm, log) trong **1 transaction**; khóa dòng khách (UPDLOCK) → không âm điểm / lệch hạng. Đổi điểm lấy voucher cũng 1 transaction + khóa khách.
- Voucher đổi bằng điểm: điểm bị trừ ngay, voucher vào ví (🎁), tự áp vào đơn hiện tại nếu đơn chưa có voucher; chỉ dùng được khi có trong ví; thanh toán xong ví đánh dấu đã dùng.
- Voucher thường: giờ kiểm tra giới hạn "mỗi người" theo khách thật và ghi `SuDungPhieuGiamGia`.
- Tối đa 10 tab; khách chưa chọn thì không thêm được sản phẩm; tab hiển thị `Tab 1: Tên [Hạng]`.
- Khách tạo nhanh dùng email giả `SĐT@pos.pickhub.local`, trạng thái `CHUA_XAC_THUC`.

## 6. Lưu ý
- Hóa đơn chờ (F9) chỉ lưu tên + SĐT; khi mở lại hệ thống tự tìm khách theo SĐT, số điểm dùng được nhập lại.
- Đổi mốc hạng trong "Cài đặt tích điểm" chỉ ảnh hưởng ở lần thanh toán kế tiếp của khách.
- Bản này chưa chạy test theo yêu cầu; nếu lỗi `X is not mapped` / thiếu cột → kiểm tra đã chạy script 07 chưa.

# PickHub POS – Bán hàng tại quầy (Java Servlet/JSP, MVC thuần)

Hệ thống bán hàng tại quầy cho cửa hàng vợt và phụ kiện Pickleball. Java 11+, Servlet/JSP (Jakarta, Tomcat 10+), Hibernate 5.6, SQL Server.
Các chức năng khác (khách hàng, bán online, quản trị) đã tạm đóng, xem `docs/PHAM_VI.md`.
Hệ thống **chỉ bán vợt và phụ kiện Pickleball**: tính năng Đặt sân (Booking) đã bỏ khỏi phạm vi (không còn menu, servlet, JSP).

## 1. Chạy dự án trên IntelliJ IDEA

1. **Cài**: JDK 11 trở lên, Tomcat **10.1** (bản 9 trở xuống KHÔNG chạy vì dự án dùng `jakarta.servlet`), SQL Server + SSMS.
2. **Tạo database** (SSMS, chạy lần lượt):
   1. `sql/01_PickHub_SQLServer.sql` – file SQL của nhóm (18 bảng + dữ liệu mẫu).
   2. `sql/02_Migration_POS.sql` – bổ sung 4 cột cho `HoaDon` và tài khoản "Khách lẻ" (có giải thích ở đầu file; chạy lại nhiều lần vẫn an toàn).
   3. `sql/03_Migration_ThanhToanChiaDoi.sql` – thêm bảng `ChiTietThanhToanHoaDon` cho **thanh toán chia đôi** (chạy SAU file 02, chạy lại nhiều lần vẫn an toàn).
3. **Cấu hình kết nối**: mở `src/main/resources/pickhub.properties`, sửa `db.password` thành mật khẩu SQL Server của bạn.
   Có thể chạy thử `HibernateUtil.main()` (chuột phải → Run), in ra `SessionFactory` là kết nối thành công.
4. **Mở project**: IntelliJ → *File ▸ Open* → chọn thư mục `PickHubPOS` (file `pom.xml`) → chờ Maven tải thư viện.
5. **Cấu hình Tomcat**: *Run ▸ Edit Configurations ▸ + ▸ Tomcat Server ▸ Local* → chọn Tomcat 10.1 → tab *Deployment* ▸ **+ ▸ Artifact ▸ PickHubPOS:war exploded** → *Application context* đặt `/` (hoặc `/PickHubPOS`).
6. Bấm **Run**, mở `http://localhost:8080/` → tự chuyển tới đăng nhập.

Không cần bật Lombok hay thêm plugin: entity viết getter/setter tường minh.

## 2. Tài khoản đăng nhập mẫu (từ file SQL của nhóm)
Mật khẩu chung: `PickHub@123`

| Email | Vai trò |
|---|---|
| admin@pickhub.vn | QUAN_TRI |
| huong.nguyen@pickhub.vn | QUAN_LY |
| trang.pham@pickhub.vn | NHAN_VIEN |

Nhân viên thường chỉ xem hóa đơn của mình; QUAN_TRI / QUAN_LY xem được của tất cả nhân viên. Sai mật khẩu 5 lần thì tài khoản bị khóa.

## 3. Cách bán hàng tại quầy
- **Thêm hàng**: bấm vào mặt hàng, hoặc quét / gõ **mã hàng** (SKU) ở ô tìm kiếm rồi **Enter** (mặt hàng được thêm thẳng). Gõ tên / thương hiệu thì danh sách tự lọc.
- **Bộ lọc** (nút ⚙ Bộ lọc): danh mục (gồm danh mục con), thương hiệu, loại, màu, khối lượng, chất liệu, chu vi tay cầm, khoảng giá, tình trạng tồn (còn / sắp hết / hết / tất cả), đang khuyến mãi, sắp xếp (tên, giá, mới nhất, tồn ít / nhiều). Các điều kiện kết hợp với nhau; từ khóa nhiều từ thì mỗi từ phải khớp tên, mã hàng hoặc thương hiệu.
- **Nhiều hóa đơn cùng lúc**: các tab ở bên phải (**Alt+N** hoặc F4 tạo mới). Hóa đơn lưu trong trình duyệt nên F5 không mất.
- **Mã giảm giá**: nhập mã rồi "Áp dụng" (không giới hạn số lần dùng ở giai đoạn này).
- **Thanh toán hợp nhất (chia đôi)**: bấm **THANH TOÁN (F8)** để mở popup. Khách có thể trả bằng **một hoặc nhiều hình thức trên cùng một hóa đơn**: tiền mặt + chuyển khoản + quẹt thẻ (nhập số tiền vào từng ô, nút "Điền đủ" điền sẵn phần còn thiếu).
  - Chuyển khoản và quẹt thẻ phải **đúng số tiền** (không có tiền thừa); chỉ **tiền mặt** mới được thối lại.
  - Ô mã giao dịch / 4 số cuối thẻ không bắt buộc. Popup báo "Còn thiếu" / "Tiền thừa trả khách"; nút **HOÀN TẤT** chỉ sáng khi tổng các khoản khớp tổng tiền.
  - Ví dụ: hóa đơn 1.500.000đ, khách đưa 600.000đ tiền mặt + 1.000.000đ chuyển khoản → thối 100.000đ. Hóa đơn lưu hình thức `NHIEU_HINH_THUC`, hóa đơn in ra liệt kê từng khoản.
- **In hóa đơn**: hộp thoại thành công có nút "In hóa đơn" (khổ 80 mm, đổi sang A5 được). Xem / in lại ở "Hóa đơn đã bán".
- **Phím tắt**:

| Phím | Tác dụng |
|---|---|
| `Alt + N` | Tạo hóa đơn mới (mở tab hóa đơn mới, con trỏ nhảy về ô tìm kiếm). F4 vẫn dùng được |
| `F2` | Nhảy ngay vào ô tìm kiếm (đang hiện "Thanh toán thành công" thì tự đóng để bán tiếp) |
| `F8` | Mở popup thanh toán; bấm **F8 lần nữa khi popup đang mở** = hoàn tất đơn hàng |
| `Esc` | Đóng hộp thoại |

  Khi popup thanh toán / voucher / chọn phân loại đang mở thì Alt+N và F2 bị chặn (bấm Esc trước) để không tạo nhầm hóa đơn.

**An toàn dữ liệu**: giá và tồn kho do server tự kiểm tra lại lúc thanh toán (không tin dữ liệu từ trình duyệt). Trừ tồn kho, lưu hóa đơn, lưu dòng chi tiết và lịch sử nằm trong **một transaction**; thiếu hàng ở bất kỳ dòng nào thì hủy toàn bộ. Bấm thanh toán hai lần không tạo hai hóa đơn.

## 4. Kiến trúc MVC (không dùng Generic)
```
src/main/java/com/pickhub/
├── entity/        Model: 19 entity (18 bảng gốc + ChiTietThanhToanHoaDon) + BaseEntity (getter/setter viết tay)
├── repository/    INTERFACE tầng truy cập dữ liệu
│   ├── IBaseRepository          Base CRUD Interface: layTatCa/tim/them/capNhat/xoa/dem cho TỪNG entity
│   └── IChiTietSanPhamRepository, IHoaDonRepository, ... (kế thừa IBaseRepository, thêm truy vấn riêng)
├── repository/impl/
│   ├── BaseRepository           Base Repository tập trung toàn bộ CRUD của 18 entity (viết tường minh)
│   └── ChiTietSanPhamRepository, HoaDonRepository, ... (extends BaseRepository)
├── service/       INTERFACE tầng nghiệp vụ
│   ├── IBaseService             Base CRUD Interface của Service
│   └── IBanHangTaiQuayService, ISanPhamService, IKhuyenMaiService, IPhieuGiamGiaService, IHoaDonService, IXacThucService
├── service/impl/
│   ├── BaseServiceImpl          Base Service Implement: chuyển tiếp CRUD xuống BaseRepository
│   └── BanHangTaiQuayServiceImpl, SanPhamServiceImpl, ... (extends BaseServiceImpl)
├── controller/    Servlet (Controller): DangNhap, DangXuat, Pos, PosSanPhamApi, PosPhieuApi, PosThanhToan, InHoaDon, HoaDonTaiQuay, Upload
├── filter/        EncodingFilter, PosFilter (bắt buộc đăng nhập cho /pos/*)
├── listener/      KhoiTaoListener
├── dto/           Đối tượng chuyển dữ liệu (bộ lọc, trang kết quả, dòng bán, ...)
└── util/          HibernateUtil, JsonUtil, MatKhauUtil, DinhDangUtil, ...
src/main/webapp/
├── jsp/           View: dang-nhap.jsp, pos/ban-hang.jsp, pos/in-hoa-don.jsp, pos/hoa-don.jsp, loi/
└── assets/        pos.css, pos.js, no-image.png
```
Quy ước: không khai báo lớp / phương thức generic (`<T>`), mỗi entity có hàm riêng (`themSanPham`, `capNhatHoaDon`, `xoaPhieuGiamGia`...). Đọc `BaseRepository` là thấy hết các hàm CRUD của hệ thống. Ghi chú nghiệp vụ quan trọng bằng `// note code nhu nay nhe ban: ...`.

## 5. Thay đổi cơ sở dữ liệu (đã giải thích trong `sql/02_Migration_POS.sql`)
- **Thanh toán chia đôi** (`sql/03_Migration_ThanhToanChiaDoi.sql`): thêm bảng `ChiTietThanhToanHoaDon` (mỗi dòng = 1 hình thức khách đã trả: `phuongThuc`, `soTien` tính vào hóa đơn, `tienKhachDua` (chỉ tiền mặt), `maThamChieu`; unique theo `(maHoaDon, phuongThuc)`); cho phép `HoaDon.phuongThucThanhToan = 'NHIEU_HINH_THUC'`; tự tạo dòng thanh toán cho các hóa đơn tại quầy cũ. `HoaDon.tienKhachDua` = tổng khách đưa (mặt + chuyển khoản + thẻ), `tienThua = tienKhachDua - tongTien` nên vẫn khớp CHECK cũ.
- `HoaDon` thêm: `kenhBan` (`ONLINE` mặc định / `TAI_QUAY`), `phuongThucThanhToan`, `tienKhachDua`, `tienThua` + ràng buộc CHECK + chỉ mục.
- Thêm khách hệ thống `khachle@pickhub.local` (bị khóa, không đăng nhập được) vì `HoaDon.maKhachHang` bắt buộc có.
- Hóa đơn bán tại quầy lưu `trangThai = HOAN_THANH`; thu ngân lưu ở `maNhanVienXacNhan`; các cột địa chỉ giao hàng (bắt buộc theo CHECK của bảng) ghi "Tại quầy".

## 6. Ảnh sản phẩm
Ảnh nằm ngoài webapp tại `~/pickhub-uploads` (đổi bằng `-Dpickhub.uploads=D:/anh` trong VM options của Tomcat), phục vụ qua `/uploads/...`. Ảnh mẫu trong dữ liệu chưa có file thật nên hiện ảnh `no-image.png`; chép ảnh vào thư mục trên đúng đường dẫn (vd `~/pickhub-uploads/products/...`) là hiện.

## 7. Kiểm tra gợi ý
| Tình huống | Kết quả mong đợi |
|---|---|
| Thêm 2 mặt hàng, trả tiền mặt đủ tiền | Hóa đơn HOAN_THANH, ton kho giảm đúng, in được hóa đơn |
| Khách đưa thiếu tiền | Popup báo "Còn thiếu", nút HOÀN TẤT khóa; server cũng báo "Khách còn thiếu ... đ", không tạo hóa đơn |
| Chia đôi: 600.000 tiền mặt + 1.000.000 chuyển khoản cho hóa đơn 1.500.000 | Thành công, thối 100.000đ, hóa đơn lưu `NHIEU_HINH_THUC` + 2 dòng `ChiTietThanhToanHoaDon` (500.000 mặt, 1.000.000 CK), in hóa đơn liệt kê từng khoản |
| Chuyển khoản + quẹt thẻ lớn hơn tổng tiền | Báo "vượt quá tổng tiền, chỉ tiền mặt mới có tiền thừa" |
| Đã đủ bằng chuyển khoản nhưng còn nhập tiền mặt | Báo bỏ trống ô tiền mặt |
| Alt+N / F2 / F8 | Tab hóa đơn mới / nhảy ô tìm kiếm / mở popup thanh toán, F8 lần 2 hoàn tất |
| Số lượng vượt tồn | Báo chỉ còn n cái |
| 2 máy cùng mua mặt hàng chỉ còn 1 | 1 hóa đơn thành công, hóa đơn kia báo thiếu hàng, tồn không âm |
| Nhập mã giảm giá hết hạn / chưa tới hạn / dưới giá trị tối thiểu | Báo lỗi tương ứng |
| Mã giảm giá đã dùng nhiều lần | Vẫn áp dụng (giới hạn dùng đã tắt) |
| Bấm Thanh toán 2 lần liên tiếp | Chỉ 1 hóa đơn |
| Lọc nhiều điều kiện (danh mục + màu + khoảng giá + còn hàng) | Danh sách và tổng số khớp; sang trang vẫn giữ bộ lọc |
| Nhân viên thường mở hóa đơn người khác | Không thấy (chỉ quản lý có tùy chọn "Tất cả nhân viên") |

## 8. Lưu ý trung thực
Mã nguồn đã được kiểm tra biên dịch bằng `javac` với bản giả lập thư viện, **chưa chạy thử trên Tomcat + SQL Server thật** (môi trường tạo project không có). Nếu gặp lỗi Hibernate / EL khi chạy lần đầu, gửi thông báo lỗi để chỉnh tiếp.

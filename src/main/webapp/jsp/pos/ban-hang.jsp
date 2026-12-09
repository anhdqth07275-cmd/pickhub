<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- Man hinh BAN HANG TAI QUAY. Servlet gui sang: tuyChon (TuyChonBoLocDTO), tongKet (TongKetNgayDTO), session nhanVien --%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Bán hàng tại quầy - PickHub POS</title>
    <link rel="stylesheet" href="${ctx}/assets/pos.css">
    <%-- note code nhu nay nhe ban: giao dien kinh mo xanh la (sang/toi). Nap SAU pos.css --%>
    <%@ include file="/WEB-INF/theme-head.jspf" %>
    <link rel="stylesheet" href="${ctx}/assets/pos-glass.css">
    <link rel="stylesheet" href="${ctx}/assets/pos-thanh-vien.css?v=2">
    <%-- note code nhu nay nhe ban: moi o <select> trong trang deu tu co thanh tim kiem (select-search.js + select-search.css). Tat 1 o: them data-no-search --%>
    <link rel="stylesheet" href="${ctx}/assets/select-search.css">
    <script src="${ctx}/assets/select-search.js" defer></script>
    <script>var CTX = '${ctx}';</script>
    <script src="${ctx}/assets/pos.js?v=3" defer></script>
    <link rel="stylesheet" href="${ctx}/assets/pos-ca.css">
    <script src="${ctx}/assets/pos-ca.js" defer></script>
</head>
<body>
<div class="pos">
    <header class="pos-top">
        <div class="logo">PICK<span>HUB</span> <span class="pos-tag">POS</span></div>
        <div class="ca">Ca hôm nay: <b id="ca-so">${tongKet.soHoaDon}</b> hóa đơn · <b id="ca-tien"><fmt:formatNumber value="${tongKet.doanhThu}" pattern="#,##0"/></b> đ</div>
        <div class="phai">
            <span id="dong-ho"></span>
            <span>👤 <b><c:out value="${sessionScope.nhanVien.hoTen}"/></b></span>
            <%-- note code nhu nay nhe ban: nut sang trang quan ly hien cho QUAN_TRI / QUAN_LY du vao POS bang cach nao:
                 di tu /wp-admin sang (co session taiKhoan) HOAC dang nhap thang vao /pos (chi co session nhanVien). NHAN_VIEN khong thay nut. --%>
            <c:set var="vaiTroHienTai" value="${not empty sessionScope.taiKhoan ? sessionScope.taiKhoan.vaiTro : sessionScope.nhanVien.vaiTro}"/>
            <c:if test="${vaiTroHienTai == 'QUAN_TRI' || vaiTroHienTai == 'QUAN_LY'}">
                <a href="${ctx}/wp-admin">Sang trang quản lí</a>
            </c:if>

            <a href="${ctx}/pos/khach-hang" target="_blank">Khách hàng</a>
            <a href="#" id="btn-ca-thu-chi" title="Phiếu thu / chi tại két">Thu / Chi</a>
            <a href="#" id="btn-ca-chot" title="Chốt ca bán hàng">Chốt ca</a>
            <a href="#" id="btn-hd-cho" title="Hóa đơn đang chờ thanh toán">Hóa đơn chờ (<b id="so-hd-cho">0</b>)</a>
            <a href="${ctx}/pos/hoa-don" target="_blank">Hóa đơn đã bán</a>
            <a href="${ctx}/dang-xuat">Đăng xuất</a>
        </div>
    </header>

    <div class="pos-body">
        <%-- ===================== CHON SAN PHAM ===================== --%>
        <section class="pos-left">
            <div class="o-tim">
                <input id="o-tim" type="text" autocomplete="off" placeholder="Quét mã vạch / nhập mã hàng rồi Enter · hoặc gõ tên, thương hiệu để lọc (F2)">
                <button class="btn line" id="btn-loc" type="button">⚙ Bộ lọc</button>
            </div>
            <div class="chips-nhanh">
                <button type="button" data-loai="" class="on">Tất cả</button>
                <button type="button" data-loai="VOT">Vợt</button>
                <button type="button" data-loai="BONG">Bóng</button>
                <button type="button" data-loai="PHU_KIEN">Phụ kiện</button>
                <button type="button" data-loai="TUI">Túi</button>
            </div>
            <div class="bo-loc" id="bo-loc">
                <div class="luoi-loc">
                    <select id="loc-danhMuc">
                        <option value="">Mọi danh mục</option>
                        <c:forEach items="${tuyChon.danhMucGoc}" var="g">
                            <option value="${g.maDanhMuc}">${g.tenDanhMuc}</option>
                            <c:forEach items="${tuyChon.danhMucCon}" var="con">
                                <c:if test="${con.danhMucCha.maDanhMuc == g.maDanhMuc}"><option value="${con.maDanhMuc}">&nbsp;&nbsp;› ${con.tenDanhMuc}</option></c:if>
                            </c:forEach>
                        </c:forEach>
                    </select>
                    <select id="loc-thuongHieu">
                        <option value="">Mọi thương hiệu</option>
                        <c:forEach items="${tuyChon.thuongHieu}" var="t"><option value="${t.maThuongHieu}">${t.tenThuongHieu}</option></c:forEach>
                    </select>
                    <select id="loc-loai">
                        <option value="">Mọi loại sản phẩm</option>
                        <option value="VOT">Vợt</option><option value="BONG">Bóng</option><option value="PHU_KIEN">Phụ kiện</option><option value="TUI">Túi</option>
                    </select>
                    <select id="loc-mau">
                        <option value="">Mọi màu sắc</option>
                        <c:forEach items="${tuyChon.mauSac}" var="m"><option value="${m.maMauSac}">${m.tenMauSac}</option></c:forEach>
                    </select>
                    <select id="loc-khoiLuong">
                        <option value="">Mọi khối lượng</option>
                        <c:forEach items="${tuyChon.khoiLuong}" var="k"><option value="${k.maKhoiLuong}">${k.khoiLuongGram} g</option></c:forEach>
                    </select>
                    <select id="loc-chatLieu">
                        <option value="">Mọi chất liệu</option>
                        <c:forEach items="${tuyChon.chatLieu}" var="c"><option value="${c.maChatLieu}">${c.tenChatLieu}</option></c:forEach>
                    </select>
                    <select id="loc-chuVi">
                        <option value="">Mọi chu vi tay cầm</option>
                        <c:forEach items="${tuyChon.chuVi}" var="v"><option value="${v.maChuViTayCam}">${v.chuViInch} inch</option></c:forEach>
                    </select>
                    <input id="loc-giaTu" type="text" inputmode="numeric" placeholder="Giá từ (đ)">
                    <input id="loc-giaDen" type="text" inputmode="numeric" placeholder="Giá đến (đ)">
                    <select id="loc-ton">
                        <option value="CON_HANG">Còn hàng</option>
                        <option value="SAP_HET">Sắp hết hàng</option>
                        <option value="HET_HANG">Hết hàng</option>
                        <option value="TAT_CA">Tất cả tình trạng</option>
                    </select>
                    <select id="loc-sapXep">
                        <option value="ten">Tên A → Z</option>
                        <option value="gia_tang">Giá thấp → cao</option>
                        <option value="gia_giam">Giá cao → thấp</option>
                        <option value="moi">Mới nhất</option>
                        <option value="ton_it">Tồn ít nhất</option>
                        <option value="ton_nhieu">Tồn nhiều nhất</option>
                    </select>
                    <label class="chk"><input id="loc-km" type="checkbox"> Đang khuyến mãi</label>
                    <button class="btn line sm" id="btn-xoa-loc" type="button">Xóa bộ lọc</button>
                </div>
            </div>
            <div class="dau-ds"><span id="so-ket-qua">Đang tải...</span><span>Bấm vào sản phẩm để chọn phân loại và thêm vào hóa đơn</span></div>
            <div class="luoi" id="luoi"></div>
            <div class="phan-trang" id="phan-trang"></div>
        </section>

        <%-- ===================== HOA DON + THANH TOAN ===================== --%>
        <aside class="pos-right">
            <div class="tabs-hd" id="tabs"></div>
            <%-- Nut chon khach luon hien phia tren danh sach hang (pos.js ham veThanhKhach) --%>
            <div style="padding:8px 10px 0;flex:none;display:flex;gap:8px">
                <button class="btn lime" id="btn-chon-khach" type="button" style="flex:1">👤 Chọn khách hàng</button>
                <button class="btn line" id="btn-vang-lai" type="button">⚡ Chọn nhanh Khách lẻ</button>
            </div>
            <div class="dong-hd" id="dong-hd"></div>

            <div class="tong-ket">
                <%-- note code nhu nay nhe ban: the khach cua TAB dang chon (pos.js ve vao day): ten, hang, diem, nut doi khach / doi diem lay voucher, o dung diem tru tien --%>
                <div class="khach-the" id="khach-the" style="display:none">
                    <div class="kt-dong"><span class="kt-ten" id="kt-ten"></span><span id="kt-hang"></span></div>
                    <div class="kt-dong"><span class="muted" id="kt-sdt"></span><span id="kt-diem-khung">Điểm: <span class="kt-diem" id="kt-diem">0</span></span></div>
                    <div class="o-diem-dong" id="o-diem-dong">
                        <input id="o-diem" type="text" inputmode="numeric" placeholder="Số điểm dùng trừ tiền" autocomplete="off">
                        <button class="btn line sm" id="btn-diem-max" type="button" title="Dùng tối đa điểm có thể">Tối đa</button>
                    </div>
                    <div class="muted" id="kt-diem-ghi" style="font-size:12px;margin-top:2px"></div>
                    <div class="kt-nut">
                        <button class="btn lime sm" id="btn-doi-diem" type="button">🎁 Đổi điểm lấy voucher</button>
                        <button class="btn line sm" id="btn-doi-khach" type="button">Đổi khách</button>
                    </div>
                </div>
                <div class="phieu">
                    <input id="o-phieu" type="text" placeholder="Mã giảm giá" maxlength="30" autocomplete="off">
                    <%-- note code nhu nay nhe ban: khung GOI Y voucher - pos.js do ket qua vao day khi bam vao / go vao o ma giam gia --%>
                    <div class="goi-y" id="goi-y-phieu"></div>
                    <button class="btn line" id="btn-phieu" type="button">Áp dụng</button>
                    <%-- nut mo popup "Xem va chon voucher" (yeu cau 6) --%>
                    <button class="btn lime" id="btn-ds-phieu" type="button" title="Xem danh sách voucher đang dùng được và chọn">🎟 Voucher</button>
                </div>
                <div class="phieu-ok" id="phieu-ok" style="display:none"><span id="phieu-ok-ten"></span><a href="#" id="btn-bo-phieu" onclick="return false" style="text-decoration:underline">Bỏ mã</a></div>
                <div class="dong-tien"><span>Tạm tính</span><span id="t-tamtinh">0 đ</span></div>
                <div class="dong-tien"><span>Giảm giá (voucher)</span><span id="t-giam">- 0 đ</span></div>
                <div class="dong-tien"><span>Trừ từ điểm</span><span id="t-diem">- 0 đ</span></div>
                <div class="dong-tien tong"><span>KHÁCH CẦN TRẢ</span><span id="t-tong">0 đ</span></div>
            </div>

            <div class="thanh-toan">
                <%-- note code nhu nay nhe ban: hinh thuc thanh toan (tien mat / chuyen khoan / the, ke ca CHIA DOI) nam trong popup "Thanh toan" (F8) --%>
                <details class="them-tt">
                    <summary>Thông tin khách &amp; ghi chú (không bắt buộc)</summary>
                    <div class="luoi-tt">
                        <input id="o-khach" type="text" placeholder="Tên khách" maxlength="100">
                        <input id="o-sdt" type="text" placeholder="Số điện thoại" maxlength="11">
                        <input id="o-ghichu" class="rong2" type="text" placeholder="Ghi chú hóa đơn" maxlength="500">
                    </div>
                </details>
                <%-- note code nhu nay nhe ban: F9 luu gio hien tai xuong database thanh hoa don CHO_THANH_TOAN (ton kho van duoc giu), xem popup "Hoa don cho" tren Header --%>
                <div class="hang-nut-tra">
                    <button class="btn line btn-luu-cho" id="btn-luu-cho" type="button">Lưu hóa đơn chờ (F9)</button>
                    <button class="btn lime btn-tra" id="btn-tra" type="button">THANH TOÁN (F8)</button>
                </div>
                <div style="display:flex;gap:8px;margin-top:8px">
                    <button class="btn line sm" id="btn-xoa-hd" type="button" style="flex:1">Hủy đơn / Xóa giỏ hàng</button>
                </div>
                <div class="phim-tat">Alt+N hóa đơn mới · F2 tìm kiếm · F8 thanh toán / hoàn tất · F9 lưu hóa đơn chờ</div>
            </div>
        </aside>
    </div>
</div>

<%-- ================= POPUP THANH TOAN HOP NHAT (CHIA DOI) =================
     note code nhu nay nhe ban: khach co the tra bang NHIEU hinh thuc tren cung 1 hoa don (vd 500k tien mat + phan con lai chuyen khoan / the).
     Khung nay chi la HTML rong, pos.js (ham moThanhToan / veThanhToan) do so lieu va tinh "Con thieu / Tien thua".
     F8 khi popup dang mo = Hoan tat don hang; Esc = dong popup. --%>
<div class="lop-phu" id="lop-tt">
    <div class="hop-tt">
        <div class="vc-dau">
            <h2>💳 Thanh toán · <span id="tt-ten-hd"></span></h2>
            <button type="button" class="vc-dong" id="tt-dong" title="Đóng (Esc)">✕</button>
        </div>
        <div class="tt-tong"><span>KHÁCH CẦN TRẢ</span><b id="tt-tong">0 đ</b></div>

        <div class="tt-luoi">
            <div class="tt-dong" data-k="mat">
                <label for="tt-mat">💵 Tiền mặt <small>(khách đưa)</small></label>
                <input id="tt-mat" type="text" inputmode="numeric" placeholder="0" autocomplete="off">
                <button type="button" class="btn line sm" data-dien="mat" title="Điền phần còn thiếu bằng tiền mặt">Điền đủ</button>
            </div>
            <div class="nhanh-tien" id="tt-nhanh"></div>
            <div class="tt-dong" data-k="ck">
                <label for="tt-ck">🏦 Chuyển khoản</label>
                <input id="tt-ck" type="text" inputmode="numeric" placeholder="0" autocomplete="off">
                <button type="button" class="btn line sm" data-dien="ck" title="Điền phần còn thiếu bằng chuyển khoản">Điền đủ</button>
                <input id="tt-ck-ma" class="tt-ma" type="text" placeholder="Mã giao dịch (không bắt buộc)" maxlength="50" autocomplete="off">
            </div>
            <div class="tt-dong" data-k="the">
                <label for="tt-the">💳 Quẹt thẻ</label>
                <input id="tt-the" type="text" inputmode="numeric" placeholder="0" autocomplete="off">
                <button type="button" class="btn line sm" data-dien="the" title="Điền phần còn thiếu bằng quẹt thẻ">Điền đủ</button>
                <input id="tt-the-ma" class="tt-ma" type="text" placeholder="4 số cuối thẻ (không bắt buộc)" maxlength="50" autocomplete="off">
            </div>
        </div>

        <div class="tt-tom-tat">
            <div class="dong-tien"><span>Khách đã đưa</span><span id="tt-da-nhan">0 đ</span></div>
            <div class="dong-tien"><span id="tt-nhan-ket-qua">Còn thiếu</span><span id="tt-ket-qua" class="tien-thua">—</span></div>
        </div>
        <div class="tt-loi" id="tt-loi"></div>

        <div class="tt-nut">
            <button type="button" class="btn line" id="tt-huy">Quay lại (Esc)</button>
            <button type="button" class="btn lime" id="tt-hoan-tat">HOÀN TẤT (F8)</button>
        </div>
        <div class="phim-tat">Chuyển khoản / thẻ phải đúng số tiền · chỉ tiền mặt mới có tiền thừa</div>
    </div>
</div>
<%-- Hop thoai thanh toan thanh cong --%>
<div class="lop-phu" id="lop-tc">
    <div class="hop">
        <div class="tick">✓</div>
        <h2>Thanh toán thành công</h2>
        <div class="so muted">Mã hóa đơn: <b id="tc-ma"></b></div>
        <div class="so">Tổng tiền: <b id="tc-tong"></b></div>
        <div class="so">Tiền khách trả: <b id="tc-khach"></b></div>
        <div class="so muted" id="tc-pt"></div>
        <div class="so muted" id="tc-diem"></div>
        <div class="so" id="tc-thua-dong">Tiền thừa trả khách: <b id="tc-thua" style="color:#dc2626"></b></div>
        <div class="nut">
            <button class="btn lime" id="tc-in" type="button">🖨 In hóa đơn</button>
            <button class="btn line" id="tc-moi" type="button">Bán tiếp (Esc)</button>
        </div>
    </div>
</div>
<%-- ================= POPUP HOA DON CHO =================
     note code nhu nay nhe ban: khung rong, noi dung do pos.js ve (moHoaDonCho / veHoaDonCho) tu API GET /pos/api/hoa-don-cho.
     Moi dong co 2 thao tac: "Mo lai" (dua len 1 tab de tiep tuc thanh toan) va "Xoa" (huy, hoan ton kho). Esc hoac bam ra ngoai de dong. --%>
<div class="lop-phu" id="lop-cho">
    <div class="hop-vc">
        <div class="vc-dau">
            <h2>🕒 Hóa đơn chờ</h2>
            <button type="button" class="vc-dong" id="cho-dong" title="Đóng (Esc)">✕</button>
        </div>
        <div class="vc-ghi-chu">Hàng trong hóa đơn chờ vẫn được giữ trong kho cho đến khi thanh toán hoặc xóa.</div>
        <div class="vc-ds" id="cho-ds"></div>
    </div>
</div>
<%-- ================= POPUP XEM VA CHON VOUCHER =================
     note code nhu nay nhe ban: popup nay chi la khung rong, noi dung do pos.js ve (ham moVoucher/veVoucher) sau khi goi
     API GET /pos/api/phieu-giam-gia/danh-sach?tamTinh=... (PosPhieuDanhSachApiServlet). Esc hoac bam ra ngoai de dong. --%>
<div class="lop-phu" id="lop-voucher">
    <div class="hop-vc">
        <div class="vc-dau">
            <h2>🎟 Chọn voucher</h2>
            <button type="button" class="vc-dong" id="vc-dong" title="Đóng (Esc)">✕</button>
        </div>
        <div class="vc-ghi-chu" id="vc-ghi-chu"></div>
        <input type="text" id="vc-tim" placeholder="Tìm theo mã hoặc tên voucher..." autocomplete="off">
        <div class="vc-ds" id="vc-ds"></div>
    </div>
</div>
<%-- ================= POPUP CHON BIEN THE (phan loai) CUA 1 SAN PHAM =================
     note code nhu nay nhe ban: khung rong, noi dung do pos.js ve (moPopupBienThe / veBienThe) khi bam vao the san pham co nhieu bien the.
     Moi dong co o tang giam so luong + nut "Them"; so ton ben canh GIAM NGAY khi them vao hoa don. Esc / bam ra ngoai de dong. --%>
<div class="lop-phu" id="lop-bt">
    <div class="hop-bt">
        <div class="bt-dau">
            <div class="bt-anh"><img id="bt-anh" alt=""></div>
            <div class="bt-tt">
                <h2 id="bt-ten"></h2>
                <div class="bt-hieu" id="bt-hieu"></div>
                <div class="bt-gia" id="bt-gia"></div>
            </div>
            <button type="button" class="vc-dong" id="bt-dong" title="Đóng (Esc)">✕</button>
        </div>
        <div class="bt-loc" id="bt-loc"><input type="text" id="bt-tim" placeholder="Lọc phân loại (màu, khối lượng, mã hàng...)" autocomplete="off"></div>
        <div class="bt-ds" id="bt-ds"></div>
        <div class="bt-chan">Chọn số lượng rồi bấm <b>Thêm</b>. Có thể thêm nhiều phân loại liên tiếp, bấm Esc để đóng.</div>
    </div>
</div>
<%-- ================= POPUP CHON / TAO KHACH (bat buoc truoc khi them san pham) ================= --%>
<div class="lop-phu" id="lop-khach">
    <div class="hop-kh">
        <div class="vc-dau"><h2>👤 Chọn khách hàng</h2><button type="button" class="vc-dong" id="kh-dong" title="Đóng (Esc)">✕</button></div>
        <div class="vc-ghi-chu">Tìm theo SĐT / tên / mã thẻ, hoặc tạo nhanh khách mới. Phải chọn khách trước khi thêm sản phẩm.</div>
        <input type="text" id="kh-tim" placeholder="Nhập SĐT, tên hoặc mã thẻ..." autocomplete="off">
        <button class="btn line sm" id="kh-vang-lai" type="button" style="margin-top:8px">⚡ Chọn nhanh Khách lẻ</button>
        <div id="kh-ds"></div>
        <div style="margin-top:10px"><button class="btn line sm" id="kh-hien-form" type="button">＋ Tạo khách mới</button></div>
        <div id="kh-form-khung" style="display:none">
            <div class="kh-form">
                <input type="text" id="kh-sdt" placeholder="Số điện thoại *" maxlength="11" inputmode="numeric">
                <input type="text" id="kh-ten" placeholder="Họ tên *" maxlength="100">
                <input type="date" id="kh-ngaysinh">
                <select id="kh-gioitinh" data-no-search><option value="">Giới tính</option><option>Nam</option><option>Nữ</option><option>Khác</option></select>
                <input class="rong2" type="text" id="kh-ghichu" placeholder="Ghi chú" maxlength="500">
                <div class="rong2"><button class="btn lime" id="kh-luu" type="button">Lưu và chọn khách này</button></div>
            </div>
        </div>
        <div class="kh-loi" id="kh-loi"></div>
    </div>
</div>
<%-- ================= POPUP DOI DIEM LAY VOUCHER ================= --%>
<div class="lop-phu" id="lop-doi-diem">
    <div class="hop-vc">
        <div class="vc-dau"><h2>🎁 Đổi điểm lấy voucher</h2><button type="button" class="vc-dong" id="dd-dong" title="Đóng (Esc)">✕</button></div>
        <div class="vc-ghi-chu" id="dd-ghi-chu"></div>
        <div class="vc-ds" id="dd-ds"></div>
    </div>
</div>
<%@ include file="/WEB-INF/pos-ca.jspf" %>
<div id="toast"></div>
</body>
</html>

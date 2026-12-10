<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>

<%-- BO LOC THOI GIAN: chon ky -> gui GET ve /wp-admin (ky=..., tu=..., den=... khi chon "Tuy chon") --%>
<form method="get" action="${ctx}/wp-admin" class="card" style="display:flex;gap:12px;align-items:center;flex-wrap:wrap;margin-bottom:16px;padding:12px 16px">
    <input type="hidden" name="kieu" value="${tq.kieuBieuDo}">
    <strong>Lọc theo thời gian:</strong>
    <select name="ky" id="boLocKy" onchange="doiKyLoc(this.value)">
        <option value="homnay"     ${tq.ky == 'homnay'     ? 'selected' : ''}>Hôm nay</option>
        <option value="7ngay"      ${tq.ky == '7ngay'      ? 'selected' : ''}>7 ngày qua</option>
        <option value="thangnay"   ${tq.ky == 'thangnay'   ? 'selected' : ''}>Tháng này</option>
        <option value="thangtruoc" ${tq.ky == 'thangtruoc' ? 'selected' : ''}>Tháng trước</option>
        <option value="tuychon"    ${tq.ky == 'tuychon'    ? 'selected' : ''}>Tùy chọn</option>
    </select>
    <span id="khungTuyChon" style="display:${tq.ky == 'tuychon' ? 'inline-flex' : 'none'};gap:8px;align-items:center">
        Từ <input type="date" name="tu" value="${tq.tuNgay}">
        đến <input type="date" name="den" value="${tq.denNgay}">
    </span>
    <button class="btn sm lime" type="submit">Áp dụng</button>
    <span class="muted">Đang xem: <b>${tq.nhanKy}</b></span>
</form>
<script>
    // chi hien 2 o chon ngay khi chon "Tuy chon"; cac ky khac tu dong gui form
    function doiKyLoc(v) {
        document.getElementById('khungTuyChon').style.display = (v === 'tuychon') ? 'inline-flex' : 'none';
        if (v !== 'tuychon') document.getElementById('boLocKy').form.submit();
    }
</script>

<%-- note code nhu nay nhe ban: the so co dong nho tang truong, loai = up (xanh) / down (do) / flat (xam) --%>
<div class="grid-4">
    <div class="card stat">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg></div>
        <div>
            <span>Doanh thu (${tq.nhanKy})</span>
            <strong>${ph:tien(tq.doanhThuThang)}</strong>
            <small class="growth ${tq.tangTruongDoanhThu.loai}">
                <c:choose>
                    <c:when test="${tq.tangTruongDoanhThu.coSoSoSanh}"><em>${tq.tangTruongDoanhThu.chu}</em> so với kỳ trước</c:when>
                    <c:otherwise>Kỳ trước chưa có dữ liệu</c:otherwise>
                </c:choose>
            </small>
        </div>
    </div>
    <a class="card stat" href="${ctx}/wp-admin/don-hang?trangThai=CHO_XAC_NHAN">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><path d="M5 7h14l-1 13H6L5 7z"/><path d="M9 7a3 3 0 016 0"/></svg></div>
        <div><span>Đơn mới</span><strong>${tq.donMoi}</strong></div>
    </a>
    <%-- note code nhu nay nhe ban: the nay thay cho the "Luot dat san" (dat san chua lam). Trung binh = doanh thu ky / so don hoan thanh --%>
    <div class="card stat">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><path d="M4 19V5"/><path d="M4 19h16"/><path d="M8 15l3-4 3 2 4-6"/></svg></div>
        <div>
            <span>Trung bình mỗi đơn (${tq.nhanKy})</span>
            <strong>${ph:tien(tq.giaTriTrungBinhDon)}</strong>
            <small class="growth flat">${tq.soDonHoanThanhThang} đơn hoàn thành</small>
        </div>
    </div>
    <a class="card stat" href="${ctx}/wp-admin/khach-hang">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><circle cx="9" cy="8" r="3.5"/><path d="M2.5 20c.5-3.5 3-5.5 6.5-5.5s6 2 6.5 5.5"/></svg></div>
        <div>
            <span>Khách hàng</span>
            <strong>${tq.soKhachHang}</strong>
            <small class="growth ${tq.tangTruongKhachHang.loai}">
                ${tq.khachMoiThang} khách mới
                <c:if test="${tq.tangTruongKhachHang.coSoSoSanh}">· <em>${tq.tangTruongKhachHang.chu}</em> so với kỳ trước</c:if>
            </small>
        </div>
    </a>
</div>

<div class="grid-2">
    <%-- Bieu do doanh thu: chi cao cot = phanTram tinh san o ThongKeService. Doi 7 ngay / 6 thang van GIU bo loc dang chon --%>
    <div class="card">
        <div class="chart-head">
            <h3>Doanh thu ${tq.kieuBieuDo == 'thang' ? '6 tháng' : '7 ngày'} (triệu đồng)</h3>
            <div class="tabs">
                <a class="${tq.kieuBieuDo == 'ngay' ? 'on' : ''}" href="${ctx}/wp-admin?kieu=ngay&ky=${tq.ky}&tu=${tq.tuNgay}&den=${tq.denNgay}">7 ngày</a>
                <a class="${tq.kieuBieuDo == 'thang' ? 'on' : ''}" href="${ctx}/wp-admin?kieu=thang&ky=${tq.ky}&tu=${tq.tuNgay}&den=${tq.denNgay}">6 tháng</a>
            </div>
        </div>
        <div class="bars">
            <c:forEach items="${tq.bieuDo}" var="cot">
                <div class="bar-col">
                    <div class="bar-val">${ph:trieu(cot.giaTri)}</div>
                    <div class="bar ${cot.homNay ? 'now' : ''}" style="height: ${cot.phanTram}%"></div>
                    <div class="bar-label">${cot.nhan}</div>
                </div>
            </c:forEach>
        </div>
    </div>

    <div class="card">
        <h3>Cần xử lý</h3>
        <ul class="todo">
            <li><a href="${ctx}/wp-admin/don-hang?trangThai=CHO_XAC_NHAN">Đơn mới cần xác nhận <span class="count ${tq.donChoXacNhan == 0 ? 'zero' : ''}">${tq.donChoXacNhan}</span></a></li>
            <li><a href="${ctx}/wp-admin/don-hang?trangThai=DANG_GIAO">Đơn đang giao <span class="count ${tq.donDangGiao == 0 ? 'zero' : ''}">${tq.donDangGiao}</span></a></li>
            <li><a href="${ctx}/wp-admin/ton-kho?canhBao=1">Sản phẩm sắp hết hoặc hết hàng <span class="count ${tq.tonKhoCanhBao == 0 ? 'zero' : ''}">${tq.tonKhoCanhBao}</span></a></li>
            <li><a href="${ctx}/wp-admin/khuyen-mai?trangThai=SAP_CHAY">Khuyến mãi sắp chạy <span class="count ${tq.khuyenMaiSapChay == 0 ? 'zero' : ''}">${tq.khuyenMaiSapChay}</span></a></li>
        </ul>
    </div>
</div>

<div class="section-title">Đơn hàng gần đây</div>
<div class="card table-wrap" style="padding:0">
    <table class="tbl">
        <tr><th>Mã đơn</th><th>Khách hàng</th><th>Tổng tiền</th><th>Trạng thái</th></tr>
        <c:forEach items="${tq.donGanDay}" var="h">
            <tr>
                <td><a class="code" href="${ctx}/wp-admin/don-hang/chi-tiet?id=${h.maHoaDon}">#${h.maTraCuu}</a></td>
                <td>${h.khachHang.hoTen}</td>
                <td>${ph:tien(h.tongTien)}</td>
                <td><span class="badge ${h.trangThai}">${ph:nhan(h.trangThai)}</span></td>
            </tr>
        </c:forEach>
        <c:if test="${empty tq.donGanDay}"><tr><td colspan="4" class="empty">Chưa có đơn hàng</td></tr></c:if>
    </table>
</div>

<div class="grid-2e" style="margin-top:18px">
    <div class="card">
        <h3>Cảnh báo tồn kho</h3>
        <table class="tbl">
            <c:forEach items="${tq.tonKhoThap}" var="c">
                <%-- note code nhu nay nhe ban: ton = 0 -> DO (het han), con lai (cham nguong) -> CAM. Hai muc co mau + nhan khac nhau --%>
                <c:set var="hetHang" value="${c.soLuongTon == 0}"/>
                <tr>
                    <td>${c.sanPham.tenSanPham}<br><span class="muted">${c.maHang}</span></td>
                    <td class="num">
                        <b class="${hetHang ? 'stock-out' : 'stock-low'}">${c.soLuongTon}</b> / ${c.nguongCanhBaoTonKho}
                        <span class="stock-tag ${hetHang ? 'out' : 'low'}">${hetHang ? 'Hết hàng' : 'Sắp hết'}</span>
                    </td>
                        <%-- note code nhu nay nhe ban: NHAN_VIEN cung duoc nhap hang nhanh (PhanQuyenUtil da mo quyen ghi cho ton-kho, kiem ke van bi chan o TonKhoServlet) --%>
                    <td class="num">
                        <form class="quick-import" method="post" action="${ctx}/wp-admin/ton-kho">
                            <input type="hidden" name="hanhDong" value="nhapThem">
                            <input type="hidden" name="id" value="${c.maChiTietSanPham}">
                            <input type="hidden" name="quayLai" value="dashboard">
                            <input type="number" name="soLuong" min="1" value="10" required>
                            <button class="btn sm lime" type="submit">Nhập hàng nhanh</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty tq.tonKhoThap}"><tr><td class="empty">Tồn kho ổn định</td></tr></c:if>
        </table>
    </div>
    <div class="card">
        <h3>Sản phẩm bán chạy</h3>
        <table class="tbl">
            <c:forEach items="${tq.topBanChay}" var="dong">
                <tr><td>${dong[0]}</td><td class="num"><b>${dong[1]}</b> đã bán</td></tr>
            </c:forEach>
            <c:if test="${empty tq.topBanChay}"><tr><td class="empty">Chưa có dữ liệu</td></tr></c:if>
        </table>
    </div>
</div>

<%-- note code nhu nay nhe ban: co cau doanh thu theo danh muc cha (Vot / Bong / Phu kien / Tui), theo ky da chon --%>
<div class="section-title">Cơ cấu doanh thu theo danh mục (${tq.nhanKy})</div>
<div class="card">
    <div class="share-list">
        <c:forEach items="${tq.coCauDanhMuc}" var="d">
            <div class="share-row">
                <span>${d.ten}</span>
                <div class="share-track"><div class="share-fill" style="width: ${d.phanTram}%"></div></div>
                <span class="share-val"><b>${d.phanTram}%</b> · ${ph:tien(d.giaTri)}</span>
            </div>
        </c:forEach>
    </div>
    <c:if test="${empty tq.coCauDanhMuc}"><div class="empty">Kỳ này chưa có đơn hoàn thành</div></c:if>
</div>

<%@ include file="/trang-chu-backend/layout/footer.jspf" %>

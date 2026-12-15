<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- Customer 360. Servlet gui sang: kh360 (KhachHang360DTO), laQuanLy, locTu / locDen (yyyy-MM-ddTHH:mm), coLoc, loiLoc --%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chi tiết khách hàng - PickHub POS</title>
    <link rel="stylesheet" href="${ctx}/assets/pos.css">
    <%@ include file="/WEB-INF/theme-head.jspf" %>
    <link rel="stylesheet" href="${ctx}/assets/pos-glass.css">
    <link rel="stylesheet" href="${ctx}/assets/pos-thanh-vien.css">
</head>
<body style="height:auto">
<header class="pos-top">
    <div class="logo">PICK<span>HUB</span> <span class="pos-tag">POS</span></div>
    <div class="phai">
        <span>👤 <b><c:out value="${sessionScope.nhanVien.hoTen}"/></b></span>
        <a href="${ctx}/pos">← Về màn hình bán hàng</a>
        <a href="${ctx}/pos/khach-hang">Khách hàng</a>
        <a href="${ctx}/dang-xuat">Đăng xuất</a>
    </div>
</header>
<c:set var="k" value="${kh360.khach}"/>
<c:set var="td" value="${kh360.tienDo}"/>
<div class="trang">
    <p><a href="${ctx}/pos/khach-hang">← Danh sách khách hàng</a></p>
    <div class="the-trang">
        <h1 style="margin:0 0 6px"><c:out value="${k.hoTen}"/> <span class="hang ${k.hang}">${k.tenHang}</span></h1>
        <div class="muted">Mã thẻ: <b>${k.maThe}</b> · SĐT: <b>${k.soDienThoai}</b>
            <c:if test="${not empty k.ngaySinh}"> · Ngày sinh: ${k.ngaySinh}</c:if>
            <c:if test="${not empty k.gioiTinh}"> · ${k.gioiTinh}</c:if>
            <c:if test="${not empty k.ngayTao}"> · Tham gia: ${k.ngayTao}</c:if></div>
        <c:if test="${not empty k.ghiChu}"><div class="muted">Ghi chú: <c:out value="${k.ghiChu}"/></div></c:if>
        <div style="margin-top:12px">
            <c:choose>
                <c:when test="${td.daToiDa}"><b>Đã đạt hạng cao nhất (${td.tenHang})</b></c:when>
                <c:otherwise>Mua thêm <b><fmt:formatNumber value="${td.canThem}" pattern="#,##0"/> đ</b> để lên hạng <b>${td.tenHangKe}</b></c:otherwise>
            </c:choose>
            <div class="tien-do"><div style="width:${td.phanTram}%"></div></div>
            <span class="muted">Hạng hiện tại tích <b>${td.tyLe}%</b> trên số tiền thực trả</span>
        </div>
        <div class="luoi-the">
            <div class="o"><span>Điểm khả dụng</span><b class="diem-cong"><fmt:formatNumber value="${k.diem}" pattern="#,##0"/></b></div>
            <div class="o"><span>Tổng tiền đã mua<c:if test="${coLoc}"> (trong kỳ)</c:if></span><b><fmt:formatNumber value="${kh360.tongTienThucTe}" pattern="#,##0"/> đ</b></div>
            <div class="o"><span>Tổng số hóa đơn<c:if test="${coLoc}"> (trong kỳ)</c:if></span><b>${kh360.tongHoaDon}</b></div>
            <div class="o"><span>Trung bình mỗi đơn</span><b><fmt:formatNumber value="${kh360.trungBinhDon}" pattern="#,##0"/> đ</b></div>
            <div class="o"><span>Mua gần nhất<c:if test="${coLoc}"> (trong kỳ)</c:if></span><b style="font-size:15px">${kh360.ngayMuaGanNhat}</b></div>
        </div>
    </div>
    <h3>Lọc theo thời gian</h3>
    <form class="the-trang loc-tg" method="get" action="${ctx}/pos/khach-hang/chi-tiet" id="formLocTg">
        <input type="hidden" name="id" value="${k.id}">
        <div class="nhanh" id="nhanhLocTg">
            <button type="button" data-kieu="homnay">Hôm nay</button>
            <button type="button" data-kieu="homqua">Hôm qua</button>
            <button type="button" data-kieu="7ngay">7 ngày qua</button>
            <button type="button" data-kieu="30ngay">30 ngày qua</button>
            <button type="button" data-kieu="thangnay">Tháng này</button>
            <button type="button" data-kieu="thangtruoc">Tháng trước</button>
            <button type="button" data-kieu="quy">Quý này</button>
            <button type="button" data-kieu="namnay">Năm nay</button>
            <button type="button" data-kieu="tatca">Tất cả</button>
        </div>
        <div class="hang-nhap">
            <div class="o-nhap"><label for="locTu">Từ ngày giờ</label><input type="datetime-local" id="locTu" name="tuNgay" value="<c:out value='${locTu}'/>"></div>
            <div class="o-nhap"><label for="locDen">Đến ngày giờ</label><input type="datetime-local" id="locDen" name="denNgay" value="<c:out value='${locDen}'/>"></div>
            <button class="btn lime nut" type="submit">Lọc</button>
            <a class="btn line nut" href="${ctx}/pos/khach-hang/chi-tiet?id=${k.id}">Xóa lọc</a>
        </div>
        <c:if test="${not empty loiLoc}"><div class="loi-loc"><c:out value="${loiLoc}"/></div></c:if>
    </form>
    <h3>Lịch sử giao dịch</h3>
    <div class="the-trang" style="padding:0;overflow-x:auto">
        <table class="bang">
            <tr><th>Mã đơn</th><th>Ngày giờ</th><th>Sản phẩm</th><th class="so">Tiền hàng</th><th class="so">Giảm voucher</th><th class="so">Trừ từ điểm</th><th class="so">Thực trả</th><th class="so">Điểm đã dùng</th><th class="so">Điểm cộng</th></tr>
            <c:forEach items="${kh360.dsHoaDon}" var="h">
                <tr>
                    <td><a href="${ctx}/pos/in-hoa-don?id=${h.maHoaDon}" target="_blank"><b>${h.maTraCuu}</b></a></td><td>${h.ngay}</td><td><c:out value="${h.sanPham}"/></td>
                    <td class="so"><fmt:formatNumber value="${h.tienHang}" pattern="#,##0"/></td>
                    <td class="so"><fmt:formatNumber value="${h.giamVoucher}" pattern="#,##0"/></td>
                    <td class="so"><fmt:formatNumber value="${h.tienTuDiem}" pattern="#,##0"/></td>
                    <td class="so"><b><fmt:formatNumber value="${h.thucTra}" pattern="#,##0"/></b></td>
                    <td class="so diem-tru">${h.diemDung > 0 ? '-' : ''}${h.diemDung}</td>
                    <td class="so diem-cong">+${h.diemCong}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty kh360.dsHoaDon}"><tr><td colspan="9" class="muted" style="text-align:center;padding:18px"><c:choose><c:when test="${coLoc}">Không có giao dịch trong khoảng thời gian này</c:when><c:otherwise>Chưa có giao dịch</c:otherwise></c:choose></td></tr></c:if>
        </table>
    </div>
    <div class="kh-2cot" style="margin-top:16px">
        <div>
            <h3>Sao kê điểm</h3>
            <div class="the-trang" style="padding:0;overflow-x:auto">
                <table class="bang">
                    <tr><th>Thời gian</th><th>Nội dung</th><th class="so">Biến động</th><th class="so">Số dư</th></tr>
                    <c:forEach items="${kh360.dsDiem}" var="d">
                        <tr><td>${d.ngay}</td><td>${d.loai}<br><small class="muted"><c:out value="${d.ghiChu}"/></small></td>
                            <td class="so ${d.soDiem > 0 ? 'diem-cong' : 'diem-tru'}">${d.soDiem > 0 ? '+' : ''}${d.soDiem}</td><td class="so">${d.diemSau}</td></tr>
                    </c:forEach>
                    <c:if test="${empty kh360.dsDiem}"><tr><td colspan="4" class="muted" style="text-align:center;padding:18px"><c:choose><c:when test="${coLoc}">Không có biến động điểm trong khoảng này</c:when><c:otherwise>Chưa có biến động điểm</c:otherwise></c:choose></td></tr></c:if>
                </table>
            </div>
        </div>
        <div>
            <h3>Lịch sử thăng hạng</h3>
            <div class="the-trang" style="padding:0;overflow-x:auto">
                <table class="bang">
                    <tr><th>Thời gian</th><th>Từ → Đến</th><th class="so">Tổng chi tiêu lúc đó</th></tr>
                    <c:forEach items="${kh360.dsHang}" var="d">
                        <tr><td>${d.ngay}</td><td>${d.tuHang} → <b>${d.denHang}</b></td><td class="so"><fmt:formatNumber value="${d.tongChiTieu}" pattern="#,##0"/> đ</td></tr>
                    </c:forEach>
                    <c:if test="${empty kh360.dsHang}"><tr><td colspan="3" class="muted" style="text-align:center;padding:18px"><c:choose><c:when test="${coLoc}">Không thăng hạng trong khoảng này</c:when><c:otherwise>Chưa thăng hạng</c:otherwise></c:choose></td></tr></c:if>
                </table>
            </div>
            <h3>Ví voucher (đổi bằng điểm)</h3>
            <div class="the-trang" style="padding:0;overflow-x:auto">
                <table class="bang">
                    <tr><th>Mã</th><th>Tên</th><th>Đổi lúc</th><th class="so">Điểm</th><th>Trạng thái</th></tr>
                    <c:forEach items="${kh360.dsVi}" var="v">
                        <tr><td><b>${v.ma}</b></td><td><c:out value="${v.ten}"/></td><td>${v.ngayDoi}</td><td class="so">${v.diem}</td><td>${v.trangThai}</td></tr>
                    </c:forEach>
                    <c:if test="${empty kh360.dsVi}"><tr><td colspan="5" class="muted" style="text-align:center;padding:18px"><c:choose><c:when test="${coLoc}">Không đổi voucher nào trong khoảng này</c:when><c:otherwise>Chưa đổi voucher nào</c:otherwise></c:choose></td></tr></c:if>
                </table>
            </div>
        </div>
    </div>
</div>
<script>
(function () {
    var tu = document.getElementById('locTu'), den = document.getElementById('locDen'), form = document.getElementById('formLocTg');
    function p2(n) { return (n < 10 ? '0' : '') + n; }
    function fmt(d) { return d.getFullYear() + '-' + p2(d.getMonth() + 1) + '-' + p2(d.getDate()) + 'T' + p2(d.getHours()) + ':' + p2(d.getMinutes()); }
    function dauNgay(d) { return new Date(d.getFullYear(), d.getMonth(), d.getDate(), 0, 0); }
    function cuoiNgay(d) { return new Date(d.getFullYear(), d.getMonth(), d.getDate(), 23, 59); }
    function khoang(kieu) {
        var now = new Date(), y = now.getFullYear(), m = now.getMonth();
        switch (kieu) {
            case 'homnay':    return [dauNgay(now), cuoiNgay(now)];
            case 'homqua':    var q = new Date(y, m, now.getDate() - 1); return [dauNgay(q), cuoiNgay(q)];
            case '7ngay':     return [dauNgay(new Date(y, m, now.getDate() - 6)), cuoiNgay(now)];
            case '30ngay':    return [dauNgay(new Date(y, m, now.getDate() - 29)), cuoiNgay(now)];
            case 'thangnay':  return [new Date(y, m, 1, 0, 0), cuoiNgay(new Date(y, m + 1, 0))];
            case 'thangtruoc':return [new Date(y, m - 1, 1, 0, 0), cuoiNgay(new Date(y, m, 0))];
            case 'quy':       var q0 = Math.floor(m / 3) * 3; return [new Date(y, q0, 1, 0, 0), cuoiNgay(new Date(y, q0 + 3, 0))];
            case 'namnay':    return [new Date(y, 0, 1, 0, 0), new Date(y, 11, 31, 23, 59)];
            default:          return [null, null];
        }
    }
    document.querySelectorAll('#nhanhLocTg button').forEach(function (b) {
        b.addEventListener('click', function () {
            var r = khoang(b.getAttribute('data-kieu'));
            tu.value = r[0] ? fmt(r[0]) : '';
            den.value = r[1] ? fmt(r[1]) : '';
            form.submit();
        });
    });
    // danh dau nut nhanh dang khop voi khoang da chon
    document.querySelectorAll('#nhanhLocTg button').forEach(function (b) {
        var r = khoang(b.getAttribute('data-kieu'));
        var kt = (r[0] ? fmt(r[0]) : '') === tu.value && (r[1] ? fmt(r[1]) : '') === den.value;
        if (kt && (tu.value || den.value || b.getAttribute('data-kieu') === 'tatca')) b.classList.add('dang-chon');
    });
    // chon Tu > Den thi tu dong dieu chinh de khong bi loi
    function canKhoang(nguon) {
        if (tu.value && den.value && tu.value > den.value) {
            if (nguon === tu) den.value = tu.value; else tu.value = den.value;
        }
    }
    tu.addEventListener('change', function () { canKhoang(tu); });
    den.addEventListener('change', function () { canKhoang(den); });
})();
</script>
</body>
</html>

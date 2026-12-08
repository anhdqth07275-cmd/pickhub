<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- Customer 360. Servlet gui sang: kh360 (KhachHang360DTO), laQuanLy --%>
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
            <div class="o"><span>Tổng tiền đã mua</span><b><fmt:formatNumber value="${kh360.tongTienThucTe}" pattern="#,##0"/> đ</b></div>
            <div class="o"><span>Tổng số hóa đơn</span><b>${kh360.tongHoaDon}</b></div>
            <div class="o"><span>Trung bình mỗi đơn</span><b><fmt:formatNumber value="${kh360.trungBinhDon}" pattern="#,##0"/> đ</b></div>
            <div class="o"><span>Mua gần nhất</span><b style="font-size:15px">${kh360.ngayMuaGanNhat}</b></div>
        </div>
    </div>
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
            <c:if test="${empty kh360.dsHoaDon}"><tr><td colspan="9" class="muted" style="text-align:center;padding:18px">Chưa có giao dịch</td></tr></c:if>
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
                    <c:if test="${empty kh360.dsDiem}"><tr><td colspan="4" class="muted" style="text-align:center;padding:18px">Chưa có biến động điểm</td></tr></c:if>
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
                    <c:if test="${empty kh360.dsHang}"><tr><td colspan="3" class="muted" style="text-align:center;padding:18px">Chưa thăng hạng</td></tr></c:if>
                </table>
            </div>
            <h3>Ví voucher (đổi bằng điểm)</h3>
            <div class="the-trang" style="padding:0;overflow-x:auto">
                <table class="bang">
                    <tr><th>Mã</th><th>Tên</th><th>Đổi lúc</th><th class="so">Điểm</th><th>Trạng thái</th></tr>
                    <c:forEach items="${kh360.dsVi}" var="v">
                        <tr><td><b>${v.ma}</b></td><td><c:out value="${v.ten}"/></td><td>${v.ngayDoi}</td><td class="so">${v.diem}</td><td>${v.trangThai}</td></tr>
                    </c:forEach>
                    <c:if test="${empty kh360.dsVi}"><tr><td colspan="5" class="muted" style="text-align:center;padding:18px">Chưa đổi voucher nào</td></tr></c:if>
                </table>
            </div>
        </div>
    </div>
</div>
</body>
</html>

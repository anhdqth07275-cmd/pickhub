<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- Danh sach khach hang thanh vien. Servlet gui sang: danhSach (KhachThanhVienDTO), loi, laQuanLy --%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Khách hàng - PickHub POS</title>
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
<div class="trang">
    <h1 style="margin-top:0">Khách hàng thành viên</h1>
    <c:if test="${not empty loi}"><div class="the-trang" style="color:#dc2626"><c:out value="${loi}"/></div></c:if>
    <form class="the-trang loc-hd" method="get" action="${ctx}/pos/khach-hang">
        <div style="flex:1"><label>Tìm theo SĐT / tên / mã thẻ</label><input type="text" name="tuKhoa" value="<c:out value='${param.tuKhoa}'/>" autofocus></div>
        <div style="min-width:auto"><label>&nbsp;</label><button class="btn lime" type="submit">Tìm</button></div>
    </form>
    <details class="the-trang" <c:if test="${not empty loi}">open</c:if>>
        <summary><b>＋ Tạo khách mới</b></summary>
        <form method="post" action="${ctx}/pos/khach-hang" class="kh-form">
            <input type="text" name="sdt" placeholder="Số điện thoại *" maxlength="11" required value="<c:out value='${param.sdt}'/>">
            <input type="text" name="hoTen" placeholder="Họ tên *" maxlength="100" required value="<c:out value='${param.hoTen}'/>">
            <input type="date" name="ngaySinh" value="<c:out value='${param.ngaySinh}'/>">
            <select name="gioiTinh" data-no-search><option value="">Giới tính</option><option>Nam</option><option>Nữ</option><option>Khác</option></select>
            <input class="rong2" type="text" name="ghiChu" placeholder="Ghi chú" maxlength="500">
            <div class="rong2"><button class="btn lime" type="submit">Lưu khách</button></div>
        </form>
    </details>
    <div class="the-trang" style="padding:0;overflow-x:auto">
        <table class="bang">
            <tr><th>Mã thẻ</th><th>Họ tên</th><th>SĐT</th><th>Hạng</th><th class="so">Điểm</th><th class="so">Tổng chi tiêu</th><th></th></tr>
            <c:forEach items="${danhSach}" var="k">
                <tr>
                    <td>${k.maThe}</td><td><b><c:out value="${k.hoTen}"/></b></td><td>${k.soDienThoai}</td>
                    <td><span class="hang ${k.hang}">${k.tenHang}</span></td>
                    <td class="so"><fmt:formatNumber value="${k.diem}" pattern="#,##0"/></td>
                    <td class="so"><fmt:formatNumber value="${k.tongChiTieu}" pattern="#,##0"/> đ</td>
                    <td class="so"><a class="btn sm line" href="${ctx}/pos/khach-hang/chi-tiet?id=${k.id}">Xem chi tiết</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty danhSach}"><tr><td colspan="7" class="muted" style="text-align:center;padding:18px">Không có khách phù hợp</td></tr></c:if>
        </table>
    </div>
</div>
</body>
</html>

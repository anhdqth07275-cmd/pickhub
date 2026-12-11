<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>
<%-- CaBanHangServlet gui sang: dsCa (List<DongCaBanHangDTO>) --%>
<fmt:setLocale value="vi_VN"/>

<%-- note code nhu nay nhe ban: bo loc ca (giong Hoa don POS): chon khoang ngay -> o "Ca lam viec" chi con cac ca trong khoang do, co thanh tim kiem --%>
<form class="toolbar loc-bar" method="get" action="${ctx}/wp-admin/ca-ban-hang">
    <div class="loc-o"><label>Từ ngày</label><input type="date" name="tuNgay" value="${tuNgay}"></div>
    <div class="loc-o"><label>Đến ngày</label><input type="date" name="denNgay" value="${denNgay}"></div>
    <div class="loc-o"><label>Chọn nhanh</label>
        <div class="loc-nhanh">
            <button type="button" data-nhanh="homNay">Hôm nay</button>
            <button type="button" data-nhanh="7ngay">7 ngày</button>
            <button type="button" data-nhanh="thangNay">Tháng này</button>
        </div>
    </div>
    <%@ include file="/WEB-INF/loc-ca.jspf" %>
    <div class="loc-hanh-dong">
        <button class="btn" type="submit">Lọc</button>
        <c:if test="${not empty param.tuNgay || not empty param.denNgay || not empty param.maCa}">
            <a class="btn line" href="${ctx}/wp-admin/ca-ban-hang">Bỏ lọc</a>
        </c:if>
    </div>
</form>

<div class="card table-wrap" style="padding:0">
    <table class="tbl">
        <tr>
            <th>Mã ca</th><th>Nhân viên</th><th>Mở ca</th><th>Đóng ca</th>
            <th>Tiền đầu ca</th><th>Doanh thu</th><th>Tiền mặt dự kiến</th><th>Tiền thực tế</th>
            <th>Chênh lệch</th><th>Trạng thái</th><th>Ghi chú</th><th></th>
        </tr>
        <c:forEach items="${dsCa}" var="ca">
            <tr>
                <td><b>#${ca.maCaBanHang}</b></td>
                <td><c:out value="${ca.tenNhanVien}"/></td>
                <td>${ca.moLuc}</td>
                <td>${ca.dongLuc}</td>
                <td><fmt:formatNumber value="${ca.tienDauCa}" pattern="#,##0"/> đ</td>
                <td><fmt:formatNumber value="${ca.tongDoanhThu}" pattern="#,##0"/> đ</td>
                <td><fmt:formatNumber value="${ca.tienDuKien}" pattern="#,##0"/> đ</td>
                <td>
                    <c:if test="${ca.trangThai == 'DONG'}"><fmt:formatNumber value="${ca.tienThucTe}" pattern="#,##0"/> đ</c:if>
                </td>
                <td>
                    <c:if test="${ca.trangThai == 'DONG'}">
                        <%-- am = thieu tien (do), duong = thua tien (cam), 0 = khop --%>
                        <b style="color:${ca.chenhLech < 0 ? '#dc2626' : (ca.chenhLech > 0 ? '#ea580c' : '#16a34a')}">
                            <fmt:formatNumber value="${ca.chenhLech}" pattern="+#,##0;-#,##0"/> đ
                        </b>
                    </c:if>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${ca.trangThai == 'MO'}"><b style="color:#16a34a">Đang mở</b></c:when>
                        <c:otherwise>Đã đóng<c:if test="${ca.dongCuongChe}"> (QL đóng)</c:if></c:otherwise>
                    </c:choose>
                </td>
                <td><c:out value="${ca.ghiChu}"/></td>
                <td>
                    <%-- note code nhu nay nhe ban: nut xem chi tiet (tong ket doanh thu, thu chi phat sinh, tien thua, hoa don da ban cua ca) --%>
                    <a class="btn line" href="${ctx}/wp-admin/ca-ban-hang?id=${ca.maCaBanHang}">Xem chi tiết</a>
                    <c:if test="${ca.trangThai == 'MO'}">
                        <form method="post" action="${ctx}/wp-admin/ca-ban-hang"
                              onsubmit="return confirm('Đóng cưỡng bức ca #${ca.maCaBanHang}? Hệ thống coi như tiền thực tế khớp tiền dự kiến.');">
                            <input type="hidden" name="maCa" value="${ca.maCaBanHang}">
                            <input type="text" name="ghiChu" placeholder="Ghi chú (không bắt buộc)" maxlength="300">
                            <button class="btn" type="submit">Đóng cưỡng bức</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty dsCa}"><tr><td colspan="12" class="muted">Chưa có ca bán hàng nào.</td></tr></c:if>
    </table>
</div>

<%@ include file="/trang-chu-backend/layout/footer.jspf" %>
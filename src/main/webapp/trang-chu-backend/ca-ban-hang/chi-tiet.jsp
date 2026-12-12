<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>
<%-- CaBanHangServlet gui sang: ct (ChiTietCaDTO). Ca da dong doc so da chup luc chot, ca dang mo tinh truc tiep --%>
<fmt:setLocale value="vi_VN"/>
<c:set var="sl" value="${ct.soLieu}"/>

<p>
    <a href="${ctx}/wp-admin/ca-ban-hang">← Về danh sách ca</a>
    <%-- note code nhu nay nhe ban: chi ca DA CHOT moi co phieu chot ca de in. Mo tab moi, tu hien hop thoai in --%>
    <c:if test="${ct.daDong}">
        &nbsp;<a class="btn" target="_blank" href="${ctx}/pos/in-phieu-chot-ca?id=${ct.ca.maCaBanHang}&tuDong=1">🖨 In phiếu chốt ca</a>
    </c:if>
</p>

<div class="card">
    <b>Ca #${ct.ca.maCaBanHang}</b> · Thu ngân: <c:out value="${ct.tenNhanVien}"/> ·
    Mở: ${ct.moLuc}
    <c:choose>
        <c:when test="${ct.daDong}"> · Đóng: ${ct.dongLuc}<c:if test="${not empty ct.tenNguoiDong}"> (bởi <c:out value="${ct.tenNguoiDong}"/>)</c:if></c:when>
        <c:otherwise> · <b style="color:#16a34a">Đang mở</b></c:otherwise>
    </c:choose>
</div>

<div class="section-title">Tổng kết doanh thu</div>
<div class="card table-wrap" style="padding:0">
    <table class="tbl">
        <tr><th>Chỉ tiêu</th><th class="num">Số tiền</th><th>Ghi chú</th></tr>
        <tr><td>Doanh thu tiền mặt</td><td class="num"><fmt:formatNumber value="${sl.tongTienMat}" pattern="#,##0"/> đ</td><td class="muted">Đã trừ tiền thừa trả khách</td></tr>
        <tr><td>Doanh thu QR / chuyển khoản</td><td class="num"><fmt:formatNumber value="${ct.doanhThuQr}" pattern="#,##0"/> đ</td><td class="muted">Không vào két</td></tr>
        <tr><td>Doanh thu thẻ</td><td class="num"><fmt:formatNumber value="${sl.tongThe}" pattern="#,##0"/> đ</td><td class="muted">Không vào két</td></tr>
        <tr><td><b>Tổng doanh thu bán hàng (từ hóa đơn)</b></td><td class="num"><b><fmt:formatNumber value="${sl.tongDoanhThu}" pattern="#,##0"/> đ</b></td><td class="muted">Tiền mặt + QR + thẻ</td></tr>
    </table>
</div>

<div class="section-title">Đối soát tiền mặt trong két</div>
<div class="card table-wrap" style="padding:0">
    <table class="tbl">
        <tr><th>Chỉ tiêu</th><th class="num">Số tiền</th><th>Ghi chú</th></tr>
        <tr><td>Tiền đầu ca</td><td class="num"><fmt:formatNumber value="${ct.ca.tienDauCa}" pattern="#,##0"/> đ</td><td></td></tr>
        <tr><td>Tiền mặt nhận từ khách (khách đưa)</td><td class="num"><fmt:formatNumber value="${sl.tienMatNhan}" pattern="#,##0"/> đ</td><td class="muted">Chưa trừ tiền thừa</td></tr>
        <tr><td>Thu phát sinh (tiền mặt)</td><td class="num">+ <fmt:formatNumber value="${sl.tongThu}" pattern="#,##0"/> đ</td><td></td></tr>
        <tr><td>Chi phát sinh (tiền mặt)</td><td class="num">- <fmt:formatNumber value="${sl.tongChi}" pattern="#,##0"/> đ</td><td></td></tr>
        <tr><td>Tiền thừa trả khách</td><td class="num">- <fmt:formatNumber value="${sl.tienThuaTraKhach}" pattern="#,##0"/> đ</td><td class="muted">Tiền trả lại khách, không phải chi phí</td></tr>
        <tr><td><b>Tiền mặt dự kiến trong két</b></td><td class="num"><b><fmt:formatNumber value="${ct.tienDuKien}" pattern="#,##0"/> đ</b></td><td class="muted">Đầu ca + khách đưa + thu - chi - tiền thừa</td></tr>
        <c:if test="${ct.daDong}">
            <tr><td>Tiền két thực tế</td><td class="num"><fmt:formatNumber value="${ct.ca.tienThucTe}" pattern="#,##0"/> đ</td><td></td></tr>
            <tr><td><b>Chênh lệch</b></td>
                <td class="num"><b style="color:${ct.ca.chenhLech < 0 ? '#dc2626' : (ct.ca.chenhLech > 0 ? '#ea580c' : '#16a34a')}"><fmt:formatNumber value="${ct.ca.chenhLech}" pattern="+#,##0;-#,##0"/> đ</b></td>
                <td class="muted">Thực tế - dự kiến (âm = thiếu, dương = thừa)</td></tr>
            <c:if test="${not empty ct.ca.ghiChu}"><tr><td>Ghi chú chốt ca</td><td colspan="2"><c:out value="${ct.ca.ghiChu}"/></td></tr></c:if>
        </c:if>
        <tr><td>Thu / chi khác (chuyển khoản, thẻ - không qua két)</td><td class="num">+ <fmt:formatNumber value="${sl.tongThuKhac}" pattern="#,##0"/> / - <fmt:formatNumber value="${sl.tongChiKhac}" pattern="#,##0"/> đ</td><td class="muted">Chỉ để theo dõi dòng tiền</td></tr>
    </table>
</div>

<div class="section-title">Thu / chi phát sinh</div>
<c:if test="${not ct.daDong}">
    <%-- note code nhu nay nhe ban: chi them phieu duoc khi ca DANG MO; ca da dong giu nguyen so lieu lich su --%>
    <div class="card">
        <form method="post" action="${ctx}/wp-admin/ca-ban-hang" style="display:flex;gap:8px;flex-wrap:wrap;align-items:center">
            <input type="hidden" name="thaoTac" value="thuChi">
            <input type="hidden" name="maCa" value="${ct.ca.maCaBanHang}">
            <select name="loai"><option value="CHI">Phiếu chi</option><option value="THU">Phiếu thu</option></select>
            <select name="phuongThuc">
                <option value="TIEN_MAT">Tiền mặt (qua két)</option>
                <option value="CHUYEN_KHOAN">Chuyển khoản / QR</option>
                <option value="THE">Thẻ</option>
            </select>
            <input type="text" name="soTien" inputmode="numeric" placeholder="Số tiền (đ)" required>
            <input type="text" name="lyDo" placeholder="Lý do" maxlength="255" required style="min-width:240px">
            <button class="btn" type="submit">Lưu phiếu</button>
        </form>
    </div>
</c:if>
<div class="card table-wrap" style="padding:0">
    <table class="tbl">
        <tr><th>Thời gian</th><th>Loại</th><th>Phương thức</th><th class="num">Số tiền</th><th>Lý do</th><th>Người tạo</th></tr>
        <c:forEach items="${ct.dsPhieu}" var="p">
            <tr>
                <td>${p.thoiGian}</td>
                <td><b style="color:${p.loai == 'THU' ? '#16a34a' : '#dc2626'}">${p.loai == 'THU' ? 'Thu' : 'Chi'}</b></td>
                <td><c:out value="${p.phuongThuc}"/><c:if test="${not p.tienMat}"> <span class="muted">(không qua két)</span></c:if></td>
                <td class="num"><fmt:formatNumber value="${p.soTien}" pattern="#,##0"/> đ</td>
                <td><c:out value="${p.lyDo}"/></td>
                <td><c:out value="${p.nguoiTao}"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty ct.dsPhieu}"><tr><td colspan="6" class="muted">Ca này chưa có khoản thu / chi phát sinh.</td></tr></c:if>
    </table>
</div>

<div class="section-title">Hóa đơn đã bán trong ca (${ct.dsHoaDon.size()})</div>
<div class="card table-wrap" style="padding:0">
    <table class="tbl">
        <tr><th>Mã hóa đơn</th><th>Thời gian</th><th>Thanh toán</th><th class="num">Tổng tiền đơn</th><th class="num">Khách trả</th><th class="num">Tiền thừa trả khách</th></tr>
        <c:forEach items="${ct.dsHoaDon}" var="h">
            <tr>
                <td><a class="code" href="${ctx}/wp-admin/don-hang/chi-tiet?id=${h.maHoaDon}">#${h.maTraCuu}</a></td>
                <td>${h.thoiGian}</td>
                <td><c:out value="${h.phuongThuc}"/></td>
                <td class="num"><fmt:formatNumber value="${h.tongTien}" pattern="#,##0"/> đ</td>
                <td class="num"><fmt:formatNumber value="${h.tienKhachDua}" pattern="#,##0"/> đ</td>
                <td class="num"><fmt:formatNumber value="${h.tienThua}" pattern="#,##0"/> đ</td>
            </tr>
        </c:forEach>
        <c:if test="${empty ct.dsHoaDon}"><tr><td colspan="6" class="muted">Ca này chưa có hóa đơn nào.</td></tr></c:if>
    </table>
</div>

<%@ include file="/trang-chu-backend/layout/footer.jspf" %>

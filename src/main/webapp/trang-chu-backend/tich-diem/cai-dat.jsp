<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>
<%-- TichDiemServlet gui sang: cauHinh (List<CauHinhHang>), quyTac (QuyTacDiem) --%>
<fmt:setLocale value="vi_VN"/>

<form method="post" action="${ctx}/wp-admin/tich-diem">
    <div class="card table-wrap" style="padding:0">
        <table class="tbl">
            <tr><th>Hạng</th><th>Chi tiêu tích lũy từ (đ)</th><th>Tỷ lệ tích điểm (%)</th></tr>
            <c:forEach items="${cauHinh}" var="c">
                <tr>
                    <td><b><c:out value="${c.tenHang}"/></b></td>
                    <td><input type="text" name="tu_${c.hang}" inputmode="numeric" required value="<fmt:formatNumber value='${c.tongChiTieuTu}' pattern='#0'/>"></td>
                    <td><input type="text" name="ty_${c.hang}" inputmode="decimal" required value="<fmt:formatNumber value='${c.tyLeTichDiem}' pattern='0.##'/>"></td>
                </tr>
            </c:forEach>
        </table>
    </div>
    <div class="card">
        <p><label>1 điểm = bao nhiêu đồng</label><br>
            <input type="number" name="giaTriDiem" min="1" step="1" required value="<fmt:formatNumber value='${quyTac.giaTriDiem}' pattern='#0'/>"></p>
        <p><label>Số điểm tối thiểu được phép tiêu</label><br>
            <input type="number" name="diemToiThieu" min="0" max="1000000" step="1" required value="${quyTac.diemToiThieu}"></p>
        <p><label>Trần giảm bằng điểm trên mỗi hóa đơn (% tiền hàng)</label><br>
            <input type="number" name="tyLeToiDa" min="0" max="100" step="1" required value="${quyTac.tyLeToiDa}"></p>
        <p class="muted">Điểm tích = số tiền thực trả × tỷ lệ % của hạng ÷ giá trị 1 điểm, luôn làm tròn xuống. Khách vãng lai không tích và không tiêu điểm.</p>
        <button class="btn lime" type="submit">Lưu cấu hình</button>
    </div>
</form>

<%@ include file="/trang-chu-backend/layout/footer.jspf" %>

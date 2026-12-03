<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>
<div class="toolbar">
    <c:forTokens items="mausac,chat-lieu,khoi-luong,chu-vi" delims="," var="k">
        <a class="btn sm ${loai == k ? '' : 'line'}" href="${ctx}/wp-admin/thuoc-tinh?loai=${k}">
                ${k == 'mausac' ? 'Màu sắc' : k == 'chat-lieu' ? 'Chất liệu' : k == 'khoi-luong' ? 'Khối lượng' : 'Chu vi tay cầm'}</a>
    </c:forTokens>
</div>
<c:if test="${!laNhanVien}">
    <form class="toolbar" method="post" action="${ctx}/wp-admin/thuoc-tinh">
        <input type="hidden" name="hanhDong" value="them"><input type="hidden" name="loai" value="${loai}">
        <input type="text" name="giaTri" placeholder="Thêm ${fn:toLowerCase(tenThuocTinh)} mới..." required>
            <%-- note code nhu nay nhe ban: moi mau bat buoc co ma Hex #RRGGBB. O color va o text dong bo 2 chieu (script cuoi trang) --%>
        <c:if test="${loai == 'mausac'}">
            <span class="hex-box">
                <input type="color" value="#000000" title="Chọn màu">
                <input type="text" name="maHex" maxlength="7" required pattern="#?[0-9A-Fa-f]{6}" value="#000000"
                       style="width:110px;text-transform:uppercase;font-family:monospace" placeholder="#RRGGBB">
            </span>
        </c:if>
        <button class="btn lime" type="submit">Thêm</button>
    </form>
</c:if>
<div class="card table-wrap" style="padding:0">
    <table class="tbl">
        <tr><th>Mã</th><th>${tenThuocTinh}</th><c:if test="${loai == 'mausac'}"><th>Mã màu (Hex)</th></c:if><th>Trạng thái</th><th>Ngày tạo</th><th></th></tr>
        <c:forEach items="${dsThuocTinh}" var="t">
            <tr>
                <td class="muted">${t.ma}</td>
                <td>
                    <c:if test="${loai == 'mausac' && not empty t.maHex}"><span class="swatch" style="background:<c:out value='${t.maHex}'/>"></span></c:if>
                    <b>${t.giaTri}</b>
                </td>
                <c:if test="${loai == 'mausac'}">
                    <td>
                        <c:choose>
                            <c:when test="${!laNhanVien}">
                                <form class="inline" method="post" action="${ctx}/wp-admin/thuoc-tinh">
                                    <input type="hidden" name="hanhDong" value="capNhatMau"><input type="hidden" name="loai" value="${loai}"><input type="hidden" name="id" value="${t.ma}">
                                    <span class="hex-box">
                                        <input type="color" value="${empty t.maHex ? '#000000' : fn:toLowerCase(t.maHex)}" title="Chọn màu">
                                        <input type="text" name="maHex" maxlength="7" required pattern="#?[0-9A-Fa-f]{6}" value="<c:out value='${t.maHex}'/>"
                                               style="width:100px;text-transform:uppercase;font-family:monospace" placeholder="#RRGGBB">
                                    </span>
                                    <button class="btn sm line" type="submit">Lưu</button>
                                </form>
                            </c:when>
                            <c:otherwise><b style="font-family:monospace"><c:out value="${t.maHex}"/></b></c:otherwise>
                        </c:choose>
                    </td>
                </c:if>
                <td><span class="badge ${t.trangThai}">${ph:nhan(t.trangThai)}</span></td>
                <td>${ph:ngay(t.ngayTao)}</td>
                <td>
                    <c:if test="${!laNhanVien}">
                        <form class="inline" method="post" action="${ctx}/wp-admin/thuoc-tinh">
                            <input type="hidden" name="loai" value="${loai}"><input type="hidden" name="id" value="${t.ma}">
                            <button class="btn sm line" type="submit">${t.trangThai == 'HOAT_DONG' ? 'Ngừng' : 'Kích hoạt'}</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </table>
</div>
<script>
    // note code nhu nay nhe ban: dong bo o chon mau <input type=color> va o go ma Hex.
    // type=color chi nhan dang #rrggbb nen chi cap nhat khi o text da du 6 so hex hop le
    document.querySelectorAll('.hex-box').forEach(function (hop) {
        var o = hop.querySelector('input[type=color]'), t = hop.querySelector('input[type=text]');
        o.addEventListener('input', function () { t.value = o.value.toUpperCase(); });
        t.addEventListener('input', function () {
            var v = t.value.trim();
            if (v.charAt(0) !== '#') v = '#' + v;
            if (/^#[0-9a-fA-F]{6}$/.test(v)) o.value = v.toLowerCase();
        });
    });
</script>
<%@ include file="/trang-chu-backend/layout/footer.jspf" %>
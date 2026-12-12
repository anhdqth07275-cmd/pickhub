<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="vi_VN"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="sl" value="${ct.soLieu}"/>
<%-- Trang IN PHIEU CHOT CA. InPhieuChotCaServlet gui sang: ct (ChiTietCaDTO), nguoiIn, thoiGianIn, tuDong.
     note code nhu nay nhe ban: so lieu lay tu ct.soLieu = so DA CHUP luc chot ca (ca da dong) nen in lai luc nao cung ra dung so luc chot --%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Phiếu chốt ca #${ct.ca.maCaBanHang}</title>
    <link rel="icon" href="${ctx}/favicon.svg" type="image/svg+xml">
    <link rel="icon" href="${ctx}/favicon.ico" sizes="any">
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; background: #e5e7eb; font-family: "Courier New", Consolas, monospace; color: #000; }
        .thanh-nut { position: sticky; top: 0; background: #1e293b; padding: 10px; display: flex; gap: 8px; justify-content: center; }
        .thanh-nut button { border: 0; border-radius: 8px; padding: 9px 16px; font-weight: 700; cursor: pointer; background: #ccff00; color: #1e293b; }
        .thanh-nut button.phu { background: #fff; }
        .giay { background: #fff; margin: 14px auto; padding: 10px 12px 18px; width: 80mm; font-size: 12.5px; line-height: 1.35; box-shadow: 0 2px 10px rgba(0,0,0,.25); }
        body.a5 .giay { width: 148mm; font-size: 14px; padding: 16mm 14mm; }
        .giua { text-align: center; }
        .cua-hang { font-size: 17px; font-weight: 800; letter-spacing: .5px; }
        .gach { border-top: 1px dashed #000; margin: 7px 0; }
        table { width: 100%; border-collapse: collapse; }
        td, th { padding: 2px 0; vertical-align: top; }
        th { text-align: left; border-bottom: 1px solid #000; }
        .p { text-align: right; white-space: nowrap; padding-left: 6px; }
        .tong td { font-weight: 800; font-size: 14px; padding-top: 4px; }
        .tieu-de { font-weight: 800; margin-bottom: 2px; }
        .phu-dong { font-size: 11px; color: #333; }
        .ky-ten { display: flex; justify-content: space-around; margin-top: 8px; text-align: center; }
        .ky-ten div { min-width: 34mm; }
        .ky-ten .khoang { height: 16mm; }
        @page { size: 80mm auto; margin: 0; }
        @media print {
            body { background: #fff; }
            .thanh-nut { display: none; }
            .giay { margin: 0; box-shadow: none; width: 80mm; padding: 4mm 3mm 8mm; }
            body.a5 .giay { width: 148mm; padding: 12mm; }
        }
    </style>
</head>
<body>
<div class="thanh-nut">
    <button type="button" onclick="window.print()">🖨 In (Ctrl+P)</button>
    <button type="button" class="phu" onclick="document.body.classList.toggle('a5')">Đổi khổ 80mm / A5</button>
    <button type="button" class="phu" onclick="window.close()">Đóng</button>
</div>
<div class="giay">
    <div class="giua">
        <div class="cua-hang">PICKHUB</div>
        <div>Vợt &amp; phụ kiện Pickleball chính hãng</div>
    </div>
    <div class="gach"></div>
    <div class="giua"><b>PHIẾU CHỐT CA BÁN HÀNG</b></div>
    <div>Mã ca     : #${ct.ca.maCaBanHang}</div>
    <div>Mở ca bởi : <c:out value="${ct.tenNhanVien}"/></div>
    <div>Mở lúc    : ${ct.moLuc}</div>
    <div>Chốt lúc  : ${ct.dongLuc}</div>
    <div>Chốt bởi  : <c:out value="${empty ct.tenNguoiDong ? ct.tenNhanVien : ct.tenNguoiDong}"/></div>
    <div class="gach"></div>

    <div class="tieu-de">1. DOANH THU BÁN HÀNG</div>
    <table>
        <tr><td>Số hóa đơn</td><td class="p">${ct.dsHoaDon.size()}</td></tr>
        <tr><td>Tiền mặt</td><td class="p"><fmt:formatNumber value="${sl.tongTienMat}" pattern="#,##0"/></td></tr>
        <tr><td>QR / chuyển khoản</td><td class="p"><fmt:formatNumber value="${ct.doanhThuQr}" pattern="#,##0"/></td></tr>
        <tr><td>Thẻ</td><td class="p"><fmt:formatNumber value="${sl.tongThe}" pattern="#,##0"/></td></tr>
        <tr class="tong"><td>TỔNG DOANH THU</td><td class="p"><fmt:formatNumber value="${sl.tongDoanhThu}" pattern="#,##0"/> đ</td></tr>
    </table>
    <div class="gach"></div>

    <div class="tieu-de">2. ĐỐI SOÁT TIỀN MẶT TRONG KÉT</div>
    <table>
        <tr><td>Tiền đầu ca</td><td class="p"><fmt:formatNumber value="${ct.ca.tienDauCa}" pattern="#,##0"/></td></tr>
        <tr><td>Khách đưa (tiền mặt)</td><td class="p">+ <fmt:formatNumber value="${sl.tienMatNhan}" pattern="#,##0"/></td></tr>
        <tr><td>Thu phát sinh</td><td class="p">+ <fmt:formatNumber value="${sl.tongThu}" pattern="#,##0"/></td></tr>
        <tr><td>Chi phát sinh</td><td class="p">- <fmt:formatNumber value="${sl.tongChi}" pattern="#,##0"/></td></tr>
        <tr><td>Tiền thừa trả khách</td><td class="p">- <fmt:formatNumber value="${sl.tienThuaTraKhach}" pattern="#,##0"/></td></tr>
        <tr class="tong"><td>Dự kiến trong két</td><td class="p"><fmt:formatNumber value="${ct.tienDuKien}" pattern="#,##0"/> đ</td></tr>
        <tr><td>Thực tế đếm được</td><td class="p"><fmt:formatNumber value="${ct.ca.tienThucTe}" pattern="#,##0"/> đ</td></tr>
        <tr class="tong"><td>CHÊNH LỆCH</td>
            <td class="p"><fmt:formatNumber value="${ct.ca.chenhLech}" pattern="+#,##0;-#,##0"/> đ</td></tr>
    </table>
    <div class="phu-dong">Chênh lệch = thực tế - dự kiến (âm = thiếu, dương = thừa)</div>
    <c:if test="${not empty ct.ca.ghiChu}"><div>Ghi chú: <c:out value="${ct.ca.ghiChu}"/></div></c:if>
    <div class="gach"></div>

    <div class="tieu-de">3. THU / CHI PHÁT SINH</div>
    <c:choose>
        <c:when test="${empty ct.dsPhieu}"><div class="phu-dong">Không có khoản thu / chi phát sinh.</div></c:when>
        <c:otherwise>
            <table>
                <c:forEach items="${ct.dsPhieu}" var="p">
                    <tr>
                        <td><b>${p.loai == 'THU' ? 'Thu' : 'Chi'}</b> - <c:out value="${p.lyDo}"/>
                            <div class="phu-dong">${p.thoiGian} · <c:out value="${p.phuongThuc}"/><c:if test="${not p.tienMat}"> (không qua két)</c:if></div></td>
                        <td class="p"><fmt:formatNumber value="${p.soTien}" pattern="#,##0"/></td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
    <div class="gach"></div>

    <div class="ky-ten">
        <div>Thu ngân<div class="khoang"></div></div>
        <div>Quản lý<div class="khoang"></div></div>
    </div>
    <div class="gach"></div>
    <div class="phu-dong giua">In bởi <c:out value="${nguoiIn}"/> lúc ${thoiGianIn}</div>
</div>
<c:if test="${tuDong}"><script>window.addEventListener('load', function () { setTimeout(function () { window.print(); }, 300); });</script></c:if>
</body>
</html>

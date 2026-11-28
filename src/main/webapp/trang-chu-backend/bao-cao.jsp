<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>
<%-- header.jspf da khai bao taglib c, ph va bien ctx (giong trang tong quan) --%>
<style>
    .stat small { display: block; opacity: .7; margin-top: 2px; }
    .head-row { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
    @media print { .toolbar, .no-print, header, footer, nav, aside { display: none !important; } }
</style>

<%-- thanh cong cu: tim nhanh, moc thoi gian, loc ngay, in, xuat excel --%>
<form id="locForm" method="get" action="${ctx}/wp-admin/bao-cao" class="toolbar">
    <input type="search" id="timNhanh" placeholder="Tìm sản phẩm, SKU, mã đơn, khách hàng, ngày…" oninput="locBang(this.value)">
    <button type="button" class="btn" onclick="nhanh('hom-nay')">Hôm nay</button>
    <button type="button" class="btn" onclick="nhanh('7-ngay')">7 ngày qua</button>
    <button type="button" class="btn" onclick="nhanh('thang-nay')">Tháng này</button>
    <button type="button" class="btn" onclick="nhanh('thang-truoc')">Tháng trước</button>
    <input type="date" name="tuNgay" value="${tuNgay}">
    <input type="date" name="denNgay" value="${denNgay}">
    <input type="hidden" name="thangTopSp" value="${thangTopSp}">
    <button type="submit" class="btn lime">Xem</button>
    <button type="button" class="btn" onclick="window.print()">In báo cáo</button>
    <a class="btn" href="${ctx}/wp-admin/bao-cao/xuat-excel?tuNgay=${tuNgay}&denNgay=${denNgay}">Xuất Excel</a>
</form>

<%-- 4 the KPI --%>
<div class="grid-4">
    <div class="card stat">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg></div>
        <div><span>Doanh thu thuần</span><strong>${ph:tien(kpi.doanhThu)}</strong><small>Đơn hoàn thành giao trong kỳ</small></div>
    </div>
    <div class="card stat">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><path d="M5 7h14l-1 13H6L5 7z"/><path d="M9 7a3 3 0 016 0"/></svg></div>
        <div><span>Đơn thành công</span><strong>${kpi.soDon}</strong><small>AOV: ${ph:tien(kpi.aov)}</small></div>
    </div>
    <div class="card stat">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><path d="M3 17l6-6 4 4 8-8"/><path d="M15 7h6v6"/></svg></div>
        <div><span>Lợi nhuận gộp ước tính</span><strong>${ph:tien(kpi.loiNhuan)}</strong><small>Biên ${kpi.bienLoiNhuan}% (giá vốn ước tính 70%)</small></div>
    </div>
    <div class="card stat">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M8 8l8 8M16 8l-8 8"/></svg></div>
        <div><span>Đơn hủy</span><strong>${kpi.soDonHuy}</strong><small>Thất thoát: ${ph:tien(kpi.giaTriHuy)}</small></div>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <div class="chart-head"><h3>Biến động doanh thu</h3></div>
        <canvas id="bieuDo" height="150"></canvas>
    </div>

    <div class="card">
        <div class="head-row">
            <h3>Top 10 sản phẩm bán chạy</h3>
            <input type="month" id="thangTopSp" value="${thangTopSp}" class="no-print">
        </div>
        <table class="tbl" data-loc>
            <tr><th>#</th><th>Sản phẩm</th><th>SKU</th><th class="num">SL</th><th class="num">Doanh thu</th><th class="num">Tỷ trọng</th></tr>
            <tbody id="topSpBody">
                <c:forEach items="${topSp}" var="r">
                    <tr><td>${r.hang}</td><td>${r.tenSanPham}</td><td><span class="muted">${r.maHang}</span></td>
                        <td class="num">${r.soLuong}</td><td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${r.tyTrong}%</td></tr>
                </c:forEach>
                <c:if test="${empty topSp}"><tr><td colspan="6" class="empty">Không có dữ liệu trong tháng này</td></tr></c:if>
            </tbody>
        </table>
    </div>
</div>

    <div class="card">
        <h3>Nhân viên xử lý nhiều đơn nhất</h3>
        <table class="tbl" data-loc>
            <tr><th>#</th><th>Nhân viên</th><th class="num">Đơn đã xử lý</th><th class="num">Doanh số</th></tr>
            <c:forEach items="${topNv}" var="r">
                <tr><td>${r.hang}</td><td>${r.hoTen}</td><td class="num">${r.soDonXuLy}</td><td class="num">${ph:tien(r.doanhSo)}</td></tr>
            </c:forEach>
            <c:if test="${empty topNv}"><tr><td colspan="4" class="empty">Không có dữ liệu</td></tr></c:if>
        </table>
    </div>
</div>

<div class="card">
    <h3>Cơ cấu doanh thu theo loại sản phẩm</h3>
    <table class="tbl" data-loc>
        <tr><th>Loại</th><th class="num">Doanh thu (chưa trừ phiếu giảm giá)</th><th class="num">Tỷ trọng</th></tr>
        <c:forEach items="${coCau}" var="r">
            <tr><td>${r.loai}</td><td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${r.tyTrong}%</td></tr>
        </c:forEach>
        <c:if test="${empty coCau}"><tr><td colspan="3" class="empty">Không có dữ liệu</td></tr></c:if>
    </table>
</div>

<div class="section-title">Hóa đơn đối soát trong kỳ (${hoaDon.size()} đơn, tối đa 1000)</div>
<div class="card table-wrap" style="padding:0">
    <table class="tbl" data-loc>
        <tr><th>Mã đơn</th><th>Ngày đặt</th><th>Khách hàng</th><th>NV xác nhận</th><th class="num">Tổng tiền</th><th>Trạng thái</th></tr>
        <c:forEach items="${hoaDon}" var="h">
            <tr>
                <td><a class="code" href="${ctx}/wp-admin/don-hang/chi-tiet?id=${h.maHoaDon}">#${h.maTraCuu}</a></td>
                <td>${h.ngayDatHang}</td>
                <td>${h.khachHang}</td>
                <td><c:out value="${empty h.nhanVien ? '—' : h.nhanVien}"/></td>
                <td class="num">${ph:tien(h.tongTien)}</td>
                <td><span class="badge ${h.trangThai}">${ph:nhan(h.trangThai)}</span></td>
            </tr>
        </c:forEach>
        <c:if test="${empty hoaDon}"><tr><td colspan="6" class="empty">Không có hóa đơn trong kỳ</td></tr></c:if>
    </table>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
    const CTX = '${ctx}';
    const vnd = n => new Intl.NumberFormat('vi-VN').format(n) + ' ₫';
    const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));

    new Chart(document.getElementById('bieuDo'), {
        type: 'bar',
        data: { labels: ${chartLabels}, datasets: [{ label: 'Doanh thu thuần', data: ${chartValues}, backgroundColor: '#9acd32' }] },
        options: { plugins: { tooltip: { callbacks: { label: c => vnd(c.parsed.y) } } },
                   scales: { y: { beginAtZero: true, ticks: { callback: v => new Intl.NumberFormat('vi-VN').format(v) } } } }
    });

    // doi thang Top 10 san pham: fetch roi ve lai tbody, khong reload trang
    document.getElementById('thangTopSp').addEventListener('change', function () {
        if (!this.value) return;
        fetch(CTX + '/wp-admin/bao-cao/top-san-pham?thang=' + encodeURIComponent(this.value))
            .then(r => r.ok ? r.json() : Promise.reject())
            .then(ds => {
                document.getElementById('topSpBody').innerHTML = ds.length
                    ? ds.map(r => '<tr><td>' + r.hang + '</td><td>' + esc(r.tenSanPham) + '</td><td><span class="muted">' + esc(r.maHang) +
                        '</span></td><td class="num">' + r.soLuong + '</td><td class="num">' + vnd(r.doanhThu) +
                        '</td><td class="num">' + r.tyTrong + '%</td></tr>').join('')
                    : '<tr><td colspan="6" class="empty">Không có dữ liệu trong tháng này</td></tr>';
                document.querySelector('input[name=thangTopSp]').value = this.value;
            })
            .catch(() => alert('Không tải được Top sản phẩm.'));
    });

    // tim nhanh tren moi bang (bo qua dong tieu de)
    function locBang(kw) {
        kw = kw.trim().toLowerCase();
        document.querySelectorAll('table[data-loc] tr').forEach(tr => {
            if (tr.querySelector('th')) return;
            tr.style.display = !kw || tr.textContent.toLowerCase().includes(kw) ? '' : 'none';
        });
    }

    function nhanh(loai) {
        const f = d => d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
        const now = new Date(); let tu = new Date(now), den = new Date(now);
        if (loai === '7-ngay') tu.setDate(now.getDate() - 6);
        else if (loai === 'thang-nay') tu = new Date(now.getFullYear(), now.getMonth(), 1);
        else if (loai === 'thang-truoc') { tu = new Date(now.getFullYear(), now.getMonth() - 1, 1); den = new Date(now.getFullYear(), now.getMonth(), 0); }
        const form = document.getElementById('locForm');
        form.tuNgay.value = f(tu); form.denNgay.value = f(den); form.submit();
    }
</script>
<%@ include file="/trang-chu-backend/layout/footer.jspf" %>

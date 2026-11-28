<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>
<style>
    /* ============ MAN HINH (dung bien --ph-* cua admin-glass.css) ============ */
    #baoCaoPage .print-head { display: none; }
    #baoCaoPage .stat small { display: block; opacity: .75; margin-top: 2px; }
    #baoCaoPage .head-row { display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap; margin-bottom: 10px; }
    #baoCaoPage .head-row h3 { margin: 0; }
    #baoCaoPage .up { color: var(--ph-ok-fg, #11772f); } #baoCaoPage .down { color: var(--ph-bad-fg, #b01919); }

    /* thanh cong cu: the kinh mo, chia nhom, thoang, tu xuong dong */
    #baoCaoPage .toolbar { display: flex; flex-wrap: wrap; align-items: center; gap: 14px 22px; padding: 16px 20px; margin-bottom: 24px; }
    #baoCaoPage .tb-group { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
    #baoCaoPage .tb-search { flex: 1 1 400px; min-width: 300px; }
    #baoCaoPage .tb-search input { width: 100%; }
    #baoCaoPage .tb-actions { margin-left: auto; }
    /* dong nhat chieu cao o nhap + nut; o type=text/date/select da co kieu kinh mo tu admin-glass.css, month thi tu ke thua o day */
    #baoCaoPage .toolbar input, #baoCaoPage .toolbar select, #baoCaoPage .bc-month { height: 42px; box-sizing: border-box; padding: 0 14px; }
    #baoCaoPage .toolbar .btn { height: 42px; padding: 0 18px; display: inline-flex; align-items: center; justify-content: center; white-space: nowrap; }
    #baoCaoPage .toolbar .btn[disabled] { opacity: .6; cursor: wait; }
    #baoCaoPage .bc-month { background-color: var(--ph-field-bg); color: var(--ph-ink); border: 1px solid var(--ph-field-border);
        border-radius: 12px; font: inherit; transition: border-color .2s, box-shadow .2s; }
    #baoCaoPage .bc-month:focus { outline: none; border-color: var(--ph-accent-fill); box-shadow: 0 0 0 4px var(--ph-ring); }

    /* nhip dieu: 4 the KPI | (bieu do + top 10) | (nhan vien + co cau) | hoa don */
    #baoCaoPage .grid-4, #baoCaoPage .grid-2e, #baoCaoPage .bc-split { gap: 24px; margin-bottom: 24px; }
    #baoCaoPage .bc-split { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1.35fr); }
    #baoCaoPage .bc-split > *, #baoCaoPage .grid-2e > * { min-width: 0; }
    #baoCaoPage .card { padding-bottom: 24px; }
    #baoCaoPage .card.table-wrap { padding-bottom: 0; }
    #baoCaoPage .section-title { margin: 8px 0 12px; }
    #baoCaoPage .tbl-scroll { overflow-x: auto; padding-bottom: 8px; }
    #baoCaoPage .tbl th, #baoCaoPage .tbl td { padding: 12px 14px; }
    /* cot SKU: 1 dong, du rong, cat bang ... neu qua dai (hover xem day du) */
    #baoCaoPage .tbl .sku { white-space: nowrap; min-width: 190px; max-width: 260px; overflow: hidden; text-overflow: ellipsis; }
    @media (max-width: 1100px) {
        #baoCaoPage .bc-split { grid-template-columns: minmax(0, 1fr); }
        #baoCaoPage .tb-search { flex-basis: 100%; }
        #baoCaoPage .tb-actions { margin-left: 0; }
    }

    /* ============ IN A4 ============ */
    @page { size: A4 portrait; margin: 12mm; }
    @media print {
        html, body { background: #fff !important; height: auto !important; overflow: visible !important; }
        body::before, body::after { display: none !important; }
        /* an sidebar + moi thu nam ngoai <main>; trong <main> chi giu #baoCaoPage (an page-title, o tim kiem Ctrl K, thong bao) */
        body > *:not(main) { display: none !important; }
        .main { margin: 0 !important; padding: 0 !important; min-height: 0 !important; }
        .main > *:not(#baoCaoPage) { display: none !important; }
        #baoCaoPage .toolbar, #baoCaoPage .no-print { display: none !important; }

        /* bo hieu ung kinh mo / dark-mode: nen trang, chu den, vien manh, khong do bong */
        * { animation: none !important; transition: none !important; transform: none !important; filter: none !important;
            backdrop-filter: none !important; -webkit-backdrop-filter: none !important; box-shadow: none !important; text-shadow: none !important; }
        #baoCaoPage, #baoCaoPage * { overflow: visible !important; background: #fff !important; color: #111 !important; border-color: #ddd !important; }

        #baoCaoPage { width: 100% !important; max-width: 100% !important; font-size: 9pt; }
        #baoCaoPage .print-head { display: block; text-align: center; margin: 0 0 12px; padding-bottom: 8px; border-bottom: 2px solid #111; }
        #baoCaoPage .print-head h1 { font-size: 16pt; margin: 0 0 4px; }
        #baoCaoPage .print-head p { font-size: 9pt; margin: 0; color: #444 !important; }

        /* media (max-width:1100px) cua admin.css van ap dung khi in -> ep lai bo cuc */
        #baoCaoPage .grid-4 { display: grid !important; grid-template-columns: repeat(4, 1fr) !important; gap: 8px !important; margin-bottom: 10px !important; }
        #baoCaoPage .bc-split, #baoCaoPage .grid-2e { display: block !important; margin: 0 !important; }
        #baoCaoPage .card { border: 1px solid #ddd !important; border-radius: 6px !important; padding: 8px 10px !important; margin: 0 0 10px !important;
            width: 100% !important; max-width: 100% !important; box-sizing: border-box; }
        #baoCaoPage .stat { gap: 6px; }
        #baoCaoPage .stat .ico { display: none !important; }
        #baoCaoPage .stat strong { font-size: 12pt !important; }
        #baoCaoPage .stat span { font-size: 8pt !important; }
        #baoCaoPage .stat small, #baoCaoPage .muted { font-size: 7.5pt !important; color: #555 !important; opacity: 1; }
        #baoCaoPage h3 { font-size: 11pt; margin: 0 0 6px; break-after: avoid; page-break-after: avoid; }
        #baoCaoPage .section-title { break-after: avoid; page-break-after: avoid; font-size: 11pt; margin: 6px 0; }

        #baoCaoPage canvas { max-width: 100% !important; height: auto !important; }
        #baoCaoPage .tbl { width: 100% !important; max-width: 100% !important; table-layout: auto; border-collapse: collapse; font-size: 8pt; }
        #baoCaoPage .tbl th, #baoCaoPage .tbl td { padding: 3px 5px !important; border-bottom: 1px solid #ddd !important; white-space: normal; }
        #baoCaoPage .tbl th { background: #f2f2f2 !important; font-weight: 700; }
        #baoCaoPage .tbl .num { white-space: nowrap; }
        #baoCaoPage .tbl .sku { min-width: 0; max-width: none; white-space: nowrap; }
        #baoCaoPage .tbl-scroll { overflow: visible !important; padding: 0; }
        #baoCaoPage .tbl td .badge { border: 1px solid #999 !important; padding: 0 5px !important; border-radius: 4px; font-size: 7.5pt; }
        #baoCaoPage .tbl td .badge::before { display: none; }

        /* khong ngat trang giua chung */
        #baoCaoPage .card, #baoCaoPage .stat, #baoCaoPage .tbl, #baoCaoPage .tbl tr { break-inside: avoid; page-break-inside: avoid; }
        #baoCaoPage .card.allow-break, #baoCaoPage .card.allow-break .tbl { break-inside: auto; page-break-inside: auto; }
    }
</style>

<div id="baoCaoPage">

<%-- tieu de trang in (chi hien khi in) --%>
<div class="print-head">
    <h1>BÁO CÁO DOANH THU – PICKHUB</h1>
    <p id="inKy"></p>
</div>

<%-- thanh cong cu: tim nhanh, moc thoi gian, kenh ban, loc ngay, in, xuat excel (fetch, khong roi trang) --%>
<form id="locForm" method="get" action="${ctx}/wp-admin/bao-cao" class="toolbar card">
    <div class="tb-group tb-search">
        <input type="text" id="timNhanh" autocomplete="off" placeholder="Tìm sản phẩm, SKU, mã đơn, ngày…" oninput="locBang(this.value)">
    </div>
    <div class="tb-group">
        <button type="button" class="btn" onclick="nhanh('hom-nay')">Hôm nay</button>
        <button type="button" class="btn" onclick="nhanh('7-ngay')">7 ngày qua</button>
        <button type="button" class="btn" onclick="nhanh('thang-nay')">Tháng này</button>
        <button type="button" class="btn" onclick="nhanh('thang-truoc')">Tháng trước</button>
    </div>
    <div class="tb-group">
        <input type="date" name="tuNgay" value="${tuNgay}">
        <input type="date" name="denNgay" value="${denNgay}">
        <select name="kenh" data-no-search>
            <option value="ALL" ${kenh == 'ALL' ? 'selected' : ''}>Tất cả kênh</option>
            <option value="POS" ${kenh == 'POS' ? 'selected' : ''}>Tại quầy (POS)</option>
            <option value="ONLINE" ${kenh == 'ONLINE' ? 'selected' : ''}>Đặt online</option>
        </select>
        <input type="hidden" name="thangTopSp" value="${thangTopSp}">
    </div>
    <div class="tb-group tb-actions">
        <button type="submit" class="btn lime">Xem</button>
        <button type="button" class="btn" onclick="window.print()">In báo cáo</button>
        <button type="button" class="btn" id="btnXuat">Xuất Excel</button>
    </div>
</form>

<%-- 4 the KPI --%>
<div class="grid-4">
    <div class="card stat">
        <div class="ico"><svg class="ic" viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg></div>
        <div><span>Doanh thu thuần</span><strong>${ph:tien(kpi.doanhThu)}</strong>
            <small>
                <c:choose>
                    <c:when test="${empty soSanh.doanhThuDoi}">Chưa có dữ liệu kỳ trước để so sánh</c:when>
                    <c:otherwise><span class="${soSanh.doanhThuDoi >= 0 ? 'up' : 'down'}">${soSanh.doanhThuDoi >= 0 ? '▲' : '▼'} ${soSanh.doanhThuDoi}%</span> so với kỳ trước</c:otherwise>
                </c:choose>
            </small></div>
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
        <div><span>Đơn hủy</span><strong>${kpi.soDonHuy}</strong>
            <small>Hoàn trả: chưa hỗ trợ · Thất thoát: ${ph:tien(kpi.thatThoat)}</small></div>
    </div>
</div>

<div class="bc-split">
    <div class="card">
        <div class="chart-head"><h3>Biến động doanh thu ${theoThang ? '(theo tháng)' : '(theo ngày)'}</h3></div>
        <canvas id="bieuDo" height="150"></canvas>
    </div>

    <div class="card">
        <div class="head-row">
            <h3>Top 10 sản phẩm bán chạy</h3>
            <input type="month" id="thangTopSp" value="${thangTopSp}" class="bc-month no-print">
        </div>
        <div class="tbl-scroll">
        <table class="tbl" data-loc>
            <tr><th>#</th><th>Sản phẩm</th><th class="sku">SKU</th><th class="num">SL</th><th class="num">Doanh thu</th><th class="num">Tỷ trọng</th></tr>
            <tbody id="topSpBody">
                <c:forEach items="${topSp}" var="r">
                    <tr><td>${r.hang}</td><td>${r.tenSanPham}</td><td class="sku" title="${r.maHang}"><span class="muted">${r.maHang}</span></td>
                        <td class="num">${r.soLuong}</td><td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${r.tyTrong}%</td></tr>
                </c:forEach>
                <c:if test="${empty topSp}"><tr><td colspan="6" class="empty">Không có dữ liệu trong tháng này</td></tr></c:if>
            </tbody>
        </table>
        </div>
    </div>
</div>

<div class="grid-2e">
    <div class="card">
        <h3>Hiệu suất nhân viên</h3>
        <table class="tbl" data-loc>
            <tr><th>#</th><th>Nhân viên</th><th class="num">Đơn</th><th class="num">POS</th><th class="num">ONLINE</th><th class="num">Doanh thu</th><th class="num">TB/đơn</th><th class="num">Tỷ trọng</th></tr>
            <c:forEach items="${nhanVien}" var="r">
                <tr><td>${r.hang}</td><td>${r.hoTen}</td><td class="num">${r.soDon}</td><td class="num">${r.soDonTaiQuay}</td><td class="num">${r.soDonOnline}</td>
                    <td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${ph:tien(r.tbDon)}</td><td class="num">${r.tyTrong}%</td></tr>
            </c:forEach>
            <c:if test="${empty nhanVien}"><tr><td colspan="8" class="empty">Không có dữ liệu</td></tr></c:if>
        </table>
        <p class="muted">Nhân viên = người xác nhận đơn. Chỉ tính đơn hoàn thành.</p>
    </div>

    <div class="card">
        <h3>Cơ cấu doanh thu</h3>
        <table class="tbl" data-loc>
            <tr><th>Kênh bán</th><th class="num">Số đơn</th><th class="num">Doanh thu</th><th class="num">Tỷ trọng</th></tr>
            <c:forEach items="${coCauKenh}" var="r">
                <tr><td>${r.ten}</td><td class="num">${r.soDon}</td><td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${r.tyTrong}%</td></tr>
            </c:forEach>
        </table>
        <table class="tbl" data-loc style="margin-top:12px">
            <tr><th>Phương thức thanh toán</th><th class="num">Số đơn</th><th class="num">Doanh thu</th><th class="num">Tỷ trọng</th></tr>
            <c:forEach items="${coCauThanhToan}" var="r">
                <tr><td>${r.ten}</td><td class="num">${r.soDon}</td><td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${r.tyTrong}%</td></tr>
            </c:forEach>
            <c:if test="${empty coCauThanhToan}"><tr><td colspan="4" class="empty">Không có dữ liệu</td></tr></c:if>
        </table>
        <table class="tbl" data-loc style="margin-top:12px">
            <tr><th>Trạng thái</th><th class="num">Số đơn</th><th class="num">Tổng giá trị</th><th class="num">Tỷ lệ đơn</th></tr>
            <c:forEach items="${coCauTrangThai}" var="r">
                <tr><td><span class="badge ${r.ma}">${ph:nhan(r.ma)}</span></td>
                    <c:choose>
                        <c:when test="${empty r.soDon}"><td class="num" colspan="3"><span class="muted">Chưa hỗ trợ (CSDL chưa có trạng thái hoàn trả)</span></td></c:when>
                        <c:otherwise><td class="num">${r.soDon}</td><td class="num">${ph:tien(r.giaTri)}</td><td class="num">${r.tyLe}%</td></c:otherwise>
                    </c:choose>
                </tr>
            </c:forEach>
        </table>
    </div>
</div>

<div class="section-title">Hóa đơn đối soát trong kỳ (${hoaDon.size()} hóa đơn<c:if test="${hoaDon.size() > 500}">, hiển thị 500 đầu — file Excel có đầy đủ</c:if>)</div>
<div class="card table-wrap allow-break" style="padding:0">
    <table class="tbl" data-loc>
        <tr><th>Mã đơn</th><th>Ngày tạo</th><th>Khách hàng</th><th>SĐT</th><th>Kênh</th><th>NV xử lý</th><th>Thanh toán</th><th class="num">Tổng tiền</th><th class="num">Giảm giá</th><th>Trạng thái</th></tr>
        <c:forEach items="${hoaDon}" var="h" end="499">
            <tr>
                <td><a class="code" href="${ctx}/wp-admin/don-hang/chi-tiet?id=${h.maHoaDon}">#${h.maTraCuu}</a></td>
                <td>${h.ngayDatHang}</td>
                <td>${h.khachHang}</td>
                <td>${h.soDienThoai}</td>
                <td>${h.kenhBan}</td>
                <td><c:out value="${empty h.nhanVien ? '—' : h.nhanVien}"/></td>
                <td>${h.phuongThuc}</td>
                <td class="num">${ph:tien(h.tongTien)}</td>
                <td class="num">${ph:tien(h.soTienGiam)}</td>
                <td><span class="badge ${h.trangThai}">${ph:nhan(h.trangThai)}</span></td>
            </tr>
        </c:forEach>
        <c:if test="${empty hoaDon}"><tr><td colspan="10" class="empty">Không có hóa đơn trong kỳ</td></tr></c:if>
    </table>
</div>

</div><%-- /#baoCaoPage --%>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
    const CTX = '${ctx}';
    const form = document.getElementById('locForm');
    const vnd = n => new Intl.NumberFormat('vi-VN').format(n) + ' ₫';
    const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));

    const chart = new Chart(document.getElementById('bieuDo'), {
        type: 'bar',
        data: { labels: ${chartLabels}, datasets: [{ label: 'Doanh thu thuần', data: ${chartValues}, backgroundColor: '#9acd32' }] },
        options: { plugins: { tooltip: { callbacks: { label: c => vnd(c.parsed.y) } } },
                   scales: { y: { beginAtZero: true, ticks: { callback: v => new Intl.NumberFormat('vi-VN').format(v) } } } }
    });

    // dau trang in + ep bieu do vua kho A4 (~680px) roi tra lai sau khi in
    const dmy = v => v ? v.split('-').reverse().join('/') : '';
    function capNhatKyIn() {
        document.getElementById('inKy').textContent = 'Kỳ báo cáo: ' + dmy(form.tuNgay.value) + ' – ' + dmy(form.denNgay.value)
            + '  |  Kênh: ' + form.kenh.selectedOptions[0].text + '  |  In lúc: ' + new Date().toLocaleString('vi-VN');
    }
    window.addEventListener('beforeprint', () => { capNhatKyIn(); chart.resize(680, 250); });
    window.addEventListener('afterprint', () => chart.resize());
    capNhatKyIn();

    // doi thang Top 10 san pham (giu nguyen kenh dang loc), khong reload trang
    document.getElementById('thangTopSp').addEventListener('change', function () {
        if (!this.value) return;
        const thang = this.value;
        fetch(CTX + '/wp-admin/bao-cao/top-san-pham?thang=' + encodeURIComponent(thang) + '&kenh=' + encodeURIComponent(form.kenh.value))
            .then(r => r.ok ? r.json() : Promise.reject())
            .then(ds => {
                document.getElementById('topSpBody').innerHTML = ds.length
                    ? ds.map(r => '<tr><td>' + r.hang + '</td><td>' + esc(r.tenSanPham) + '</td><td class="sku" title="' + esc(r.maHang) + '"><span class="muted">' + esc(r.maHang) +
                        '</span></td><td class="num">' + r.soLuong + '</td><td class="num">' + vnd(r.doanhThu) +
                        '</td><td class="num">' + r.tyTrong + '%</td></tr>').join('')
                    : '<tr><td colspan="6" class="empty">Không có dữ liệu trong tháng này</td></tr>';
                form.thangTopSp.value = thang; // dong bo de nut Xuat Excel / Xem dung thang dang chon
                locBang(document.getElementById('timNhanh').value);
            })
            .catch(() => alert('Không tải được Top sản phẩm.'));
    });

    // tim nhanh tren moi bang (bo qua dong tieu de)
    function locBang(kw) {
        kw = (kw || '').trim().toLowerCase();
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
        form.tuNgay.value = f(tu); form.denNgay.value = f(den); form.submit();
    }

    // Xuat Excel bang fetch + Blob + Object URL: trang KHONG bi dieu huong / reload nen giu nguyen loc va o tim nhanh
    document.getElementById('btnXuat').addEventListener('click', async function () {
        const btn = this, nhan = btn.textContent;
        btn.disabled = true; btn.textContent = 'Đang xuất…';
        try {
            const qs = new URLSearchParams({
                tuNgay: form.tuNgay.value, denNgay: form.denNgay.value,
                kenh: form.kenh.value, thangTopSp: form.thangTopSp.value
            });
            const res = await fetch(CTX + '/wp-admin/bao-cao/xuat-excel?' + qs.toString(), { credentials: 'same-origin' });
            if (!res.ok) throw new Error('HTTP ' + res.status);
            const cd = res.headers.get('Content-Disposition') || '';
            const m = /filename\*=UTF-8''([^;]+)/i.exec(cd) || /filename="?([^";]+)"?/i.exec(cd);
            const ten = m ? decodeURIComponent(m[1]) : 'PICKHUB_BaoCao.xlsx';
            const blob = await res.blob();
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url; a.download = ten; a.style.display = 'none';
            document.body.appendChild(a); a.click(); a.remove();
            setTimeout(() => URL.revokeObjectURL(url), 1000);
        } catch (e) {
            alert('Xuất Excel thất bại (' + e.message + '). Vui lòng thử lại hoặc kiểm tra đăng nhập.');
        } finally {
            btn.disabled = false; btn.textContent = nhan;
        }
    });
</script>
<%@ include file="/trang-chu-backend/layout/footer.jspf" %>

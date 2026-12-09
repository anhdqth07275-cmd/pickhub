<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>
<style>
    /* ============ MAN HINH (dong bo 2 che do Sang/Toi theo data-theme cua theme.js & admin-glass.css) ============ */
    #baoCaoPage .print-head { display: none; }
    #baoCaoPage .stat small { display: block; opacity: .78; margin-top: 2px; }

    /* the KPI: 4 the cao bang nhau, noi dung dai khong pha flex (min-width:0), tieu de + ten SP luon 1 dong */
    #baoCaoPage .grid-4 { grid-template-columns: minmax(0, 1.45fr) minmax(0, 1fr) minmax(0, 1.7fr) minmax(0, 1fr); align-items: stretch; }
    #baoCaoPage .stat strong { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; font-size: 24px; }
    #baoCaoPage .card.stat { gap: 10px; padding: 18px 16px; align-items: center; min-height: 112px; }
    #baoCaoPage .stat .ico { width: 38px; height: 38px; border-radius: 12px; flex-shrink: 0; }
    #baoCaoPage .stat > div:last-child { min-width: 0; flex: 1 1 auto; }
    #baoCaoPage .stat .kpi-tieu { display: block; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
    #baoCaoPage .stat .kpi-tieu em { display: inline; font-style: normal; }
    #baoCaoPage .card.stat span span { display: inline !important; }
    #baoCaoPage .stat .kpi-ten { display: block; font-size: 20px; font-weight: 700; line-height: 1.25; letter-spacing: -.01em;
        white-space: nowrap; overflow: hidden; text-overflow: ellipsis; color: inherit; }
    #baoCaoPage .tt-cell .tt-line { white-space: nowrap; font-size: 12px; line-height: 1.5; }
    #baoCaoPage .chart-box { position: relative; width: 100%; }
    #baoCaoPage .head-row { display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap; margin-bottom: 10px; }
    #baoCaoPage .head-row h3 { margin: 0; }
    #baoCaoPage .up { color: var(--ph-ok-fg, #11772f); }
    #baoCaoPage .down { color: var(--ph-bad-fg, #b01919); }

    /* thanh cong cu: the kinh mo, chia nhom, thoang, tu xuong dong */
    #baoCaoPage .toolbar { display: flex; flex-wrap: wrap; align-items: center; gap: 14px 22px; padding: 16px 20px; margin-bottom: 24px; }
    #baoCaoPage .tb-group { display: flex; flex-wrap: wrap; align-items: center; gap: 10px; }
    #baoCaoPage .tb-search { flex: 1 1 360px; min-width: 260px; }
    #baoCaoPage .tb-search input { width: 100%; }
    #baoCaoPage .tb-actions { margin-left: auto; }
    #baoCaoPage .toolbar input, #baoCaoPage .toolbar select, #baoCaoPage .bc-month { height: 42px; box-sizing: border-box; padding: 0 14px; }
    #baoCaoPage .toolbar .btn { height: 42px; padding: 0 18px; display: inline-flex; align-items: center; justify-content: center; white-space: nowrap; }
    #baoCaoPage .toolbar .btn[disabled] { opacity: .6; cursor: wait; }
    #baoCaoPage .bc-month { background-color: var(--ph-field-bg); color: var(--ph-ink); border: 1px solid var(--ph-field-border);
        border-radius: 12px; font: inherit; transition: border-color .2s, box-shadow .2s; }
    #baoCaoPage .bc-month:focus { outline: none; border-color: var(--ph-accent-fill); box-shadow: 0 0 0 4px var(--ph-ring); }

    /* ============ 1. CHE DO SANG (LIGHT GLASSMORPHISM - mac dinh & khi html[data-theme="light"]) ============ */
    #baoCaoPage {
        position: relative; isolation: isolate; padding: 24px; border-radius: 24px; color-scheme: light;
        --bc-card-bg: linear-gradient(145deg, rgba(255, 255, 255, .84) 0%, rgba(246, 253, 249, .72) 100%);
        --bc-card-border: rgba(16, 185, 129, .22);
        --bc-card-border-top: rgba(16, 185, 129, .45);
        --bc-card-shadow: 0 8px 28px rgba(6, 78, 59, .07), inset 0 1px 0 rgba(255, 255, 255, .95);
        --bc-card-hover-border: rgba(16, 185, 129, .50);
        --bc-card-hover-shadow: 0 12px 32px rgba(6, 78, 59, .12), inset 0 1px 0 rgba(255, 255, 255, 1);
        color: var(--ph-ink, #0f172a);
        background: linear-gradient(160deg, rgba(255, 255, 255, .52) 0%, rgba(236, 253, 245, .42) 100%);
        border: 1px solid rgba(16, 185, 129, .18);
    }
    #baoCaoPage::before {
        content: ""; position: absolute; inset: 0; z-index: -1; pointer-events: none; border-radius: inherit;
        background: radial-gradient(520px 340px at 8% 6%, rgba(16, 185, 129, .12), transparent 70%),
        radial-gradient(560px 380px at 92% 22%, rgba(132, 204, 22, .10), transparent 70%),
        radial-gradient(620px 420px at 30% 96%, rgba(45, 212, 191, .10), transparent 70%);
    }

    /* ============ 2. CHE DO TOI (DARK EMERALD GLASSMORPHISM - khi html[data-theme="dark"]) ============ */
    html[data-theme="dark"] #baoCaoPage {
        color-scheme: dark;
        --ph-ink: #e8f5ee; --ph-ink-2: #cfeadb; --ph-muted: #93b5a3; --ph-line: rgba(150, 255, 200, .11);
        --ph-accent: #4ade80; --ph-accent-fill: #4ade80; --ph-accent-hover: #86efac; --ph-accent-fg: #04130b;
        --ph-accent-soft: rgba(74, 222, 128, .14); --ph-accent-soft-2: rgba(74, 222, 128, .24); --ph-ring: rgba(74, 222, 128, .28);
        --ph-field-bg: rgba(6, 20, 13, .55); --ph-field-border: rgba(150, 255, 200, .30);
        --ph-ok-fg: #4ade80; --ph-bad-fg: #fb7185;
        --bc-card-bg: linear-gradient(145deg, rgba(255, 255, 255, .065) 0%, rgba(255, 255, 255, .02) 100%);
        --bc-card-border: rgba(255, 255, 255, .12);
        --bc-card-border-top: rgba(154, 205, 50, .32);
        --bc-card-shadow: 0 8px 32px rgba(0, 0, 0, .35), inset 0 1px 0 rgba(255, 255, 255, .08);
        --bc-card-hover-border: rgba(154, 205, 50, .45);
        --bc-card-hover-shadow: 0 12px 36px rgba(0, 0, 0, .42), inset 0 1px 0 rgba(255, 255, 255, .1);
        color: var(--ph-ink);
        background: linear-gradient(160deg, #071a12 0%, #0a2418 52%, #06140d 100%);
        border: 1px solid rgba(150, 255, 200, .12);
    }
    html[data-theme="dark"] #baoCaoPage::before {
        background: radial-gradient(520px 340px at 8% 6%, rgba(45, 212, 191, .20), transparent 70%),
        radial-gradient(560px 380px at 92% 22%, rgba(154, 205, 50, .15), transparent 70%),
        radial-gradient(620px 420px at 30% 96%, rgba(16, 185, 129, .16), transparent 70%);
    }

    /* ap dung chat lieu kinh cho card theo bien theme */
    #baoCaoPage .card {
        background: var(--bc-card-bg);
        -webkit-backdrop-filter: blur(14px); backdrop-filter: blur(14px);
        border: 1px solid var(--bc-card-border);
        border-top-color: var(--bc-card-border-top);
        border-radius: 16px;
        box-shadow: var(--bc-card-shadow);
        transition: transform .25s ease, border-color .25s ease, box-shadow .25s ease, background .25s ease;
        min-width: 0;
    }
    #baoCaoPage .card:hover {
        transform: translateY(-2px);
        border-color: var(--bc-card-hover-border);
        box-shadow: var(--bc-card-hover-shadow);
    }
    #baoCaoPage .card.table-wrap:hover, #baoCaoPage .toolbar.card:hover { transform: none; }
    #baoCaoPage .section-title { color: var(--ph-ink); margin: 8px 0 12px; }

    /* ============ 3. CHONG TRAN BANG & VUA KHUNG O 100% ZOOM ============ */
    #baoCaoPage .grid-4, #baoCaoPage .grid-2e, #baoCaoPage .bc-split { gap: 22px; margin-bottom: 24px; }
    #baoCaoPage .bc-split { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1.35fr); }
    #baoCaoPage .grid-2e { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); }
    #baoCaoPage .bc-split > *, #baoCaoPage .grid-2e > *, #baoCaoPage .grid-4 > * { min-width: 0; max-width: 100%; }
    #baoCaoPage .card { padding-bottom: 22px; }
    #baoCaoPage .card.table-wrap { padding-bottom: 0; }
    #baoCaoPage .tbl-scroll { width: 100%; overflow-x: auto; -webkit-overflow-scrolling: touch; padding-bottom: 6px; }
    #baoCaoPage .tbl th, #baoCaoPage .tbl td { padding: 11px 12px; }
    #baoCaoPage .tbl .sku { white-space: nowrap; min-width: 180px; max-width: 240px; overflow: hidden; text-overflow: ellipsis; }

    /* man hinh laptop / desktop 100% zoom (<= 1536px): thu gon padding bang 2 cot de khong bi cat cot phai */
    @media (max-width: 1536px) {
        #baoCaoPage .grid-2e .tbl th,
        #baoCaoPage .grid-2e .tbl td,
        #baoCaoPage .bc-split .tbl th,
        #baoCaoPage .bc-split .tbl td { padding: 9px 7px; font-size: 12.5px; }
        #baoCaoPage .grid-2e .tbl .num,
        #baoCaoPage .bc-split .tbl .num { white-space: nowrap; }
    }

    @media (max-width: 1100px) {
        #baoCaoPage .bc-split, #baoCaoPage .grid-2e { grid-template-columns: minmax(0, 1fr); }
        #baoCaoPage .grid-4 { grid-template-columns: repeat(2, minmax(0, 1fr)); }
        #baoCaoPage .tb-search { flex-basis: 100%; }
        #baoCaoPage .tb-actions { margin-left: 0; }
    }

    /* ============ IN A4 ============ */
    @page { size: A4 portrait; margin: 12mm; }
    @media print {
        html, body { background: #fff !important; height: auto !important; overflow: visible !important; }
        body::before, body::after { display: none !important; }
        body > *:not(main) { display: none !important; }
        .main { margin: 0 !important; padding: 0 !important; min-height: 0 !important; }
        .main > *:not(#baoCaoPage) { display: none !important; }
        #baoCaoPage .toolbar, #baoCaoPage .no-print { display: none !important; }

        * { animation: none !important; transition: none !important; transform: none !important; filter: none !important;
            backdrop-filter: none !important; -webkit-backdrop-filter: none !important; box-shadow: none !important; text-shadow: none !important; }
        #baoCaoPage, #baoCaoPage * { overflow: visible !important; background: #fff !important; color: #111 !important; border-color: #ddd !important; }

        #baoCaoPage { width: 100% !important; max-width: 100% !important; font-size: 9pt; padding: 0 !important; border-radius: 0 !important; background: #fff !important; border: none !important; }
        #baoCaoPage::before { display: none !important; }
        #baoCaoPage .print-head { display: block; text-align: center; margin: 0 0 12px; padding-bottom: 8px; border-bottom: 2px solid #111; }
        #baoCaoPage .print-head h1 { font-size: 16pt; margin: 0 0 4px; }
        #baoCaoPage .print-head p { font-size: 9pt; margin: 0; color: #444 !important; }

        #baoCaoPage .grid-4 { display: grid !important; grid-template-columns: repeat(4, minmax(0, 1fr)) !important; gap: 8px !important; margin-bottom: 10px !important; }
        #baoCaoPage .bc-split, #baoCaoPage .grid-2e { display: block !important; margin: 0 !important; }
        #baoCaoPage .card { background: #ffffff !important; backdrop-filter: none !important; -webkit-backdrop-filter: none !important;
            box-shadow: none !important; border: 1px solid #d1d5db !important; border-radius: 6px !important; padding: 8px 10px !important; margin: 0 0 10px !important;
            width: 100% !important; max-width: 100% !important; box-sizing: border-box; }
        #baoCaoPage .stat { gap: 6px; }
        #baoCaoPage .stat .ico { display: none !important; }
        #baoCaoPage .stat strong { font-size: 12pt !important; }
        #baoCaoPage .stat .kpi-ten, #baoCaoPage .stat .kpi-tieu { white-space: normal !important; }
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
            <div><span class="kpi-tieu">SP bán chạy (T<em id="kpiBanChayThang">${fn:substring(thangTopSp, 5, 7)}/${fn:substring(thangTopSp, 0, 4)}</em>)</span>
                <strong class="kpi-ten" id="kpiBanChayTen" title="<c:out value="${empty noiBat.soLuongCaoNhat ? '' : noiBat.soLuongCaoNhat.tenSanPham}"/>"><c:out value="${empty noiBat.soLuongCaoNhat ? '—' : noiBat.soLuongCaoNhat.tenSanPham}"/></strong>
                <small id="kpiBanChayChiTiet"><c:if test="${not empty noiBat.soLuongCaoNhat}">Đã bán: ${noiBat.soLuongCaoNhat.soLuong} sp · ${ph:tien(noiBat.soLuongCaoNhat.doanhThu)}</c:if></small></div>
        </div>
        <div class="card stat">
            <div class="ico"><svg class="ic" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M8 8l8 8M16 8l-8 8"/></svg></div>
            <div><span>Đơn hủy</span><strong>${kpi.soDonHuy}</strong>
                <small>Hoàn trả: chưa hỗ trợ · Thất thoát: ${ph:tien(kpi.thatThoat)}</small></div>
        </div>
    </div>

    <div class="bc-split">
        <div class="card">
            <div class="chart-head"><h3>Doanh thu &amp; số đơn ${theoThang ? '(theo tháng)' : '(theo ngày)'}</h3></div>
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
            <h3>Tỷ trọng doanh thu theo danh mục</h3>
            <canvas id="bdDanhMuc" height="150"></canvas>
            <p class="muted" id="bdDanhMucRong" style="display:none">Không có dữ liệu trong kỳ</p>
            <p class="muted">Tính theo thành tiền sản phẩm, chưa trừ phiếu giảm giá của hóa đơn.</p>
        </div>
        <div class="card">
            <h3>Cơ cấu phương thức thanh toán</h3>
            <canvas id="bdThanhToan" height="150"></canvas>
            <p class="muted" id="bdThanhToanRong" style="display:none">Không có dữ liệu trong kỳ</p>
            <p class="muted">Đơn online chưa ghi nhận phương thức nên nằm ở nhóm riêng.</p>
        </div>
    </div>

    <div class="card" style="margin-bottom:24px">
        <div class="chart-head"><h3>Top sản phẩm bán chạy – tháng <span id="thangTopSpNhan"></span></h3></div>
        <div class="chart-box" id="bdTopSpBox" style="height:200px"><canvas id="bdTopSp"></canvas></div>
        <p class="muted" id="bdTopSpRong" style="display:none">Không có dữ liệu trong tháng này</p>
    </div>

    <div class="grid-2e">
        <div class="card">
            <h3>Hiệu suất nhân viên</h3>
            <div class="tbl-scroll">
                <table class="tbl" data-loc>
                    <tr><th>#</th><th>Nhân viên</th><th class="num">Đơn</th><th class="num">POS</th><th class="num">ONLINE</th><th class="num">Doanh thu</th><th class="num">TB/đơn</th><th class="num">Tỷ trọng</th></tr>
                    <c:forEach items="${nhanVien}" var="r">
                        <tr><td>${r.hang}</td><td>${r.hoTen}</td><td class="num">${r.soDon}</td><td class="num">${r.soDonTaiQuay}</td><td class="num">${r.soDonOnline}</td>
                            <td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${ph:tien(r.tbDon)}</td><td class="num">${r.tyTrong}%</td></tr>
                    </c:forEach>
                    <c:if test="${empty nhanVien}"><tr><td colspan="8" class="empty">Không có dữ liệu</td></tr></c:if>
                </table>
            </div>
            <p class="muted">Nhân viên = người xác nhận đơn. Chỉ tính đơn hoàn thành.</p>
        </div>

        <div class="card">
            <h3>Cơ cấu doanh thu</h3>
            <div class="tbl-scroll">
                <table class="tbl" data-loc>
                    <tr><th>Kênh bán</th><th class="num">Số đơn</th><th class="num">Doanh thu</th><th class="num">Tỷ trọng</th></tr>
                    <c:forEach items="${coCauKenh}" var="r">
                        <tr><td>${r.ten}</td><td class="num">${r.soDon}</td><td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${r.tyTrong}%</td></tr>
                    </c:forEach>
                </table>
            </div>
            <div class="tbl-scroll" style="margin-top:12px">
                <table class="tbl" data-loc>
                    <tr><th>Phương thức thanh toán</th><th class="num">Số đơn</th><th class="num">Doanh thu</th><th class="num">Tỷ trọng</th></tr>
                    <c:forEach items="${coCauThanhToan}" var="r">
                        <tr><td>${r.ten}</td><td class="num">${r.soDon}</td><td class="num">${ph:tien(r.doanhThu)}</td><td class="num">${r.tyTrong}%</td></tr>
                    </c:forEach>
                    <c:if test="${empty coCauThanhToan}"><tr><td colspan="4" class="empty">Không có dữ liệu</td></tr></c:if>
                </table>
            </div>
            <div class="tbl-scroll" style="margin-top:12px">
                <table class="tbl" data-loc>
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
    </div>

    <div class="section-title">Hóa đơn đối soát trong kỳ (${hoaDon.size()} hóa đơn<c:if test="${hoaDon.size() > 500}">, hiển thị 500 đầu — file Excel có đầy đủ</c:if>)</div>
    <div class="card table-wrap allow-break" style="padding:0">
        <div class="tbl-scroll" style="padding-bottom:0">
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
                        <td class="tt-cell"><c:choose>
                            <c:when test="${h.thanhToanChiTiet.size() > 1}"><c:forEach items="${h.thanhToanChiTiet}" var="khoan"><div class="tt-line"><c:out value="${khoan}"/></div></c:forEach></c:when>
                            <c:otherwise><c:out value="${h.phuongThuc}"/></c:otherwise>
                        </c:choose></td>
                        <td class="num">${ph:tien(h.tongTien)}</td>
                        <td class="num">${ph:tien(h.soTienGiam)}</td>
                        <td><span class="badge ${h.trangThai}">${ph:nhan(h.trangThai)}</span></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty hoaDon}"><tr><td colspan="10" class="empty">Không có hóa đơn trong kỳ</td></tr></c:if>
            </table>
        </div>
    </div>

    <%-- CA BAN HANG: dong tien cac ca da dong trong ky (BaoCaoService.layCaBanHang / tongHopCa) --%>
    <div class="section-title">Ca bán hàng đã chốt trong kỳ (${tongCa.soCa} ca)</div>
    <div class="card table-wrap allow-break" style="padding:0">
        <div class="tbl-scroll" style="padding-bottom:0">
            <table class="tbl">
                <tr><th>Ca</th><th>Thu ngân</th><th>Đóng ca</th><th class="num">Doanh thu bán hàng</th><th class="num">Tiền mặt</th><th class="num">QR / CK</th><th class="num">Thẻ</th>
                    <th class="num">Khách đưa (tiền mặt)</th><th class="num">Tiền thừa trả khách</th><th class="num">Thu phát sinh</th><th class="num">Chi phát sinh</th><th class="num">Chênh lệch két</th></tr>
                <c:forEach items="${caBanHang}" var="c">
                    <tr>
                        <td><a class="code" href="${ctx}/wp-admin/ca-ban-hang?id=${c.maCa}">#${c.maCa}</a></td>
                        <td><c:out value="${c.nhanVien}"/></td>
                        <td>${ph:ngayGio(c.dongCa)}</td>
                        <td class="num">${ph:tien(c.doanhThu)}</td>
                        <td class="num">${ph:tien(c.doanhThuTienMat)}</td>
                        <td class="num">${ph:tien(c.doanhThuQr)}</td>
                        <td class="num">${ph:tien(c.doanhThuThe)}</td>
                        <td class="num">${ph:tien(c.tienNhan)}</td>
                        <td class="num">${ph:tien(c.tienThua)}</td>
                        <td class="num">+ ${ph:tien(c.thuPhatSinh)}</td>
                        <td class="num">- ${ph:tien(c.chiPhatSinh)}</td>
                        <td class="num">${ph:tien(c.chenhLech)}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty caBanHang}"><tr><td colspan="12" class="empty">Không có ca nào được chốt trong kỳ</td></tr></c:if>
                <c:if test="${not empty caBanHang}">
                    <tr><td colspan="3"><b>TỔNG</b></td>
                        <td class="num"><b>${ph:tien(tongCa.doanhThu)}</b></td><td class="num"><b>${ph:tien(tongCa.doanhThuTienMat)}</b></td>
                        <td class="num"><b>${ph:tien(tongCa.doanhThuQr)}</b></td><td class="num"><b>${ph:tien(tongCa.doanhThuThe)}</b></td>
                        <td class="num"><b>${ph:tien(tongCa.tienNhan)}</b></td><td class="num"><b>${ph:tien(tongCa.tienThua)}</b></td>
                        <td class="num"><b>+ ${ph:tien(tongCa.thuPhatSinh)}</b></td><td class="num"><b>- ${ph:tien(tongCa.chiPhatSinh)}</b></td>
                        <td class="num"><b>${ph:tien(tongCa.chenhLech)}</b></td></tr>
                    <tr><td colspan="12" class="muted">Dòng tiền ròng của các ca = doanh thu bán hàng + thu phát sinh - chi phát sinh =
                        <b>${ph:tien(tongCa.dongTienRong)}</b>. Tiền thừa trả khách là tiền trả lại, không cộng / trừ vào doanh thu (doanh thu đã là số tiền thực thu).</td></tr>
                </c:if>
            </table>
        </div>
    </div>

</div><%-- /#baoCaoPage --%>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
    const CTX = '${ctx}';
    const form = document.getElementById('locForm');
    const vnd = n => new Intl.NumberFormat('vi-VN').format(n) + ' ₫';
    const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));

    const DATA = ${chartData};
    const so = n => new Intl.NumberFormat('vi-VN').format(n);
    const MAU_RGB = ['154,205,50', '56,189,248', '245,165,36', '244,114,128', '167,139,250', '45,212,191', '244,114,182', '148,163,184'];
    const rgba = (i, a) => 'rgba(' + MAU_RGB[i % MAU_RGB.length] + ',' + a + ')';

    // Nhan dien che do Sang / Toi tu attribute data-theme cua theme.js
    let dangIn = false;
    const laToi = () => !dangIn && document.documentElement.getAttribute('data-theme') === 'dark';
    const mauChu = () => dangIn ? '#111111' : (laToi() ? '#cfeadb' : '#1e293b');
    const mauLuoi = () => dangIn ? 'rgba(0,0,0,.10)' : (laToi() ? 'rgba(255,255,255,.06)' : 'rgba(15,23,42,.08)');
    const luoi = () => ({ color: () => mauLuoi(), borderDash: [4, 4] });

    Chart.defaults.color = mauChu();
    Object.assign(Chart.defaults.plugins.tooltip, {
        backgroundColor: laToi() ? 'rgba(10, 25, 18, 0.90)' : 'rgba(255, 255, 255, 0.96)',
        borderColor: laToi() ? 'rgba(154, 205, 50, 0.45)' : 'rgba(16, 185, 129, 0.35)',
        borderWidth: 1, cornerRadius: 10, padding: 12,
        titleColor: laToi() ? '#e8f5ee' : '#0f172a',
        bodyColor: laToi() ? '#cfeadb' : '#334155',
        boxPadding: 4
    });

    function gradDoc(c) { const a = c.chart.chartArea; if (!a) return rgba(0, .6);
        const g = c.chart.ctx.createLinearGradient(0, a.top, 0, a.bottom); g.addColorStop(0, 'rgba(154,205,50,0.82)'); g.addColorStop(1, 'rgba(154,205,50,0.14)'); return g; }
    function gradNgang(c) { const a = c.chart.chartArea; if (!a) return rgba(0, .6);
        const g = c.chart.ctx.createLinearGradient(a.left, 0, a.right, 0); g.addColorStop(0, 'rgba(154,205,50,0.24)'); g.addColorStop(1, 'rgba(154,205,50,0.85)'); return g; }

    // 1) Cot + duong: doanh thu va so don
    const chart = new Chart(document.getElementById('bieuDo'), {
        type: 'bar',
        data: { labels: DATA.thoiGian.nhan, datasets: [
                { type: 'bar', label: 'Doanh thu thuần', data: DATA.thoiGian.doanhThu, backgroundColor: gradDoc, borderColor: '#84cc16', borderWidth: 1.5,
                    borderRadius: 6, borderSkipped: 'bottom', yAxisID: 'y', order: 2 },
                { type: 'line', label: 'Số đơn thành công', data: DATA.thoiGian.soDon, borderColor: '#0284c7', backgroundColor: '#38bdf8',
                    tension: .3, borderWidth: 2, pointRadius: 4, pointBackgroundColor: '#38bdf8', pointBorderColor: '#ffffff', pointBorderWidth: 1.5,
                    yAxisID: 'y1', order: 1 }] },
        options: { interaction: { mode: 'index', intersect: false },
            plugins: { tooltip: { callbacks: { label: c => c.dataset.yAxisID === 'y1' ? c.dataset.label + ': ' + so(c.parsed.y) : c.dataset.label + ': ' + vnd(c.parsed.y) } } },
            scales: { x: { grid: { display: false }, border: { display: false } },
                y: { beginAtZero: true, grid: luoi(), border: { display: false }, ticks: { callback: v => so(v) } },
                y1: { position: 'right', beginAtZero: true, grid: { drawOnChartArea: false }, border: { display: false }, ticks: { precision: 0 } } } }
    });

    // 2) + 3) Doughnut: danh muc san pham, phuong thuc thanh toan
    function veDoughnut(idCanvas, nhan, giaTri) {
        const cv = document.getElementById(idCanvas);
        if (!giaTri.some(v => Number(v) > 0)) { cv.style.display = 'none'; document.getElementById(idCanvas + 'Rong').style.display = ''; return null; }
        const tong = giaTri.reduce((a, b) => a + Number(b), 0);
        return new Chart(cv, { type: 'doughnut',
            data: { labels: nhan, datasets: [{ data: giaTri, backgroundColor: nhan.map((_, i) => rgba(i, 0.85)),
                    borderColor: () => laToi() ? 'rgba(13, 31, 22, 0.85)' : 'rgba(255, 255, 255, 0.90)', borderWidth: 2, hoverOffset: 8 }] },
            options: { aspectRatio: 1.8, cutout: '58%', layout: { padding: 10 }, plugins: { legend: { position: 'right' },
                    tooltip: { callbacks: { label: c => ' ' + c.label + ': ' + vnd(c.parsed) + ' (' + (tong > 0 ? (c.parsed * 100 / tong).toFixed(1) : '0.0') + '%)' } } } } });
    }
    const bdDanhMuc = veDoughnut('bdDanhMuc', DATA.danhMuc.nhan, DATA.danhMuc.doanhThu);
    const bdThanhToan = veDoughnut('bdThanhToan', DATA.thanhToan.nhan, DATA.thanhToan.doanhThu);

    // 4) Cot ngang: Top san pham ban chay
    let spTen = DATA.topSp.tenSanPham, spDoanhThu = DATA.topSp.doanhThu, spSku = DATA.topSp.nhan;
    const cat = (t, n) => { t = String(t || ''); return t.length > n ? t.substring(0, n - 1) + '…' : t; };
    const nhanSpTop = () => spSku.map((sku, i) => [cat(spTen[i], 28), sku]);
    const veSoLuong = { id: 'veSoLuong', afterDatasetsDraw(c) {
            const ds = c.data.datasets[0], meta = c.getDatasetMeta(0), g = c.ctx;
            g.save(); g.fillStyle = mauChu(); g.font = '700 13px sans-serif'; g.textBaseline = 'middle';
            meta.data.forEach((bar, i) => g.fillText(ds.data[i] + ' sp', bar.x + 8, bar.y));
            g.restore();
        } };
    const bdTopSp = new Chart(document.getElementById('bdTopSp'), {
        type: 'bar',
        data: { labels: nhanSpTop(), datasets: [{ label: 'Số lượng bán', data: DATA.topSp.soLuong, backgroundColor: gradNgang,
                borderColor: '#84cc16', borderWidth: 1.5, barThickness: 26, maxBarThickness: 26, borderRadius: 6 }] },
        options: { indexAxis: 'y', maintainAspectRatio: false, layout: { padding: { right: 56 } },
            plugins: { legend: { display: false },
                tooltip: { callbacks: { title: it => (spTen[it[0].dataIndex] || '') + ' (' + (spSku[it[0].dataIndex] || '') + ')',
                        label: c => 'Đã bán: ' + so(c.parsed.x) + ' sp | Doanh thu: ' + vnd(spDoanhThu[c.dataIndex] || 0) } } },
            scales: { x: { beginAtZero: true, ticks: { precision: 0 }, suggestedMax: 5, grid: luoi(), border: { display: false } },
                y: { ticks: { autoSkip: false, font: { size: 12 } }, grid: { display: false }, border: { display: false } } } },
        plugins: [veSoLuong]
    });

    function capNhatTopSp() {
        const n = spSku.length, max = Math.max.apply(null, bdTopSp.data.datasets[0].data.concat([0]));
        document.getElementById('bdTopSpBox').style.height = Math.max(160, 70 + n * 46) + 'px';
        bdTopSp.options.scales.x.suggestedMax = Math.max(5, Math.ceil(max * 1.2));
        bdTopSp.update(); bdTopSp.resize();
    }

    // Dong bo mau toan bo 4 bieu do khi bam cong tac Sang/Toi hoac khi in A4
    function dongBoMauBieuDo() {
        const chu = mauChu();
        const toi = laToi();
        Chart.defaults.color = chu;
        Object.assign(Chart.defaults.plugins.tooltip, {
            backgroundColor: toi ? 'rgba(10, 25, 18, 0.90)' : 'rgba(255, 255, 255, 0.96)',
            borderColor: toi ? 'rgba(154, 205, 50, 0.45)' : 'rgba(16, 185, 129, 0.35)',
            titleColor: toi ? '#e8f5ee' : '#0f172a',
            bodyColor: toi ? '#cfeadb' : '#334155'
        });
        [chart, bdTopSp, bdDanhMuc, bdThanhToan].forEach(c => {
            if (!c) return;
            if (c.options.scales) {
                Object.values(c.options.scales).forEach(ax => { if (ax.ticks) ax.ticks.color = chu; });
            }
            if (c.options.plugins?.legend?.labels) c.options.plugins.legend.labels.color = chu;
            c.update('none');
        });
    }
    new MutationObserver(dongBoMauBieuDo).observe(document.documentElement, { attributes: true, attributeFilter: ['data-theme'] });

    const dmyThang = v => v ? v.split('-').reverse().join('/') : '';
    function hienTopSp(co) {
        document.getElementById('bdTopSpBox').style.display = co ? '' : 'none';
        document.getElementById('bdTopSpRong').style.display = co ? 'none' : '';
    }
    hienTopSp(DATA.topSp.nhan.length > 0);
    capNhatTopSp();
    document.getElementById('thangTopSpNhan').textContent = dmyThang(document.getElementById('thangTopSp').value);

    // dau trang in + ep bieu do vua kho A4 (~680px) roi tra lai sau khi in
    const dmy = v => v ? v.split('-').reverse().join('/') : '';
    function capNhatKyIn() {
        document.getElementById('inKy').textContent = 'Kỳ báo cáo: ' + dmy(form.tuNgay.value) + ' – ' + dmy(form.denNgay.value)
            + '  |  Kênh: ' + form.kenh.selectedOptions[0].text + '  |  In lúc: ' + new Date().toLocaleString('vi-VN');
    }
    window.addEventListener('beforeprint', () => {
        capNhatKyIn(); dangIn = true; dongBoMauBieuDo(); chart.resize(680, 250); bdTopSp.resize(680, Math.max(160, 70 + spSku.length * 46));
        [bdDanhMuc, bdThanhToan].forEach(c => { if (c) c.resize(330, 200); });
    });
    window.addEventListener('afterprint', () => {
        dangIn = false; dongBoMauBieuDo();
        [chart, bdTopSp, bdDanhMuc, bdThanhToan].forEach(c => { if (c) c.resize(); });
    });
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
                form.thangTopSp.value = thang;

                spTen = ds.map(r => r.tenSanPham); spDoanhThu = ds.map(r => r.doanhThu); spSku = ds.map(r => r.maHang);
                bdTopSp.data.labels = nhanSpTop();
                bdTopSp.data.datasets[0].data = ds.map(r => r.soLuong);
                hienTopSp(ds.length > 0); capNhatTopSp();
                document.getElementById('thangTopSpNhan').textContent = dmyThang(thang);
                document.getElementById('kpiBanChayThang').textContent = dmyThang(thang);
                const tenKpi = document.getElementById('kpiBanChayTen');
                tenKpi.textContent = ds.length ? ds[0].tenSanPham : '—'; tenKpi.title = ds.length ? ds[0].tenSanPham : '';
                document.getElementById('kpiBanChayChiTiet').textContent = ds.length ? 'Đã bán: ' + ds[0].soLuong + ' sp · ' + vnd(ds[0].doanhThu) : '';
                locBang(document.getElementById('timNhanh').value);
            })
            .catch(() => alert('Không tải được Top sản phẩm.'));
    });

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
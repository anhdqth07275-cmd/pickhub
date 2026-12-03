/* Chuong thong bao don hang moi - assets/thong-bao.js
   Nap trong header.jspf: <script src=".../thong-bao.js" data-ctx="${ctx}" defer></script>
   Hoi API moi 8 giay (tam dung khi tab an), cap nhat cham do + danh sach khong can F5. */
(function () {
    'use strict';
    var script = document.currentScript;
    var base = script ? (script.dataset.ctx || '') : '';
    var bell = document.getElementById('phBell');
    if (!bell) return;

    // chuyen chuong ra <body>: position:fixed luon tinh theo man hinh, khong bi hieu ung/animation cua .main lam lech
    if (bell.parentNode !== document.body) document.body.appendChild(bell);


    var btn = document.getElementById('phBellBtn');
    var badge = document.getElementById('phBellBadge');
    var list = document.getElementById('phBellList');
    var btnAll = document.getElementById('phBellAll');
    var CHU_KY = 8000, TOI_DA_LOI = 5;
    var truoc = null, dangTai = false, soLoi = 0, timer = null;

    var esc = function (s) {
        return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
        });
    };
    var tien = function (n) { return new Intl.NumberFormat('vi-VN').format(n || 0) + 'đ'; };

    function ve(d) {
        var n = d.unreadCount || 0;
        badge.hidden = n === 0;
        badge.textContent = n > 99 ? '99+' : n;
        btn.setAttribute('aria-label', n ? ('Thông báo, ' + n + ' chưa đọc') : 'Thông báo');
        btnAll.disabled = n === 0;

        if (truoc !== null && n > truoc) {            // co thong bao moi -> chuong lac
            bell.classList.remove('ring'); void bell.offsetWidth; bell.classList.add('ring');
        }
        truoc = n;

        if (!d.items || !d.items.length) { list.innerHTML = '<div class="ph-bell-empty">Chưa có thông báo nào</div>'; return; }
        list.innerHTML = d.items.map(function (t) {
            var tq = t.kenh === 'Tại quầy';
            return '<a class="ph-noti' + (t.daDoc ? '' : ' unread') + '" data-id="' + t.id + '" href="' + esc(base + (t.duongDan || '#')) + '">' +
                '<span class="dot"></span>' +
                '<span class="t1">' + (t.kenh ? '<span class="kenh' + (tq ? ' tq' : '') + '">[' + esc(t.kenh) + ']</span>' : '') +
                '<span class="ma">#' + esc(t.maTraCuu) + '</span></span>' +
                '<span class="tien">' + tien(t.tongTien) + '</span>' +
                '<span class="gio">' + esc(t.thoiGian) + '</span></a>';
        }).join('');
    }

    function goi(url, method) {
        return fetch(base + url, {
            method: method || 'GET', credentials: 'same-origin', cache: 'no-store', keepalive: method === 'POST',
            headers: { 'X-Requested-With': 'fetch' }
        }).then(function (r) {
            // het phien -> filter chuyen ve trang dang nhap (HTML) -> coi la loi
            if (!r.ok || (r.headers.get('content-type') || '').indexOf('json') < 0) throw new Error('HTTP ' + r.status);
            return r.json();
        });
    }

    function tai() {
        if (dangTai || document.hidden) return;
        dangTai = true;
        goi('/wp-admin/thong-bao/danh-sach?gioiHan=15').then(function (d) { soLoi = 0; ve(d); })
            .catch(function () { if (++soLoi >= TOI_DA_LOI) dung(); })
            .then(function () { dangTai = false; });
    }
    function chay() { if (!timer) { tai(); timer = setInterval(tai, CHU_KY); } }
    function dung() { clearInterval(timer); timer = null; }

    // danh dau tat ca da doc
    btnAll.addEventListener('click', function (e) {
        e.preventDefault();
        goi('/wp-admin/thong-bao/doc-tat-ca', 'POST').then(ve).catch(function () { });
    });

    // bam 1 thong bao: danh dau da doc roi chuyen toi chi tiet don
    list.addEventListener('click', function (e) {
        var a = e.target.closest('.ph-noti');
        if (!a) return;
        if (a.classList.contains('unread')) {
            e.preventDefault();
            var href = a.href;
            goi('/wp-admin/thong-bao/doc?id=' + encodeURIComponent(a.dataset.id), 'POST')
                .catch(function () { }).then(function () { location.href = href; });
        }
    });

    // bam chuong de mo/dong (man hinh cam ung); hover da mo bang CSS
    btn.addEventListener('click', function (e) { e.stopPropagation(); bell.classList.toggle('open'); });
    document.addEventListener('click', function (e) { if (!bell.contains(e.target)) bell.classList.remove('open'); });
    document.addEventListener('keydown', function (e) { if (e.key === 'Escape') bell.classList.remove('open'); });

    // tab an thi dung hoi; quay lai thi cap nhat ngay
    document.addEventListener('visibilitychange', function () { if (!document.hidden) { soLoi = 0; chay(); tai(); } });
    chay();
})();

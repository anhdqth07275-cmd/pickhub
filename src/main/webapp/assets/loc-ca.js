/* ============================================================================
 * LOC CA LAM VIEC (dung chung POS + Admin). Khong goi them API / SQL: moi ca da nam san trong <option data-*>.
 *
 * note code nhu nay nhe ban:
 *  - Chi hien cac ca CO GIAO voi khoang [Tu ngay, Den ngay] dang chon. Chua chon ngay (Admin) thi hien het.
 *  - Moi option hien: "dd/MM/yyyy - Ca N (gio mo - gio dong) - Ten nhan vien" -> o select-search.js tim duoc theo ngay / ten / gio.
 *  - Sap xep ca MOI NHAT len dau (loc 1 thang thi ca gan day nam tren cung).
 *  - Doi ngay -> danh sach ca doi theo; ca dang chon khong con thuoc khoang ngay thi quay ve "Tat ca cac ca".
 * ========================================================================== */
(function () {
    'use strict';
    var chon = document.getElementById('loc-ca');
    if (!chon) return;
    var form = chon.form;
    var tu = form.querySelector('input[name="tuNgay"]');
    var den = form.querySelector('input[name="denNgay"]');
    if (!tu || !den) return;

    var dauTien = chon.options[0];                 // "Tat ca cac ca"
    var tatCa = [];                                // ban goc moi ca, cu nhat truoc (server da sap)
    for (var i = 1; i < chon.options.length; i++) tatCa.push(chon.options[i]);
    var dangChon = chon.value;

    function ngayVN(iso) { var p = iso.split('-'); return p[2] + '/' + p[1] + '/' + p[0]; }

    function locCa() {
        var t = tu.value || '0000-01-01';
        var d = den.value || tu.value || '9999-12-31';
        var giu = chon.value || dangChon;
        while (chon.options.length) chon.remove(0);
        chon.add(dauTien);
        var coGiu = false;
        for (var k = tatCa.length - 1; k >= 0; k--) {          // moi nhat truoc
            var o = tatCa[k];
            var mo = o.getAttribute('data-ngay-mo');
            var dong = o.getAttribute('data-ngay-dong') || '9999-12-31';    // ca dang mo: chua co ngay dong
            if (mo <= d && dong >= t) {
                var gioDong = o.getAttribute('data-gio-dong');
                o.textContent = ngayVN(mo) + ' - Ca ' + o.getAttribute('data-stt')
                    + ' (' + o.getAttribute('data-gio-mo') + ' - ' + (gioDong ? gioDong : 'nay') + ') - ' + o.getAttribute('data-nv')
                    + (o.getAttribute('data-dang-mo') === 'true' ? ' (đang mở)' : '');
                o.selected = (o.value === giu);
                if (o.value === giu) coGiu = true;
                chon.add(o);
            }
        }
        if (!coGiu) chon.value = '';
        dangChon = '';
    }
    // ---------- chon nhanh khoang ngay (nut co thuoc tinh data-nhanh = homNay | 7ngay | thangNay) ----------
    function iso(d) { return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0'); }
    Array.prototype.forEach.call(form.querySelectorAll('[data-nhanh]'), function (nut) {
        nut.addEventListener('click', function () {
            var nay = new Date(), dau = new Date();
            var kieu = nut.getAttribute('data-nhanh');
            if (kieu === '7ngay') dau.setDate(nay.getDate() - 6);
            if (kieu === 'thangNay') dau = new Date(nay.getFullYear(), nay.getMonth(), 1);
            tu.value = iso(dau); den.value = iso(nay);
            locCa();
        });
    });
    tu.addEventListener('change', locCa);
    den.addEventListener('change', locCa);
    locCa();
})();

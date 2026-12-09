/* ============================================================================
 * PickHub POS - logic man hinh ban hang (JavaScript thuan, khong thu vien).
 * Trang thai nhieu hoa don (tab) luu o localStorage nen F5 / mat dien van con.
 * Gia gui len server KHONG duoc tin: server tinh lai gia + kiem tra ton khi thanh toan.
 * TON KHO: them hang vao gio -> server TRU NGAY soLuongTon (bang GiuHangPos nho phan da giu); giam / xoa / huy gio -> HOAN lai.
 * Moi lan sua gio, trinh duyet gui NGUYEN trang thai gio (idempotent) nen F5 / gui lai khong tru dup. Thanh toan KHONG tru ton lan hai.
 * ========================================================================== */
(function () {
    'use strict';
    var KHOA_LUU = 'pickhub_pos_bills_v1';
    var bills = [];
    var dangChon = 0;
    var trangHienTai = 1;
    var hen = null;
    // note code nhu nay nhe ban: 1 diem = GIA_DIEM dong (server gui ve luc tai trang, mac dinh 1.000); toi da SO_TAB_TOI_DA tab hoa don cung luc
    var GIA_DIEM = 1000;
    var DIEM_TOI_THIEU = 10, TY_LE_TOI_DA = 50, daCoCauHinh = false;
    var SO_TAB_TOI_DA = 10;

    // ---------- tien ich ----------
    function $(id) { return document.getElementById(id); }
    function tien(n) { return Math.round(Number(n) || 0).toLocaleString('vi-VN'); }
    function so(chuoi) { var s = String(chuoi || '').replace(/[^\d]/g, ''); return s ? parseInt(s, 10) : 0; }
    function esc(s) { return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) { return {'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]; }); }
    function anhUrl(duongDan) { return !duongDan ? CTX + '/assets/no-image.png' : (duongDan.indexOf('http') === 0 ? duongDan : CTX + duongDan); }
    function toast(noiDung, loi) {
        var t = $('toast'); t.textContent = noiDung; t.className = loi ? 'loi' : ''; t.style.display = 'block';
        clearTimeout(t._h); t._h = setTimeout(function () { t.style.display = 'none'; }, 3200);
    }
    // note code nhu nay nhe ban: khoa = ma rieng cua tung tab hoa don, server dung no de nho tab do dang giu bao nhieu hang
    function khoaMoi() { return 'K' + Date.now().toString(36) + Math.random().toString(36).slice(2, 10); }
    function maYeuCauMoi() { return 'Y' + Date.now() + Math.random().toString(36).slice(2, 8); }
    // note code nhu nay nhe ban: tt = cac khoan khach tra cho hoa don nay (THANH TOAN CHIA DOI): mat = tien mat khach dua, ck = chuyen khoan, the = quet the
    function ttMoi() { return {mat: 0, ck: 0, the: 0, maCk: '', maThe: ''}; }
    function hoaDonMoi(stt) {
        // note code nhu nay nhe ban: khach = khach hang cua tab nay (null = chua chon, chua duoc them san pham); diemDung = so diem khach muon tru truc tiep vao hoa don
        return {ten: 'Tab ' + stt, dong: [], maGiamGia: '', giamGia: 0, tt: ttMoi(), tenKhach: '', sdt: '', ghiChu: '', maYeuCau: maYeuCauMoi(), khoa: khoaMoi(), khach: null, diemDung: 0};
    }
    function luu() { try { localStorage.setItem(KHOA_LUU, JSON.stringify({bills: bills, dangChon: dangChon})); } catch (e) { } }
    function nap() {
        try {
            var d = JSON.parse(localStorage.getItem(KHOA_LUU) || 'null');
            if (d && d.bills && d.bills.length) { bills = d.bills; dangChon = Math.min(d.dangChon || 0, bills.length - 1); }
        } catch (e) { }
        if (!bills.length) { bills = [hoaDonMoi(1)]; dangChon = 0; }
        bills.forEach(function (b) { if (!b.tt) b.tt = ttMoi(); if (!b.khoa) b.khoa = khoaMoi(); if (b.khach === undefined) b.khach = null; if (!b.diemDung) b.diemDung = 0; });      // hoa don luu tu ban cu (chua co chia doi) thi them khung thanh toan
    }
    function hd() { return bills[dangChon]; }
    function tamTinh(b) { var t = 0; b.dong.forEach(function (d) { t += d.giaBan * d.sl; }); return t; }
    // note code nhu nay nhe ban: so tien THUC TRA (final_amount) = max(0, tam tinh - giam voucher - tien quy doi tu diem). Server tinh lai y het cong thuc nay
    function tongTien(b) { return Math.max(0, tamTinh(b) - (b.giamGia || 0) - diemTien(b)); }

    // ---------- goi API ----------
    function goi(url, tuyChon) {
        return fetch(url, tuyChon).then(function (r) {
            if (r.status === 401) { toast('Hết phiên đăng nhập, đang chuyển về trang đăng nhập...', true); setTimeout(function () { location.href = CTX + '/dang-nhap'; }, 1200); throw new Error('401'); }
            return r.json();
        });
    }

    // =====================================================================
    // GIU / HOAN TON KHO TREN SERVER
    // note code nhu nay nhe ban: moi request di qua 1 hang doi (xepHang) de chay DUNG THU TU bam nut. dongBoGiu gui nguyen so luong
    // hien tai cua tab -> server chi tru / cong phan chenh lech. Bi tu choi (het hang) thi gio tu sua lai theo so server dang giu.
    // =====================================================================
    var hangDoi = Promise.resolve();
    function xepHang(tacVu) { var p = hangDoi.then(tacVu); hangDoi = p.catch(function () { }); return p; }
    var POST = {method: 'POST', headers: {'Content-Type': 'application/x-www-form-urlencoded'}};
    function guiPost(url, p) { return goi(url, {method: 'POST', headers: POST.headers, body: p.toString()}); }
    function goiGiu(thaoTac, tham) { var p = new URLSearchParams(tham); p.set('thaoTac', thaoTac); return guiPost(CTX + '/pos/api/giu-hang', p); }
    function chuoiDong(b) { return b.dong.map(function (d) { return d.id + ':' + d.sl; }).join(','); }
    function timBill(khoa) { for (var i = 0; i < bills.length; i++) { if (bills[i].khoa === khoa) return bills[i]; } return null; }
    function bienTheTrongLuoi(id) {
        var ds = $('luoi')._ds || [];
        for (var i = 0; i < ds.length; i++) { for (var j = 0; j < ds[i].bt.length; j++) { if (ds[i].bt[j].id === id) return ds[i].bt[j]; } }
        return null;
    }
    // chinh ton hien tren man hinh ngay lap tuc (delta am = vua giu them); server tra ton that ve sau do se ghi de
    function chinhTonCucBo(id, delta) { var m = bienTheTrongLuoi(id); if (m) m.ton += delta; }
    function capNhatTonTheo(ton) {
        if (!ton) return;
        var ds = $('luoi')._ds || [];
        ds.forEach(function (sp) { sp.bt.forEach(function (m) { if (ton[m.id] !== undefined) m.ton = ton[m.id]; }); });
        capNhatTonTrenGiao();
    }
    function apDungGiu(b, giu) {       // sua gio cho khop phan server DANG giu that
        b.dong = b.dong.filter(function (d) { var g = giu[d.id]; if (!g) return false; d.sl = g; return true; });
    }
    function loiMang(e) { if (e.message !== '401') toast('Không kết nối được máy chủ — tồn kho chưa đồng bộ, sẽ tự đồng bộ lại ở thao tác sau', true); }
    function dongBoGiu(b) {
        var khoa = b.khoa;
        xepHang(function () {
            var cur = timBill(khoa); if (!cur) return null;           // tab da dong / da thanh toan thi thoi
            return goiGiu('dat', {khoa: khoa, dong: chuoiDong(cur)}).then(function (kq) {
                capNhatTonTheo(kq.ton);
                if (!kq.ok) {
                    toast(kq.thongBao, true);
                    var c2 = timBill(khoa);
                    if (kq.giu && c2) { apDungGiu(c2, kq.giu); veHoaDon(); kiemTraPhieuSau(); }
                }
            });
        }).catch(loiMang);
    }
    // dong tab / huy don / xoa gio: HOAN lai toan bo phan tab nay dang giu
    function traHang(b) {
        b.dong.forEach(function (d) { chinhTonCucBo(d.id, d.sl); });
        var khoa = b.khoa;
        xepHang(function () {
            return goiGiu('huy', {khoa: khoa}).then(function (kq) { if (kq.ok) capNhatTonTheo(kq.ton); else toast(kq.thongBao, true); });
        }).catch(loiMang);
    }
    // sau khi tai lai trang (F5): dong bo gio trong localStorage len server + tra hang gio mo coi / qua han
    function doiChieuKhiTai() {
        bills.forEach(function (b) { if (b.dong.length) dongBoGiu(b); });
        xepHang(function () { return goiGiu('doiChieu', {cacKhoa: bills.map(function (b) { return b.khoa; }).join(',')}); })
            .then(function () { taiSanPham(trangHienTai); }).catch(function () { });
    }
    function boHoaDon(b) {           // go 1 hoa don khoi danh sach tab (sau khi thanh toan / luu cho)
        var vt = bills.indexOf(b);
        if (vt < 0) return;
        if (bills.length > 1) { bills.splice(vt, 1); if (vt <= dangChon && dangChon > 0) dangChon--; }
        else { bills = [hoaDonMoi(1)]; dangChon = 0; }
        dangChon = Math.min(dangChon, bills.length - 1);
    }

    // ---------- bo loc + luoi san pham ----------
    var truongLoc = ['danhMuc', 'thuongHieu', 'loai', 'mau', 'khoiLuong', 'chatLieu', 'chuVi', 'giaTu', 'giaDen', 'ton', 'sapXep'];
    function taoQuery(trang) {
        var p = new URLSearchParams();
        var tk = $('o-tim').value.trim(); if (tk) p.set('tuKhoa', tk);
        truongLoc.forEach(function (k) { var v = $('loc-' + k).value.trim(); if (v) p.set(k, v); });
        if ($('loc-km').checked) p.set('km', '1');
        p.set('trang', trang || 1);
        p.set('nhom', '1');      // note code nhu nay nhe ban: nhom=1 -> server tra theo SAN PHAM (moi san pham 1 the kem cac bien the), khong phai tung bien the
        return p.toString();
    }
    function taiSanPham(trang) {
        trangHienTai = trang || 1;
        $('luoi').innerHTML = '<div class="rong">Đang tải...</div>';
        goi(CTX + '/pos/api/san-pham?' + taoQuery(trangHienTai)).then(function (kq) {
            if (!kq.ok) { $('luoi').innerHTML = '<div class="rong">' + esc(kq.thongBao) + '</div>'; return; }
            veLuoi(kq);
        }).catch(function (e) { if (e.message !== '401') { $('luoi').innerHTML = '<div class="rong">Không tải được danh sách sản phẩm</div>'; } });
    }
    function veLuoi(kq) {
        $('so-ket-qua').textContent = kq.tongSo + ' sản phẩm';
        if (!kq.ds.length) { $('luoi').innerHTML = '<div class="rong">Không có sản phẩm phù hợp bộ lọc.<br>Thử bỏ bớt điều kiện lọc.</div>'; $('phan-trang').innerHTML = ''; $('luoi')._ds = []; return; }
        var h = '';
        kq.ds.forEach(function (sp) {
            // note code nhu nay nhe ban: moi SAN PHAM la 1 the thoang chi co ANH + TEN + GIA. Cac bien the (mau, khoi luong...) nam trong sp.bt
            // va chi hien khi bam vao the (popup chon bien the). So ton tren the do capNhatTonTrenGiao() ve (xem ben duoi).
            var giam = sp.giaGoc > sp.giaTu ? Math.round((sp.giaGoc - sp.giaTu) * 100 / sp.giaGoc) : 0;
            var km = giam > 0 ? '<span class="km">-' + giam + '%</span>' : (sp.km ? '<span class="km">KM</span>' : '');
            h += '<div class="the" data-sp="' + sp.id + '">' + km + '<span class="ton"></span>' +
                '<div class="anh"><img loading="lazy" src="' + esc(anhUrl(sp.anh)) + '" alt="" onerror="this.onerror=null;this.src=\'' + CTX + '/assets/no-image.png\'"></div>' +
                '<div class="tt"><div class="ten">' + esc(sp.ten) + '</div>' +
                '<div class="gia">' + (sp.giaTu !== sp.giaDen ? '<small>Từ</small>' : '') + tien(sp.giaTu) + ' đ' + (giam > 0 ? '<s>' + tien(sp.giaGoc) + '</s>' : '') + '</div>' +
                (sp.bt.length > 1 ? '<div class="bt-so">' + sp.bt.length + ' phân loại</div>' : '') + '</div></div>';
        });
        $('luoi').innerHTML = h;
        $('luoi').scrollTop = 0;
        $('luoi')._ds = kq.ds;
        capNhatTonTrenGiao();
        // phan trang
        var pt = '';
        if (kq.tongTrang > 1) {
            var tu = Math.max(1, kq.trang - 3), den = Math.min(kq.tongTrang, kq.trang + 3);
            if (tu > 1) pt += '<button data-t="1">1</button>' + (tu > 2 ? '<span>…</span>' : '');
            for (var i = tu; i <= den; i++) pt += '<button data-t="' + i + '"' + (i === kq.trang ? ' class="on"' : '') + '>' + i + '</button>';
            if (den < kq.tongTrang) pt += (den < kq.tongTrang - 1 ? '<span>…</span>' : '') + '<button data-t="' + kq.tongTrang + '">' + kq.tongTrang + '</button>';
        }
        $('phan-trang').innerHTML = pt;
    }
    function locLai() { clearTimeout(hen); hen = setTimeout(function () { taiSanPham(1); }, 300); }
    function xoaLoc() {
        $('o-tim').value = '';
        truongLoc.forEach(function (k) { var e = $('loc-' + k); if (k === 'ton') e.value = 'CON_HANG'; else if (k === 'sapXep') e.value = 'ten'; else e.value = ''; });
        $('loc-km').checked = false;
        document.querySelectorAll('.chips-nhanh button').forEach(function (x, i) { x.classList.toggle('on', i === 0); });
        taiSanPham(1);
    }

    // ---------- hoa don ----------
    // tra true neu them duoc, false neu bi chan (het hang / het so con lai)
    function themMatHang(m, sl) {
        // note code nhu nay nhe ban: BAT BUOC co khach truoc khi them san pham vao gio
        if (!hd().khach) { toast('Hãy bấm "Chọn khách hàng" ở bên phải trước khi thêm sản phẩm', true); return false; }
        if (m.ton <= 0 || (m.trangThai && m.trangThai !== 'DANG_BAN')) { toast('Mặt hàng đã hết hàng', true); return false; }
        var can = sl || 1;
        // note code nhu nay nhe ban: m.ton la ton THAT trong database (da tru phan MOI tab dang giu), nen day chi la kiem tra nhanh;
        // server van kiem tra lai soLuongTon >= so luong them trong transaction truoc khi tru
        if (can > m.ton) { toast('"' + m.ten + '" chỉ còn ' + m.ton + ' cái', true); return false; }
        var b = hd();
        var dong = null;
        b.dong.forEach(function (d) { if (d.id === m.id) dong = d; });
        if (dong) { dong.sl += can; dong.giaBan = m.giaBan; dong.giaGoc = m.giaGoc; }
        else { b.dong.push({id: m.id, sku: m.sku, ten: m.ten, moTa: m.moTa, giaBan: m.giaBan, giaGoc: m.giaGoc, sl: can}); }
        chinhTonCucBo(m.id, -can);
        veHoaDon(); kiemTraPhieuSau();
        dongBoGiu(b);                 // goi API tru ngay soLuongTon trong database
        return true;
    }
    function doiSL(id, sl) {
        var b = hd();
        for (var i = 0; i < b.dong.length; i++) {
            if (b.dong[i].id !== id) continue;
            var cu = b.dong[i].sl;
            if (sl <= 0) { b.dong.splice(i, 1); chinhTonCucBo(id, cu); }                       // xoa dong: hoan het
            else if (sl > cu) {
                var them = sl - cu, m = bienTheTrongLuoi(id);
                if (m && them > m.ton) { toast('Chỉ còn ' + m.ton + ' cái trong kho', true); them = Math.max(0, m.ton); }
                b.dong[i].sl = cu + them; chinhTonCucBo(id, -them);
            } else if (sl < cu) { b.dong[i].sl = sl; chinhTonCucBo(id, cu - sl); }             // giam: hoan phan bot
            break;
        }
        veHoaDon(); kiemTraPhieuSau();
        dongBoGiu(b);
    }
    function veTabs() {
        var h = '';
        bills.forEach(function (b, i) {
            var n = 0; b.dong.forEach(function (d) { n += d.sl; });
            h += '<div class="tab' + (i === dangChon ? ' on' : '') + '" data-i="' + i + '">' + esc(tenTab(b)) + (n ? ' <span class="dem">' + n + '</span>' : '') +
                (bills.length > 1 ? ' <span class="dong" data-x="' + i + '" title="Đóng hóa đơn">✕</span>' : '') + '</div>';
        });
        h += '<div class="them" id="them-hd" title="Hóa đơn mới (F4)">+</div>';
        $('tabs').innerHTML = h;
    }
    function veHoaDon() {
        var b = hd();
        veTabs();
        chuanHoaDiem(b);
        $('btn-chon-khach').textContent = b.khach ? '👤 ' + b.khach.ten + (b.khach.vangLai ? '' : ' · ' + b.khach.sdt) + ' (đổi)' : '👤 Chọn khách hàng';
        $('btn-vang-lai').style.display = b.khach ? 'none' : '';
        if (!b.khach) { $('dong-hd').innerHTML = '<div class="trong">Chưa chọn khách hàng.<br>Bấm "Chọn khách hàng" ở trên trước khi thêm sản phẩm.</div>'; }
        else if (!b.dong.length) { $('dong-hd').innerHTML = '<div class="trong">Chưa có mặt hàng.<br>Bấm vào sản phẩm hoặc quét mã hàng để thêm.</div>'; }
        else {
            var h = '';
            b.dong.forEach(function (d) {
                h += '<div class="mh"><div><div class="ten">' + esc(d.ten) + '</div><div class="phu">' + esc(d.moTa) + ' · ' + esc(d.sku) + '</div></div>' +
                    '<div class="tien">' + tien(d.giaBan * d.sl) + '</div>' +
                    '<div class="dieu-khien"><div class="stepper"><button data-g="' + d.id + '">−</button><input type="text" inputmode="numeric" value="' + d.sl + '" data-s="' + d.id + '"><button data-t="' + d.id + '">+</button></div>' +
                    '<span class="don-gia">× ' + tien(d.giaBan) + ' đ</span><button class="xoa" data-d="' + d.id + '">Xóa</button></div></div>';
            });
            $('dong-hd').innerHTML = h;
        }
        // phieu giam gia
        $('o-phieu').value = b.maGiamGia || '';
        $('phieu-ok').style.display = b.giamGia ? 'flex' : 'none';
        $('phieu-ok-ten').textContent = b.giamGia ? 'Đã áp mã ' + b.maGiamGia : '';
        $('t-tamtinh').textContent = tien(tamTinh(b)) + ' đ';
        $('t-giam').textContent = '- ' + tien(b.giamGia || 0) + ' đ';
        $('t-diem').textContent = '- ' + tien(diemTien(b)) + ' đ';
        $('t-tong').textContent = tien(tongTien(b)) + ' đ';
        veKhachThe(b);
        // thong tin khach + nut thanh toan (hinh thuc tra tien nam trong popup thanh toan)
        $('o-khach').value = b.tenKhach; $('o-sdt').value = b.sdt; $('o-ghichu').value = b.ghiChu;
        $('btn-tra').disabled = !b.dong.length || !b.khach;
        if ($('lop-tt').classList.contains('mo')) capNhatThanhToan();      // tong tien doi (vd voucher vua duoc tinh xong) thi popup thanh toan cap nhat theo
        capNhatTonTrenGiao();      // moi lan hoa don doi (them / bot / xoa dong / dong tab...) thi so ton hien tren man hinh cung doi
        luu();
    }
    // ---------- ma giam gia (xem truoc) ----------
    var henPhieu = null;
    function kiemTraPhieuSau() { clearTimeout(henPhieu); henPhieu = setTimeout(kiemTraPhieu, 250); }
    function kiemTraPhieu(thongBaoLoi) {
        var b = hd();
        if (!b.maGiamGia) { b.giamGia = 0; capNhatTong(); return; }
        goi(CTX + '/pos/api/diem?thaoTac=xemTruoc&maKhach=' + (b.khach ? b.khach.id : '') + '&ma=' + encodeURIComponent(b.maGiamGia) + '&tamTinh=' + tamTinh(b)).then(function (kq) {
            if (kq.ok) { b.giamGia = kq.soTienGiam; }
            else { toast(kq.thongBao, true); b.maGiamGia = ''; b.giamGia = 0; $('o-phieu').value = ''; }
            veHoaDon();
        }).catch(function () { });
    }
    function capNhatTong() { veHoaDon(); }

    // ---------- popup xem va chon voucher ----------
    // note code nhu nay nhe ban: luong chay = bam "Voucher" -> moVoucher() goi API lay danh sach -> veVoucher() ve the
    // -> bam "Chon" -> chonVoucher(ma) gan ma vao hoa don dang chon roi goi kiemTraPhieu() (ham co san) de tinh so tien giam
    var dsVoucher = [];          // danh sach voucher vua lay tu server (giu lai de loc theo o tim kiem ma khong goi lai API)

    function moVoucher() {
        var tt = tamTinh(hd());
        $('lop-voucher').classList.add('mo');
        $('vc-tim').value = '';
        $('vc-ds').innerHTML = '<div class="rong">Đang tải voucher...</div>';
        $('vc-ghi-chu').textContent = tt > 0
            ? 'Tạm tính hiện tại: ' + tien(tt) + ' đ — voucher đủ điều kiện được xếp lên đầu.'
            : 'Hóa đơn chưa có mặt hàng. Bạn vẫn chọn được mã, số tiền giảm sẽ được tính khi thêm hàng.';
        goi(CTX + '/pos/api/diem?thaoTac=dsVoucher&maKhach=' + maKhachHienTai() + '&tamTinh=' + tt).then(function (kq) {
            if (!kq.ok) { $('vc-ds').innerHTML = '<div class="rong">' + esc(kq.thongBao) + '</div>'; return; }
            dsVoucher = kq.ds;
            veVoucher();
        }).catch(function () { $('vc-ds').innerHTML = '<div class="rong">Không tải được danh sách voucher</div>'; });
    }

    function dongVoucher() { $('lop-voucher').classList.remove('mo'); }

    // "Giam 10% (toi da 300.000 d)" hoac "Giam 50.000 d"
    function mucGiamChu(v) {
        if (v.loai === 'PHAN_TRAM') return 'Giảm ' + v.giaTri + '%' + (v.giamToiDa ? ' (tối đa ' + tien(v.giamToiDa) + ' đ)' : '');
        return 'Giảm ' + tien(v.giaTri) + ' đ';
    }
    // chu to ben trai the: "10%" hoac "50K"
    function mucGiamNgan(v) {
        if (v.loai === 'PHAN_TRAM') return v.giaTri + '%';
        return v.giaTri % 1000 === 0 ? (v.giaTri / 1000) + 'K' : tien(v.giaTri);
    }

    function veVoucher() {
        var tu = $('vc-tim').value.trim().toLowerCase();
        var dangAp = hd().maGiamGia;
        var h = '';
        dsVoucher.forEach(function (v) {
            if (tu && (v.ma + ' ' + v.ten).toLowerCase().indexOf(tu) < 0) return;
            var apDung = v.ma === dangAp;
            // note code nhu nay nhe ban: 3 dong thong tin co ban theo yeu cau = muc giam, dieu kien ap dung, mo ta chi tiet
            var moTa = mucGiamChu(v) + (v.donToiThieu > 0 ? ' cho hóa đơn từ ' + tien(v.donToiThieu) + ' đ.' : ' cho mọi hóa đơn.');
            h += '<div class="vc' + (v.duDieuKien ? '' : ' khoa') + (apDung ? ' dang-ap' : '') + '">' +
                '<div class="vc-muc"><div>' + esc(mucGiamNgan(v)) + '<small>' + (v.loai === 'PHAN_TRAM' ? 'GIẢM %' : 'GIẢM TIỀN') + '</small></div></div>' +
                '<div class="vc-than">' +
                    '<div><span class="vc-ten">' + (v.vi ? '🎁 ' : '') + esc(v.ten) + '</span><span class="vc-ma">' + esc(v.ma) + '</span></div>' +
                    '<div class="vc-mo-ta">' + esc(moTa) + '</div>' +
                    '<ul class="vc-chi-tiet">' +
                        '<li>Điều kiện: ' + (v.donToiThieu > 0 ? 'hóa đơn từ ' + tien(v.donToiThieu) + ' đ' : 'không yêu cầu giá trị tối thiểu') + '</li>' +
                        '<li>Hạn dùng: đến ' + esc(v.hanDung) + '</li>' +
                        '<li>Mỗi khách tối đa ' + (v.moiNguoi == null ? '?' : v.moiNguoi) + ' lần' +
                            (v.conLuot == null ? '' : ' · còn ' + v.conLuot + ' lượt') + '</li>' +
                    '</ul>' +
                    (v.duDieuKien
                        ? (v.soTienGiam > 0 ? '<div class="vc-tiet-kiem">Giảm ước tính hóa đơn này: ' + tien(v.soTienGiam) + ' đ</div>' : '')
                        : '<div class="vc-thieu">Mua thêm ' + tien(v.canThem) + ' đ để dùng được mã này</div>') +
                '</div>' +
                '<div class="vc-chon">' +
                    (apDung ? '<button class="btn" type="button" disabled>Đang áp dụng</button>'
                        : (v.duDieuKien ? '<button class="btn lime" type="button" data-ma="' + esc(v.ma) + '">Chọn</button>'
                            : '<button class="btn line" type="button" disabled>Chưa đủ ĐK</button>')) +
                '</div></div>';
        });
        $('vc-ds').innerHTML = h || '<div class="rong">' + (dsVoucher.length ? 'Không có voucher khớp từ khóa' : 'Hiện chưa có voucher nào đang dùng được') + '</div>';
    }

    function chonVoucher(ma) {
        var b = hd();
        b.maGiamGia = ma;
        $('o-phieu').value = ma;
        dongVoucher();
        if (tamTinh(b) <= 0) toast('Đã chọn mã ' + ma + ' — tiền giảm sẽ tính khi hóa đơn có hàng');
        kiemTraPhieu();     // goi lai API cu de kiem tra that su va cap nhat so tien giam tren hoa don
    }

    // =====================================================================
    // TON KHO TRUC QUAN (yeu cau: bam chon san pham la so ton tren man hinh GIAM NGAY)
    // note code nhu nay nhe ban: so ton HIEN tren man hinh = ton lay tu server - so luong dang nam trong TAT CA hoa don cho (moi tab).
    //   - bam chon san pham -> so tren the san pham + trong popup giam ngay; xoa dong / giam so luong / dong tab -> tang lai
    //   - ton nay da duoc server tru that trong database (GiuTonKhoServiceImpl), thanh toan khong tru them.
    // =====================================================================
    // bo dau tieng Viet + chu thuong: "Vợt" -> "vot" (dung cho o loc va goi y)
    function chuanHoa(s) { return String(s || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[đĐ]/g, 'd').toLowerCase(); }
    // tong so luong cua bien the `id` dang nam trong moi hoa don cho
    function daGiu(id) { var n = 0; bills.forEach(function (b) { b.dong.forEach(function (d) { if (d.id === id) n += d.sl; }); }); return n; }
    // note code nhu nay nhe ban: m.ton DA la ton con lai trong database (da tru phan cac tab dang giu) nen khong tru them o day
    function conLai(m) { return m.ton; }
    function timSanPham(id) { var ds = $('luoi')._ds || []; for (var i = 0; i < ds.length; i++) { if (ds[i].id === id) return ds[i]; } return null; }
    function nguongSanPham(sp) { var n = 0; sp.bt.forEach(function (m) { if (m.nguong > n) n = m.nguong; }); return n; }
    // tong so con lai cua cac bien the con ban duoc cua san pham
    function tonSanPham(sp) {
        var n = 0;
        sp.bt.forEach(function (m) { if (m.trangThai === 'DANG_BAN' && m.ton > 0) n += Math.max(0, conLai(m)); });
        return n;
    }
    // ve lai so ton tren tat ca the san pham (va popup bien the dang mo) - goi sau MOI lan hoa don thay doi
    function capNhatTonTrenGiao() {
        Array.prototype.forEach.call($('luoi').querySelectorAll('.the'), function (the) {
            var sp = timSanPham(parseInt(the.dataset.sp, 10));
            if (!sp) return;
            var con = tonSanPham(sp);
            var hetThat = sp.ton <= 0;                       // server bao het hang
            var het = con <= 0;                              // het hang that, hoac da dua het vao cac hoa don
            var it = !het && con <= nguongSanPham(sp);
            the.classList.toggle('het', het);
            var e = the.querySelector('.ton');
            e.className = 'ton' + (het ? ' het' : (it ? ' it' : ''));
            e.textContent = hetThat ? 'Hết hàng' : (het ? 'Đã chọn hết' : 'Còn ' + con);
        });
        if (spDangMo) capNhatBienThe();
    }

    // =====================================================================
    // THE SAN PHAM -> POPUP CHON BIEN THE
    // =====================================================================
    var spDangMo = null;                                     // san pham dang mo trong popup (null = popup dong)

    function chonSanPham(sp) {
        if (!hd().khach) { toast('Hãy bấm "Chọn khách hàng" ở bên phải trước khi thêm sản phẩm', true); return; }
        var coBan = sp.bt.some(function (m) { return m.trangThai === 'DANG_BAN' && m.ton > 0; });
        if (!coBan) { toast('Sản phẩm đã hết hàng', true); return; }
        // note code nhu nay nhe ban: san pham chi co 1 phan loai thi khong can chon -> them thang nhu truoc; nhieu phan loai thi mo popup
        if (sp.bt.length === 1) { themMatHang(sp.bt[0], 1); return; }
        moPopupBienThe(sp);
    }
    function moPopupBienThe(sp) {
        spDangMo = sp;
        $('bt-ten').textContent = sp.ten;
        $('bt-hieu').textContent = sp.hieu || '';
        var anh = $('bt-anh');
        anh.onerror = function () { anh.onerror = null; anh.src = CTX + '/assets/no-image.png'; };
        anh.src = anhUrl(sp.anh);
        $('bt-gia').innerHTML = (sp.giaTu !== sp.giaDen ? 'Từ ' : '') + tien(sp.giaTu) + ' đ' + (sp.giaGoc > sp.giaTu ? '<s>' + tien(sp.giaGoc) + ' đ</s>' : '');
        $('bt-tim').value = '';
        $('bt-loc').style.display = sp.bt.length > 6 ? 'block' : 'none';      // nhieu phan loai moi hien o loc
        veBienThe();
        $('lop-bt').classList.add('mo');
        if (sp.bt.length > 6) $('bt-tim').focus();
    }
    function dongPopupBienThe() { $('lop-bt').classList.remove('mo'); spDangMo = null; }
    function bienTheTheoId(id) { if (!spDangMo) return null; for (var i = 0; i < spDangMo.bt.length; i++) { if (spDangMo.bt[i].id === id) return spDangMo.bt[i]; } return null; }

    // ve cac dong phan loai (loc theo o tim kiem neu co)
    function veBienThe() {
        var tu = chuanHoa($('bt-tim').value).trim().split(/\s+/).filter(Boolean);
        var h = '';
        spDangMo.bt.forEach(function (m) {
            var chu = chuanHoa((m.moTa || '') + ' ' + m.sku);
            if (!tu.every(function (t) { return chu.indexOf(t) >= 0; })) return;
            var km = m.giaBan < m.giaGoc;
            h += '<div class="bt-dong" data-id="' + m.id + '">' +
                '<div><div class="bt-ten">' + esc(m.moTa || m.ten) + '</div><div class="bt-sku">' + esc(m.sku) + '</div></div>' +
                '<div class="bt-gia-dong">' + tien(m.giaBan) + ' đ' + (km ? '<s>' + tien(m.giaGoc) + ' đ</s>' : '') + '</div>' +
                '<div class="bt-ton"></div>' +
                '<div class="stepper"><button type="button" data-g>−</button><input type="text" inputmode="numeric" class="bt-sl" value="1"><button type="button" data-t>+</button></div>' +
                '<button type="button" class="btn lime" data-them>Thêm</button></div>';
        });
        $('bt-ds').innerHTML = h || '<div class="rong">Không có phân loại phù hợp</div>';
        capNhatBienThe();
    }
    // cap nhat TAI CHO so ton / trang thai tung dong (khong ve lai de khong mat so luong nguoi dung dang go)
    function capNhatBienThe() {
        if (!spDangMo) return;
        Array.prototype.forEach.call($('bt-ds').querySelectorAll('.bt-dong'), function (dong) {
            var m = bienTheTheoId(parseInt(dong.dataset.id, 10));
            if (!m) return;
            var ban = m.trangThai === 'DANG_BAN' && m.ton > 0;
            var con = ban ? Math.max(0, conLai(m)) : 0;
            var het = con <= 0;
            dong.classList.toggle('het', het);
            var t = dong.querySelector('.bt-ton');
            t.className = 'bt-ton' + (het ? ' het' : (con <= m.nguong ? ' it' : ''));
            t.textContent = !ban ? 'Hết hàng' : (het ? 'Đã chọn hết' : 'Còn ' + con);
            Array.prototype.forEach.call(dong.querySelectorAll('button, input'), function (x) { x.disabled = het; });
            var o = dong.querySelector('.bt-sl');
            var sl = parseInt(o.value, 10);
            if (!sl || sl < 1) o.value = 1; else if (!het && sl > con) o.value = con;      // khong cho chon qua so con lai
        });
    }
    // bam trong danh sach phan loai: - / + / Them
    function xuLyClickBienThe(e) {
        var dong = e.target.closest('.bt-dong');
        if (!dong) return;
        var m = bienTheTheoId(parseInt(dong.dataset.id, 10));
        if (!m) return;
        var o = dong.querySelector('.bt-sl'), sl = parseInt(o.value, 10) || 1;
        if (e.target.closest('[data-g]')) { o.value = Math.max(1, sl - 1); }
        else if (e.target.closest('[data-t]')) { o.value = Math.min(Math.max(1, conLai(m)), sl + 1); }
        else if (e.target.closest('[data-them]')) {
            if (themMatHang(m, sl)) { o.value = 1; toast('Đã thêm ' + (m.moTa || m.ten) + ' × ' + sl); }
        }
    }

    // =====================================================================
    // GOI Y VOUCHER KHI GO O "MA GIAM GIA"
    // note code nhu nay nhe ban: bam vao / go vao o ma giam gia -> hien danh sach voucher dang dung duoc, loc theo tu khoa
    // (ma bat dau bang tu khoa len truoc, roi den ma / ten co chua tu khoa; khong phan biet hoa thuong va dau). Dung chung du lieu
    // voi popup "Voucher" (dsVoucher). Chon bang chuot hoac phim Len / Xuong + Enter; Esc de dong.
    // =====================================================================
    var dsGoiY = [], viTriGoiY = -1, dsVcLuc = 0, dsVcTamTinh = -1;
    function napDsVoucher(xong) {
        var tt = tamTinh(hd());
        if (dsVoucher.length && dsVcTamTinh === tt && Date.now() - dsVcLuc < 20000) { xong(); return; }     // da co du lieu moi, khong goi lai
        goi(CTX + '/pos/api/diem?thaoTac=dsVoucher&maKhach=' + maKhachHienTai() + '&tamTinh=' + tt).then(function (kq) {
            if (kq.ok) { dsVoucher = kq.ds; dsVcTamTinh = tt; dsVcLuc = Date.now(); }
            xong();
        }).catch(function () { });
    }
    function dongGoiY() { $('goi-y-phieu').classList.remove('mo'); viTriGoiY = -1; }
    function veGoiY() {
        var o = $('o-phieu'), tu = chuanHoa(o.value).trim(), kq = [];
        dsVoucher.forEach(function (v, i) {
            var ma = chuanHoa(v.ma), ten = chuanHoa(v.ten);
            var hang = !tu ? 0 : (ma.indexOf(tu) === 0 ? 0 : (ma.indexOf(tu) > 0 ? 1 : (ten.indexOf(tu) >= 0 ? 2 : -1)));
            if (hang >= 0) kq.push({v: v, hang: hang, i: i});
        });
        kq.sort(function (a, b) { return a.hang - b.hang || a.i - b.i; });         // ma bat dau bang tu khoa len dau, con lai giu thu tu cua server
        dsGoiY = kq.slice(0, 6).map(function (x) { return x.v; });
        var h = '';
        dsGoiY.forEach(function (v, i) {
            h += '<div class="gy' + (v.duDieuKien ? '' : ' khoa') + '" data-i="' + i + '">' +
                '<div class="gy-tren"><b>' + esc(v.ma) + '</b><span class="gy-giam">' + esc(mucGiamChu(v)) + '</span></div>' +
                '<div class="gy-duoi">' + esc(v.ten) + (v.duDieuKien ? '' : ' · cần mua thêm ' + tien(v.canThem) + ' đ') + '</div></div>';
        });
        if (!h) h = '<div class="gy-trong">' + (tu ? 'Không có voucher khớp "' + esc(o.value.trim()) + '"' : 'Hiện chưa có voucher nào đang dùng được') + '</div>';
        $('goi-y-phieu').innerHTML = h;
        $('goi-y-phieu').classList.add('mo');
        viTriGoiY = -1;
    }
    function sangGoiY(i) {
        var cac = $('goi-y-phieu').querySelectorAll('.gy');
        Array.prototype.forEach.call(cac, function (g, k) { g.classList.toggle('sang', k === i); });
        viTriGoiY = i;
        if (cac[i] && cac[i].scrollIntoView) cac[i].scrollIntoView({block: 'nearest'});
    }
    function chonGoiY(i) {
        var v = dsGoiY[i];
        if (!v) return;
        if (!v.duDieuKien) { toast('Chưa đủ điều kiện: cần mua thêm ' + tien(v.canThem) + ' đ để dùng mã ' + v.ma, true); return; }
        dongGoiY();
        chonVoucher(v.ma);
    }
    function ganGoiYVoucher() {
        var o = $('o-phieu'), khung = $('goi-y-phieu');
        o.addEventListener('focus', function () { napDsVoucher(veGoiY); });
        o.addEventListener('input', function () { napDsVoucher(veGoiY); });
        o.addEventListener('blur', function () { setTimeout(dongGoiY, 150); });
        // chon bang chuot: dung mousedown (xay ra truoc khi o nhap mat focus nen khung chua kip dong)
        khung.addEventListener('mousedown', function (e) {
            e.preventDefault();
            var g = e.target.closest('.gy');
            if (g) chonGoiY(parseInt(g.dataset.i, 10));
        });
        // phim: gan o phan tu CHA va chay o pha capture de chay TRUOC phim Enter co san cua o ma giam gia (Enter = Ap dung)
        o.parentNode.addEventListener('keydown', function (e) {
            if (e.target !== o || !khung.classList.contains('mo')) return;
            if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
                e.preventDefault(); e.stopPropagation();
                if (!dsGoiY.length) return;
                sangGoiY(e.key === 'ArrowDown' ? Math.min(dsGoiY.length - 1, viTriGoiY + 1) : Math.max(0, viTriGoiY - 1));
            } else if (e.key === 'Enter' && viTriGoiY >= 0) {
                e.preventDefault(); e.stopPropagation();
                chonGoiY(viTriGoiY);                         // dang to sang 1 goi y -> chon no (khong ap dung ma dang go do)
            } else if (e.key === 'Escape') {
                e.stopPropagation(); dongGoiY();
            }
        }, true);
    }

    // =====================================================================
    // THANH TOAN HOP NHAT (CHIA DOI) - popup thanh toan, mo bang nut "THANH TOAN" hoac phim F8
    // note code nhu nay nhe ban: khach tra bang NHIEU hinh thuc tren cung 1 hoa don. Quy tac (server cung kiem tra lai):
    //   - chuyen khoan + quet the phai DUNG so tien, khong co tien thua
    //   - TIEN MAT tra not phan con lai; khach dua nhieu hon thi thoi lai
    //   - hoa don chi duoc hoan tat khi tong cac khoan = tong tien
    // =====================================================================
    var dangGui = false;       // dang gui thanh toan len server (chan bam 2 lan)

    // tinh cac con so cho popup tu b.tt va tong tien
    function tinhThanhToan(b) {
        var tong = tongTien(b), t = b.tt;
        var khongMat = (t.ck || 0) + (t.the || 0);              // chuyen khoan + the
        var canMat = tong - khongMat;                           // phan con lai phai do tien mat tra
        var r = {tong: tong, khongMat: khongMat, canMat: Math.max(0, canMat), daNhan: (t.mat || 0) + khongMat, thieu: 0, thua: 0, loi: ''};
        if (canMat < 0) { r.loi = 'Chuyển khoản + quẹt thẻ vượt quá tổng tiền. Chỉ tiền mặt mới có tiền thừa.'; }
        else if (canMat === 0 && (t.mat || 0) > 0) { r.loi = 'Đã đủ tiền bằng chuyển khoản / thẻ, hãy bỏ trống ô tiền mặt.'; }
        else if ((t.mat || 0) < canMat) { r.thieu = canMat - (t.mat || 0); }
        else { r.thua = (t.mat || 0) - canMat; }
        r.hopLe = !r.loi && r.thieu === 0;
        return r;
    }
    function moThanhToan() {
        if (document.activeElement === $('o-diem')) $('o-diem').blur();      // F8 khi dang go diem: kiem tra diem truoc
        var b = hd();
        if (!b.khach) { toast('Chưa chọn khách hàng cho hóa đơn này', true); return; }
        if (!b.dong.length) { toast('Hóa đơn chưa có mặt hàng', true); return; }
        $('tt-ten-hd').textContent = b.ten;
        $('tt-mat').value = b.tt.mat ? tien(b.tt.mat) : '';
        $('tt-ck').value = b.tt.ck ? tien(b.tt.ck) : '';
        $('tt-the').value = b.tt.the ? tien(b.tt.the) : '';
        $('tt-ck-ma').value = b.tt.maCk || '';
        $('tt-the-ma').value = b.tt.maThe || '';
        $('lop-tt').classList.add('mo');
        capNhatThanhToan();
        $('tt-mat').focus(); $('tt-mat').select();
    }
    function dongThanhToan() { $('lop-tt').classList.remove('mo'); }
    // ve lai tong tien, "khach da dua", "con thieu / tien thua" va cac nut goi y tien mat (KHONG ghi de o dang nhap)
    function capNhatThanhToan() {
        var b = hd(), r = tinhThanhToan(b);
        $('tt-tong').textContent = tien(r.tong) + ' đ';
        $('tt-da-nhan').textContent = tien(r.daNhan) + ' đ';
        var kq = $('tt-ket-qua');
        if (r.loi) { $('tt-nhan-ket-qua').textContent = 'Chưa hợp lệ'; kq.textContent = '—'; kq.className = 'tien-thua'; }
        else if (r.thieu > 0) { $('tt-nhan-ket-qua').textContent = 'Còn thiếu'; kq.textContent = tien(r.thieu) + ' đ'; kq.className = 'tien-thua thieu'; }
        else { $('tt-nhan-ket-qua').textContent = 'Tiền thừa trả khách'; kq.textContent = tien(r.thua) + ' đ'; kq.className = 'tien-thua du'; }
        $('tt-loi').textContent = r.loi;
        $('tt-hoan-tat').disabled = !r.hopLe || dangGui;
        // goi y so tien mat khach hay dua: dung phan can tra, roi lam tron len cac menh gia
        var goiY = [], h = '';
        if (r.canMat > 0) {
            goiY.push(r.canMat);
            [10000, 50000, 100000, 200000, 500000].forEach(function (m) { var v = Math.ceil(r.canMat / m) * m; if (goiY.indexOf(v) < 0 && goiY.length < 5) goiY.push(v); });
            goiY.forEach(function (v) { h += '<button type="button" data-v="' + v + '">' + tien(v) + '</button>'; });
        }
        $('tt-nhanh').innerHTML = h;
        luu();
    }
    // nut "Dien du": dien so tien con thieu vao hinh thuc k (mat / ck / the) = tong - 2 hinh thuc con lai
    function dienDu(k) {
        var t = hd().tt, tong = tongTien(hd());
        var conLai = tong - (k === 'mat' ? 0 : (t.mat || 0)) - (k === 'ck' ? 0 : (t.ck || 0)) - (k === 'the' ? 0 : (t.the || 0));
        t[k] = Math.max(0, conLai);
        $('tt-' + k).value = t[k] ? tien(t[k]) : '';
        capNhatThanhToan();
    }
    // F8 / nut HOAN TAT: gui hoa don len server
    function hoanTatThanhToan() {
        if (dangGui) return;
        var b = hd();
        if (!b.khach) { toast('Chưa chọn khách hàng cho hóa đơn này', true); return; }
        if (!b.dong.length) { toast('Hóa đơn chưa có mặt hàng', true); return; }
        var r = tinhThanhToan(b);
        if (!r.hopLe) { toast(r.loi || ('Khách còn thiếu ' + tien(r.thieu) + ' đ'), true); return; }
        dangGui = true;
        var nut = $('tt-hoan-tat'); nut.disabled = true; nut.textContent = 'Đang xử lý...';
        function xong() { dangGui = false; nut.textContent = 'HOÀN TẤT (F8)'; nut.disabled = false; }
        var p = new URLSearchParams();
        p.set('dong', b.dong.map(function (d) { return d.id + ':' + d.sl; }).join(','));
        p.set('maGiamGia', b.maGiamGia || '');
        // note code nhu nay nhe ban: gui TUNG khoan khach tra (o nao 0 thi server bo qua); server tu kiem tra lai tong khop tong tien hoa don
        p.set('tienMat', b.tt.mat || 0); p.set('tienChuyenKhoan', b.tt.ck || 0); p.set('tienQuetThe', b.tt.the || 0);
        p.set('thamChieuCK', b.tt.maCk || ''); p.set('thamChieuThe', b.tt.maThe || '');
        p.set('tenKhach', b.tenKhach); p.set('sdtKhach', b.sdt); p.set('ghiChu', b.ghiChu);
        p.set('maYeuCau', b.maYeuCau);       // chong gui trung hoa don neu bam 2 lan
        p.set('khoaGioHang', b.khoa);        // ton kho da duoc giu theo khoa nay -> server KHONG tru lan hai
        // note code nhu nay nhe ban: gui khach + so diem dung. Server tu tinh lai tien, tru diem, nang hang, tich diem trong 1 transaction
        p.set('maKhach', b.khach.id); p.set('diemDung', b.diemDung || 0);
        xepHang(function () { return guiPost(CTX + '/pos/api/thanh-toan-thanh-vien', p); })
            .then(function (kq) {
                xong();
                if (!kq.ok) {
                    toast(kq.thongBao, true);
                    // loi tu server (het hang, tien khong khop...): het hang thi dong popup de nhan vien sua hoa don, loi tien thi o lai popup de sua
                    taiSanPham(trangHienTai);
                    return;
                }
                dongThanhToan();
                capNhatKhachSauThanhToan(kq.khach);       // cap nhat diem / hang moi cho cac tab khac cua cung khach
                hienThanhCong(kq);
                // xoa hoa don vua thanh toan, giu lai cac hoa don khac
                boHoaDon(b);
                veHoaDon();
                taiSanPham(trangHienTai);        // cap nhat lai ton kho tren luoi
                capNhatCa(kq.tongTien);
            }).catch(function (e) { xong(); if (e.message !== '401') toast('Không kết nối được máy chủ, hóa đơn CHƯA được tạo', true); });
    }
    var TEN_PHUONG_THUC = {TIEN_MAT: 'Tiền mặt', CHUYEN_KHOAN: 'Chuyển khoản', THE: 'Quẹt thẻ', NHIEU_HINH_THUC: 'Kết hợp nhiều hình thức'};
    function hienThanhCong(kq) {
        $('tc-ma').textContent = kq.maTraCuu;
        $('tc-tong').textContent = tien(kq.tongTien) + ' đ';
        $('tc-pt').textContent = 'Hình thức: ' + (TEN_PHUONG_THUC[kq.phuongThuc] || '');
        $('tc-diem').textContent = kq.khach && !kq.khach.vangLai ? (kq.khach.ten + ' [' + kq.khach.tenHang + ']: ' + (kq.diemDung ? 'đã dùng ' + kq.diemDung + ' điểm · ' : '') + 'cộng ' + kq.diemCong + ' điểm · hiện có ' + kq.khach.diem + ' điểm') : '';
        $('tc-thua').textContent = tien(kq.tienThua) + ' đ';
        $('tc-thua-dong').style.display = kq.tienThua > 0 ? 'block' : 'none';
        $('tc-khach').textContent = tien(kq.tienKhachDua) + ' đ';        // tien khach tra (tong cac hinh thuc)
        $('tc-thua-dong').style.display = 'block';                       // luon hien tien thua (ke ca 0 d) de thu ngan doi chieu
        var linkIn = CTX + '/pos/in-hoa-don?id=' + kq.maHoaDon + '&tuDong=1';
        $('tc-in').onclick = function () { window.open(linkIn, '_blank', 'width=420,height=720'); };
        $('lop-tc').classList.add('mo');
        $('tc-in').focus();
    }
    function capNhatCa(them) {
        var e = $('ca-so'), d = $('ca-tien');
        e.textContent = (parseInt(e.textContent, 10) || 0) + 1;
        d.textContent = tien(so(d.textContent) + them);
    }

    // =====================================================================
    // HOA DON CHO (luu xuong database, trangThai = CHO_THANH_TOAN) - nut \"Luu hoa don cho\" (F9) + popup tren thanh Header
    // note code nhu nay nhe ban: luu -> ton kho van bi giu (da tru luc them vao gio), tab duoc go; mo lai -> chuyen ve 1 tab (ton giu nguyen);
    // xoa -> HOAN ton kho. Thanh toan hoa don mo lai di theo luong thanh toan binh thuong.
    // =====================================================================
    var API_CHO = CTX + '/pos/api/hoa-don-cho';
    var dsCho = [];
    function luuHoaDonCho() {
        if (dangGui) return;
        var b = hd();
        if (!b.dong.length) { toast('Hóa đơn chưa có mặt hàng để lưu chờ', true); return; }
        dangGui = true;
        var p = new URLSearchParams();
        p.set('thaoTac', 'luu'); p.set('khoa', b.khoa); p.set('dong', chuoiDong(b)); p.set('maGiamGia', b.maGiamGia || '');
        p.set('tenKhach', b.tenKhach); p.set('sdtKhach', b.sdt); p.set('ghiChu', b.ghiChu);
        xepHang(function () { return guiPost(API_CHO, p); }).then(function (kq) {
            dangGui = false;
            if (!kq.ok) { toast(kq.thongBao, true); taiSanPham(trangHienTai); return; }
            boHoaDon(b);
            veHoaDon(); taiSanPham(trangHienTai); taiHoaDonCho();
            toast('Đã lưu hóa đơn chờ ' + kq.ma);
        }).catch(function (e) { dangGui = false; if (e.message !== '401') toast('Không kết nối được máy chủ, hóa đơn chờ CHƯA được lưu', true); });
    }
    function taiHoaDonCho() {
        goi(API_CHO).then(function (kq) {
            if (!kq.ok) return;
            dsCho = kq.ds; $('so-hd-cho').textContent = kq.tong;
            if ($('lop-cho').classList.contains('mo')) veHoaDonCho();
        }).catch(function () { });
    }
    function moHoaDonCho() { $('lop-cho').classList.add('mo'); veHoaDonCho(); taiHoaDonCho(); }
    function dongHoaDonCho() { $('lop-cho').classList.remove('mo'); }
    function veHoaDonCho() {
        var h = '';
        dsCho.forEach(function (x) {
            var goiNho = (x.khach ? esc(x.khach) + (x.sdt ? ' · ' + esc(x.sdt) : '') : '') + (x.ghiChu ? (x.khach ? ' — ' : '') + esc(x.ghiChu) : '');
            h += '<div class="cho-dong"><div class="cho-tt"><div><b>' + esc(x.ma) + '</b> <span class="cho-luc">' + esc(x.luc) + ' · ' + esc(x.nv) + '</span></div>' +
                '<div class="cho-goi-nho">' + (goiNho || '<i>Không có ghi chú</i>') + '</div>' +
                '<div class="cho-so">' + x.soMon + ' mặt hàng · ' + x.soLuong + ' cái · <b>' + tien(x.tong) + ' đ</b></div></div>' +
                '<div class="cho-nut"><button class="btn lime" type="button" data-mo="' + x.id + '">Mở lại</button>' +
                '<button class="btn line" type="button" data-xoa="' + x.id + '">Xóa</button></div></div>';
        });
        $('cho-ds').innerHTML = h || '<div class="rong">Chưa có hóa đơn chờ nào.</div>';
    }
    function moLaiHoaDonCho(id) {
        var hienTai = hd(), dungLai = !hienTai.dong.length;          // tab hien tai dang trong thi mo luon vao do, khong tao tab moi
        if (!dungLai && bills.length >= SO_TAB_TOI_DA) { toast('Đã đủ ' + SO_TAB_TOI_DA + ' tab. Hãy hoàn tất thanh toán hoặc đóng bớt tab cũ trước khi tạo thêm.', true); return; }
        var khoa = dungLai ? hienTai.khoa : khoaMoi();
        var p = new URLSearchParams(); p.set('thaoTac', 'mo'); p.set('maHoaDon', id); p.set('khoaMoi', khoa);
        xepHang(function () { return guiPost(API_CHO, p); }).then(function (kq) {
            if (!kq.ok) { toast(kq.thongBao, true); taiHoaDonCho(); return; }
            var nb = dungLai ? hienTai : hoaDonMoi(sttTiepTheo());
            nb.khoa = khoa; nb.giamGia = 0;
            nb.dong = kq.dong.map(function (d) { return {id: d.id, sku: d.sku, ten: d.ten, moTa: d.moTa, giaBan: d.giaBan, giaGoc: d.giaGoc, sl: d.sl}; });
            nb.tenKhach = kq.khach; nb.sdt = kq.sdt; nb.ghiChu = kq.ghiChu; nb.maGiamGia = kq.maGiamGia;
            nb.khach = null; nb.diemDung = 0;
            if (kq.sdt) layKhachTheoSdt(nb);
            else if (kq.khach === 'Khách vãng lai') goi(CTX + '/pos/api/khach-hang?vangLai=1').then(function (r) { if (r.ok) { nb.khach = r.khach; veHoaDon(); } }).catch(function () { });          // hoa don cho chi luu ten + SDT -> tim lai khach thanh vien theo SDT
            if (!dungLai) { bills.push(nb); dangChon = bills.length - 1; }
            dongHoaDonCho(); veHoaDon();
            if (nb.maGiamGia) kiemTraPhieu();
            taiSanPham(trangHienTai); taiHoaDonCho();
            toast('Đã mở lại hóa đơn chờ');
        }).catch(function (e) { if (e.message !== '401') toast('Không kết nối được máy chủ', true); });
    }
    function xoaHoaDonCho(id) {
        if (!confirm('Xóa hóa đơn chờ này? Hàng trong hóa đơn sẽ được hoàn lại kho.')) return;
        var p = new URLSearchParams(); p.set('thaoTac', 'xoa'); p.set('maHoaDon', id);
        xepHang(function () { return guiPost(API_CHO, p); }).then(function (kq) {
            if (!kq.ok) toast(kq.thongBao, true); else toast('Đã xóa hóa đơn chờ, hàng đã hoàn lại kho');
            taiHoaDonCho(); taiSanPham(trangHienTai);
        }).catch(function (e) { if (e.message !== '401') toast('Không kết nối được máy chủ', true); });
    }

    // =====================================================================
    // KHACH HANG THANH VIEN + THE TICH DIEM + DOI DIEM LAY VOUCHER
    // note code nhu nay nhe ban: moi TAB gan voi 1 khach (b.khach). Chua co khach thi KHONG them duoc san pham (kiem tra o themMatHang / chonSanPham).
    // Diem la du lieu cua server: hien o day chi de xem + gui len, server luon kiem tra lai (khong the dung qua so diem that).
    // =====================================================================
    var dsKhachTim = [], dsDoi = [];
    function maKhachHienTai() { var b = hd(); return b && b.khach ? b.khach.id : ''; }
    // ten tab: "Tab 1: Nguyen Van A [VIP]"
    function tenTab(b) { return b.khach ? b.ten + ': ' + b.khach.ten + (b.khach.vangLai ? '' : ' [' + b.khach.tenHang + ']') : b.ten + ': (chưa chọn khách)'; }
    function diemTien(b) { return (b.diemDung || 0) * GIA_DIEM; }
    // so diem toi da dung duoc: khong qua diem khach co va khong qua so tien con phai tra (sau voucher)
    function diemToiDa(b) {
        if (!b.khach || b.khach.vangLai) return 0;
        var tt = tamTinh(b);
        var tienToiDa = Math.max(0, Math.min(Math.floor(tt * TY_LE_TOI_DA / 100), tt - (b.giamGia || 0)));
        var m = Math.min(b.khach.diem || 0, Math.floor(tienToiDa / GIA_DIEM));
        return m < Math.max(1, DIEM_TOI_THIEU) ? 0 : m;
    }
    function chuanHoaDiem(b) {
        if (!b.khach || b.khach.vangLai) { b.diemDung = 0; return; }
        if (!daCoCauHinh || !b.diemDung) return;
        var t = diemToiDa(b);
        if (b.diemDung > t) {
            b.diemDung = t;
            toast(t ? 'Điểm dùng được giảm về mức tối đa: ' + t + ' điểm' : 'Đơn này không còn đủ điều kiện dùng điểm', true);
        } else if (b.diemDung < DIEM_TOI_THIEU) { b.diemDung = 0; }
    }
    function nhapDiem(v) {
        var b = hd(), t = diemToiDa(b);
        if (v > 0 && !t) { toast('Chưa đủ điều kiện dùng điểm (tối thiểu ' + DIEM_TOI_THIEU + ' điểm)', true); v = 0; }
        else if (v > 0 && v < DIEM_TOI_THIEU) { toast('Phải dùng ít nhất ' + DIEM_TOI_THIEU + ' điểm', true); v = 0; }
        else if (v > t) { toast('Đơn này chỉ dùng tối đa ' + t + ' điểm (trần ' + TY_LE_TOI_DA + '% tiền hàng). Đã tự giảm về ' + t, true); v = t; }
        b.diemDung = v;
        veHoaDon();
        $('o-diem').value = v ? v : '';
    }
    function ghiChuDiem(b) {
        var k = b.khach, t = diemToiDa(b);
        if ((k.diem || 0) < DIEM_TOI_THIEU) return 'Cần tối thiểu ' + DIEM_TOI_THIEU + ' điểm mới được dùng';
        if (!t) return 'Đơn chưa đủ để dùng ' + DIEM_TOI_THIEU + ' điểm (trần ' + TY_LE_TOI_DA + '% tiền hàng)';
        return 'Dùng từ ' + Math.max(1, DIEM_TOI_THIEU) + ' đến ' + t + ' điểm (trần ' + TY_LE_TOI_DA + '% tiền hàng)';
    }
    function veKhachThe(b) {
        var k = b.khach, the = $('khach-the');
        if (!k) { the.style.display = 'none'; return; }
        the.style.display = 'block';
        var vl = !!k.vangLai;
        ['kt-hang', 'kt-sdt', 'kt-diem-khung', 'o-diem-dong', 'kt-diem-ghi', 'btn-doi-diem'].forEach(function (id) { $(id).style.display = vl ? 'none' : ''; });
        $('kt-ten').textContent = k.ten;
        $('kt-hang').innerHTML = '<span class="hang ' + esc(k.hang) + '">' + esc(k.tenHang) + '</span>';
        $('kt-sdt').textContent = k.sdt + (k.maThe ? ' · ' + k.maThe : '');
        $('kt-diem').textContent = tien(k.diem);
        if (document.activeElement !== $('o-diem')) $('o-diem').value = b.diemDung ? b.diemDung : '';
        $('o-diem').disabled = $('btn-diem-max').disabled = !diemToiDa(b);
        $('kt-diem-ghi').textContent = '1 điểm = ' + tien(GIA_DIEM) + ' đ' + (b.diemDung ? ' · trừ ' + tien(diemTien(b)) + ' đ' : '') + ' · ' + ghiChuDiem(b) + ' · tích ' + k.tyLe + '%';
    }
    function layCauHinhDiem() { goi(CTX + '/pos/api/diem?thaoTac=cauHinh').then(function (kq) { if (kq.ok) { GIA_DIEM = kq.giaTriDiem || 1000; DIEM_TOI_THIEU = kq.diemToiThieu; TY_LE_TOI_DA = kq.tyLeToiDa; daCoCauHinh = true; SO_TAB_TOI_DA = kq.soTabToiDa || 10; veHoaDon(); } }).catch(function () { }); }
    function datKhachChoTat(k) { bills.forEach(function (b) { if (b.khach && b.khach.id === k.id) b.khach = k; }); }
    function lamMoiKhach() {            // F5: lay lai diem / hang moi nhat cua cac khach dang mo
        bills.forEach(function (b) {
            if (!b.khach) return;
            goi(CTX + '/pos/api/khach-hang?id=' + b.khach.id).then(function (kq) { if (kq.ok) { datKhachChoTat(kq.khach); veHoaDon(); } }).catch(function () { });
        });
    }
    function capNhatKhachSauThanhToan(k) { if (k) { datKhachChoTat(k); } }
    function layKhachTheoSdt(nb) {
        goi(CTX + '/pos/api/khach-hang?sdt=' + encodeURIComponent(nb.sdt)).then(function (kq) { if (kq.ok) { nb.khach = kq.khach; veHoaDon(); } }).catch(function () { });
    }

    // ---------- popup chon / tao khach ----------
    function chonVangLai() {
        var b = hd();
        goi(CTX + '/pos/api/khach-hang?vangLai=1').then(function (kq) {
            if (!kq.ok) { toast(kq.thongBao, true); return; }
            if (bills.indexOf(b) !== dangChon) return;      // thu ngan da chuyen tab trong luc cho
            chonKhach(kq.khach);
        }).catch(function (e) { if (e.message !== '401') toast('Không kết nối được máy chủ', true); });
    }
    function moPopupKhach() {
        $('lop-khach').classList.add('mo');
        $('kh-loi').textContent = ''; $('kh-form-khung').style.display = 'none'; $('kh-tim').value = '';
        timKhach();
        setTimeout(function () { $('kh-tim').focus(); }, 50);
    }
    function dongPopupKhach() { $('lop-khach').classList.remove('mo'); }
    var henKhach = null;
    function timKhach() {
        clearTimeout(henKhach);
        henKhach = setTimeout(function () {
            goi(CTX + '/pos/api/khach-hang?tuKhoa=' + encodeURIComponent($('kh-tim').value.trim())).then(function (kq) {
                if (!kq.ok) { $('kh-loi').textContent = kq.thongBao; return; }
                dsKhachTim = kq.ds; veDsKhach();
            }).catch(function () { });
        }, 250);
    }
    function veDsKhach() {
        var h = '';
        dsKhachTim.forEach(function (k, i) {
            h += '<div class="kh-dong" data-k="' + i + '"><div><b>' + esc(k.ten) + '</b><small>' + esc(k.sdt) + ' · ' + esc(k.maThe) + '</small></div>' +
                '<div style="text-align:right"><span class="hang ' + esc(k.hang) + '">' + esc(k.tenHang) + '</span><small>' + tien(k.diem) + ' điểm</small></div></div>';
        });
        $('kh-ds').innerHTML = h || '<div class="rong">Không tìm thấy khách. Bấm "Tạo khách mới" để thêm nhanh.</div>';
    }
    function chonKhach(k) {
        var b = hd();
        b.khach = k; b.tenKhach = k.ten; b.sdt = k.sdt; b.diemDung = 0;
        dsVoucher = []; dsVcTamTinh = -1;                       // danh sach voucher phu thuoc khach (voucher trong vi)
        dongPopupKhach(); veHoaDon();
        if (b.maGiamGia) kiemTraPhieu();
        toast('Đã chọn khách ' + k.ten + ' [' + k.tenHang + ']');
        $('o-tim').focus();
    }
    function taoKhachNhanh() {
        var p = new URLSearchParams();
        p.set('sdt', $('kh-sdt').value.trim()); p.set('hoTen', $('kh-ten').value.trim()); p.set('ngaySinh', $('kh-ngaysinh').value);
        p.set('gioiTinh', $('kh-gioitinh').value); p.set('ghiChu', $('kh-ghichu').value.trim());
        guiPost(CTX + '/pos/api/khach-hang', p).then(function (kq) {
            if (!kq.ok) { $('kh-loi').textContent = kq.thongBao; return; }
            ['kh-sdt', 'kh-ten', 'kh-ngaysinh', 'kh-ghichu'].forEach(function (id) { $(id).value = ''; });
            chonKhach(kq.khach);
        }).catch(function (e) { if (e.message !== '401') $('kh-loi').textContent = 'Không kết nối được máy chủ'; });
    }

    // ---------- popup doi diem lay voucher ----------
    function dongDoiDiem() { $('lop-doi-diem').classList.remove('mo'); }
    function moDoiDiem() {
        var b = hd();
        if (!b.khach) { moPopupKhach(); return; }
        if (b.khach.vangLai) return;
        $('lop-doi-diem').classList.add('mo');
        $('dd-ds').innerHTML = '<div class="rong">Đang tải...</div>';
        goi(CTX + '/pos/api/diem?thaoTac=dsDoi&maKhach=' + b.khach.id).then(function (kq) {
            if (!kq.ok) { $('dd-ds').innerHTML = '<div class="rong">' + esc(kq.thongBao) + '</div>'; return; }
            dsDoi = kq.ds; veDoiDiem();
        }).catch(function () { $('dd-ds').innerHTML = '<div class="rong">Không tải được danh sách voucher</div>'; });
    }
    function veDoiDiem() {
        var b = hd(), h = '';
        $('dd-ghi-chu').textContent = b.khach.ten + ' đang có ' + tien(b.khach.diem) + ' điểm. Đổi xong, điểm bị trừ ngay và voucher vào ví của khách.';
        dsDoi.forEach(function (v) {
            var du = b.khach.diem >= v.diemCan;
            h += '<div class="vc' + (du ? '' : ' khoa') + '"><div class="vc-muc"><div>' + v.diemCan + '<small>ĐIỂM</small></div></div>' +
                '<div class="vc-than"><div><span class="vc-ten">' + esc(v.ten) + '</span><span class="vc-ma">' + esc(v.ma) + '</span></div>' +
                '<div class="vc-mo-ta">' + esc(v.moTa) + (v.donToiThieu > 0 ? ' cho hóa đơn từ ' + tien(v.donToiThieu) + ' đ' : '') + '</div>' +
                '<ul class="vc-chi-tiet"><li>Hạn dùng: đến ' + esc(v.hanDung) + '</li></ul>' +
                (du ? '' : '<div class="vc-thieu">Còn thiếu ' + tien(v.diemCan - b.khach.diem) + ' điểm</div>') + '</div>' +
                '<div class="vc-chon"><button class="btn ' + (du ? 'lime' : 'line') + '" type="button" data-doi="' + v.maPhieu + '"' + (du ? '' : ' disabled') + '>Đổi</button></div></div>';
        });
        $('dd-ds').innerHTML = h || '<div class="rong">Hiện chưa có voucher nào cho đổi bằng điểm.</div>';
    }
    function doiDiem(maPhieu) {
        var b = hd(), khach = b.khach;
        if (!confirm('Đổi điểm lấy voucher này? Điểm sẽ bị trừ ngay.')) return;
        var p = new URLSearchParams(); p.set('thaoTac', 'doi'); p.set('maKhach', khach.id); p.set('maPhieu', maPhieu);
        xepHang(function () { return guiPost(CTX + '/pos/api/diem', p); }).then(function (kq) {
            if (!kq.ok) { toast(kq.thongBao, true); moDoiDiem(); return; }
            khach.diem = kq.diemConLai; datKhachChoTat(khach);
            dsVoucher = []; dsVcTamTinh = -1;
            toast('Đã đổi voucher ' + kq.ma + ' — còn ' + tien(kq.diemConLai) + ' điểm');
            // de bai: cap vao vi HOAC ap thang vao don. Don chua co voucher thi ap luon, co roi thi de trong vi (hien o popup Voucher voi dau 🎁)
            if (!b.maGiamGia) { b.maGiamGia = kq.ma; kiemTraPhieu(); }
            veHoaDon(); moDoiDiem();
        }).catch(function (e) { if (e.message !== '401') toast('Không kết nối được máy chủ', true); });
    }

    // ---------- gan su kien ----------
    function ganSuKien() {
        $('luoi').addEventListener('click', function (e) {
            var the = e.target.closest('.the'); if (!the) return;
            var sp = timSanPham(parseInt(the.dataset.sp, 10));
            if (sp) chonSanPham(sp);
        });
        $('phan-trang').addEventListener('click', function (e) { if (e.target.dataset.t) taiSanPham(parseInt(e.target.dataset.t, 10)); });
        $('o-tim').addEventListener('input', locLai);
        $('o-tim').addEventListener('keydown', function (e) {
            if (e.key !== 'Enter') return;
            e.preventDefault();
            var tu = this.value.trim(); if (!tu) return;
            if (/\s/.test(tu)) { taiSanPham(1); return; }
            // 1 tu lien: co the la MA HANG (quet ma vach) -> them thang vao hoa don
            goi(CTX + '/pos/api/san-pham?sku=' + encodeURIComponent(tu)).then(function (kq) {
                if (kq.ok) { themMatHang(kq.item, 1); $('o-tim').value = ''; taiSanPham(1); }
                else { taiSanPham(1); }
            }).catch(function () { });
        });
        truongLoc.forEach(function (k) { $('loc-' + k).addEventListener(k === 'giaTu' || k === 'giaDen' ? 'input' : 'change', locLai); });
        $('loc-km').addEventListener('change', locLai);
        $('btn-xoa-loc').onclick = xoaLoc;
        $('btn-loc').onclick = function () { $('bo-loc').classList.toggle('mo'); };
        document.querySelectorAll('.chips-nhanh button').forEach(function (b) {
            b.onclick = function () { $('loc-loai').value = b.dataset.loai; document.querySelectorAll('.chips-nhanh button').forEach(function (x) { x.classList.toggle('on', x === b); }); taiSanPham(1); };
        });

        $('tabs').addEventListener('click', function (e) {
            if (e.target.dataset.x !== undefined) {
                var i = parseInt(e.target.dataset.x, 10);
                if (bills[i].dong.length && !confirm('Đóng hóa đơn "' + bills[i].ten + '" đang có hàng?')) return;
                traHang(bills[i]);                       // hoan ton kho phan tab nay dang giu
                bills.splice(i, 1); dangChon = Math.min(dangChon, bills.length - 1); veHoaDon(); return;
            }
            if (e.target.id === 'them-hd') { hoaDonMoiTab(); return; }
            var tab = e.target.closest('.tab'); if (tab) { dangChon = parseInt(tab.dataset.i, 10); veHoaDon(); }
        });
        $('dong-hd').addEventListener('click', function (e) {
            var d = e.target.dataset;
            if (d.chonKhach) { moPopupKhach(); return; }
            var b = hd();
            function dong(id) { for (var i = 0; i < b.dong.length; i++) if (b.dong[i].id === id) return b.dong[i]; return null; }
            if (d.g) { var x = dong(parseInt(d.g, 10)); if (x) doiSL(x.id, x.sl - 1); }
            if (d.t) { var y = dong(parseInt(d.t, 10)); if (y) doiSL(y.id, y.sl + 1); }
            if (d.d) { doiSL(parseInt(d.d, 10), 0); }
        });
        $('dong-hd').addEventListener('change', function (e) { if (e.target.dataset.s) doiSL(parseInt(e.target.dataset.s, 10), so(e.target.value)); });

        $('btn-phieu').onclick = function () { var b = hd(); b.maGiamGia = $('o-phieu').value.trim().toUpperCase(); if (!b.maGiamGia) { b.giamGia = 0; veHoaDon(); return; } kiemTraPhieu(); };
        $('o-phieu').addEventListener('keydown', function (e) { if (e.key === 'Enter') { e.preventDefault(); $('btn-phieu').click(); } });
        $('btn-bo-phieu').onclick = function () { var b = hd(); b.maGiamGia = ''; b.giamGia = 0; veHoaDon(); };
        // popup chon voucher
        $('btn-ds-phieu').onclick = moVoucher;
        $('vc-dong').onclick = dongVoucher;
        $('vc-tim').addEventListener('input', veVoucher);
        $('vc-ds').addEventListener('click', function (e) { var n = e.target.closest('[data-ma]'); if (n) chonVoucher(n.dataset.ma); });
        $('lop-voucher').addEventListener('click', function (e) { if (e.target === this) dongVoucher(); });   // bam ra vung toi ben ngoai de dong

        // popup chon bien the (phan loai) cua san pham
        $('bt-dong').onclick = dongPopupBienThe;
        $('lop-bt').addEventListener('click', function (e) { if (e.target === this) dongPopupBienThe(); });
        $('bt-tim').addEventListener('input', veBienThe);
        $('bt-ds').addEventListener('click', xuLyClickBienThe);
        $('bt-ds').addEventListener('input', function (e) { if (e.target.classList.contains('bt-sl')) e.target.value = e.target.value.replace(/\D/g, ''); });   // o so luong chi nhan chu so
        $('bt-ds').addEventListener('change', function (e) { if (e.target.classList.contains('bt-sl')) capNhatBienThe(); });
        document.addEventListener('keydown', function (e) { if (e.key === 'Escape' && spDangMo) dongPopupBienThe(); });
        ganGoiYVoucher();

        // popup thanh toan chia doi: 3 o tien (mat / chuyen khoan / the) + 2 o ma tham chieu
        ['mat', 'ck', 'the'].forEach(function (k) {
            $('tt-' + k).addEventListener('input', function () { hd().tt[k] = so(this.value); this.value = hd().tt[k] ? tien(hd().tt[k]) : ''; capNhatThanhToan(); });
            $('tt-' + k).addEventListener('keydown', function (e) { if (e.key === 'Enter') { e.preventDefault(); hoanTatThanhToan(); } });
            $('tt-' + k).addEventListener('focus', function () { this.select(); });
        });
        $('tt-ck-ma').addEventListener('input', function () { hd().tt.maCk = this.value; luu(); });
        $('tt-the-ma').addEventListener('input', function () { hd().tt.maThe = this.value; luu(); });
        $('lop-tt').addEventListener('click', function (e) {
            if (e.target === this) { dongThanhToan(); return; }                    // bam ra vung toi ben ngoai de dong
            var n = e.target.closest('[data-dien]'); if (n) dienDu(n.dataset.dien);
        });
        $('tt-nhanh').addEventListener('click', function (e) { if (e.target.dataset.v) { hd().tt.mat = parseInt(e.target.dataset.v, 10); $('tt-mat').value = tien(hd().tt.mat); capNhatThanhToan(); } });
        $('tt-dong').onclick = dongThanhToan;
        $('tt-huy').onclick = dongThanhToan;
        $('tt-hoan-tat').onclick = hoanTatThanhToan;
        $('o-khach').addEventListener('input', function () { hd().tenKhach = this.value; luu(); });
        $('o-sdt').addEventListener('input', function () { hd().sdt = this.value; luu(); });
        $('o-ghichu').addEventListener('input', function () { hd().ghiChu = this.value; luu(); });
        $('btn-tra').onclick = moThanhToan;
        $('btn-xoa-hd').onclick = function () {
            if (hd().dong.length && !confirm('Xóa toàn bộ mặt hàng trong hóa đơn này?')) return;
            traHang(hd());                           // Huy don / Xoa gio: hoan ton kho toan bo phan dang giu
            var ten = hd().ten, kh = hd().khach, tk = hd().tenKhach, sd = hd().sdt; bills[dangChon] = hoaDonMoi(1); bills[dangChon].ten = ten; bills[dangChon].khach = kh; bills[dangChon].tenKhach = tk; bills[dangChon].sdt = sd; veHoaDon();
        };
        // hoa don cho
        $('btn-luu-cho').onclick = luuHoaDonCho;
        $('btn-hd-cho').onclick = function (e) { e.preventDefault(); moHoaDonCho(); };
        $('cho-dong').onclick = dongHoaDonCho;
        $('lop-cho').addEventListener('click', function (e) { if (e.target === this) dongHoaDonCho(); });
        $('cho-ds').addEventListener('click', function (e) {
            var m = e.target.closest('[data-mo]'), x = e.target.closest('[data-xoa]');
            if (m) moLaiHoaDonCho(parseInt(m.dataset.mo, 10)); else if (x) xoaHoaDonCho(parseInt(x.dataset.xoa, 10));
        });
        $('tc-moi').onclick = function () { $('lop-tc').classList.remove('mo'); $('o-tim').focus(); };

        // ===== KHACH HANG + THE TICH DIEM =====
        $('kh-dong').onclick = dongPopupKhach;
        $('lop-khach').addEventListener('click', function (e) { if (e.target === this) dongPopupKhach(); });
        $('kh-tim').addEventListener('input', timKhach);
        $('kh-ds').addEventListener('click', function (e) { var n = e.target.closest('[data-k]'); if (n && dsKhachTim[+n.dataset.k]) chonKhach(dsKhachTim[+n.dataset.k]); });
        $('kh-hien-form').onclick = function () {
            $('kh-form-khung').style.display = 'block';
            var tu = $('kh-tim').value.trim();
            if (/^\d+$/.test(tu)) $('kh-sdt').value = tu; else if (tu) $('kh-ten').value = tu;
            $('kh-sdt').focus();
        };
        $('kh-luu').onclick = taoKhachNhanh;
        $('btn-doi-khach').onclick = moPopupKhach;
        $('btn-chon-khach').onclick = moPopupKhach;
        $('btn-vang-lai').onclick = chonVangLai;
        $('kh-vang-lai').onclick = chonVangLai;
        $('btn-doi-diem').onclick = moDoiDiem;
        $('btn-diem-max').onclick = function () { var b = hd(); b.diemDung = diemToiDa(b); veHoaDon(); };
        $('o-diem').addEventListener('change', function () { nhapDiem(so(this.value)); });
        $('o-diem').addEventListener('keydown', function (e) { if (e.key === 'Enter') { e.preventDefault(); this.blur(); } });
        $('dd-dong').onclick = dongDoiDiem;
        $('lop-doi-diem').addEventListener('click', function (e) { if (e.target === this) dongDoiDiem(); });
        $('dd-ds').addEventListener('click', function (e) { var n = e.target.closest('[data-doi]'); if (n) doiDiem(parseInt(n.dataset.doi, 10)); });

        // ===== PHIM TAT =====
        // note code nhu nay nhe ban: Alt+N = hoa don moi (tab moi) · F2 = nhay vao o tim kiem · F8 = mo popup thanh toan, bam lan nua (khi popup dang mo) = hoan tat don.
        //   Dung e.code === 'KeyN' (khong dung e.key) vi tren Mac Alt+N ra ky tu khac. Popup thanh toan / voucher / phan loai dang mo thi chan Alt+N va F2 (bam Esc truoc).
        document.addEventListener('keydown', function (e) {
            var coPopup = $('lop-tt').classList.contains('mo') || $('lop-voucher').classList.contains('mo') || $('lop-bt').classList.contains('mo') || $('lop-cho').classList.contains('mo') || $('lop-khach').classList.contains('mo') || $('lop-doi-diem').classList.contains('mo');
            if (e.key === 'F2') {
                e.preventDefault();
                if (coPopup) return;
                $('lop-tc').classList.remove('mo');              // dang hien "thanh toan thanh cong" thi dong lai de ban tiep ngay
                $('o-tim').focus(); $('o-tim').select();
            } else if (e.altKey && !e.ctrlKey && !e.metaKey && e.code === 'KeyN') {
                e.preventDefault();
                if (coPopup) return;
                $('lop-tc').classList.remove('mo');
                hoaDonMoiTab();
            } else if (e.key === 'F4') { e.preventDefault(); if (!coPopup) hoaDonMoiTab(); }
            else if (e.key === 'F9') {                                  // F9 = Luu hoa don cho
                e.preventDefault();
                if (!coPopup && !$('lop-tc').classList.contains('mo')) luuHoaDonCho();
            }
            else if (e.key === 'F8') {
                e.preventDefault();
                if ($('lop-khach').classList.contains('mo') || $('lop-doi-diem').classList.contains('mo') || $('lop-tc').classList.contains('mo') || $('lop-voucher').classList.contains('mo') || $('lop-bt').classList.contains('mo') || $('lop-cho').classList.contains('mo')) return;
                if ($('lop-tt').classList.contains('mo')) hoanTatThanhToan();      // popup dang mo: F8 = hoan tat don hang
                else moThanhToan();                                                  // chua mo: F8 = mo popup thanh toan
            }
            else if (e.key === 'Escape') { $('lop-tc').classList.remove('mo'); dongVoucher(); dongThanhToan(); dongHoaDonCho(); dongPopupKhach(); dongDoiDiem(); }
        });
        // dong ho
        function chay() { var n = new Date(); $('dong-ho').textContent = n.toLocaleTimeString('vi-VN', {hour: '2-digit', minute: '2-digit'}) + ' · ' + n.toLocaleDateString('vi-VN'); }
        chay(); setInterval(chay, 30000);
    }
    function sttTiepTheo() { var stt = 1; bills.forEach(function (b) { var m = /(\d+)$/.exec(b.ten); if (m && parseInt(m[1], 10) >= stt) stt = parseInt(m[1], 10) + 1; }); return stt; }
    function hoaDonMoiTab() {
        // note code nhu nay nhe ban: toi da 10 tab. Du 10 tab thi bao ro de thu ngan thanh toan hoac dong bot tab cu
        if (bills.length >= SO_TAB_TOI_DA) { toast('Đã đủ ' + SO_TAB_TOI_DA + ' tab khách hàng. Hãy hoàn tất thanh toán hoặc đóng bớt tab cũ trước khi tạo thêm tab mới.', true); return; }
        bills.push(hoaDonMoi(sttTiepTheo())); dangChon = bills.length - 1; veHoaDon();
        // note code nhu nay nhe ban: tab moi chua co khach, thu ngan bam "Chon / tao khach" o ben phai de mo popup (khong tu bat)
    }

    window.addEventListener('DOMContentLoaded', function () {
        nap(); ganSuKien(); veHoaDon(); taiSanPham(1); $('o-tim').focus();
        layCauHinhDiem(); lamMoiKhach();                   // gia tri 1 diem + lam moi diem / hang cua khach trong cac tab
        doiChieuKhiTai();                                  // F5: dong bo gio luu o may len server, khong tru dup
        taiHoaDonCho(); setInterval(taiHoaDonCho, 60000);   // so hoa don cho tren Header
        // luc mo trang: kiem tra lai ma giam gia cua hoa don dang chon (neu co)
        if (hd().maGiamGia) kiemTraPhieu();
    });
})();

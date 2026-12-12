/* CA BAN HANG tren POS: mo ca (bat buoc), thu / chi nhanh, chot ca. Goi API /pos/api/ca (PosCaApiServlet).
   note code nhu nay nhe ban: file rieng, nap SAU pos.js, dung chung bien CTX khai bao trong ban-hang.jsp. */
(function () {
    'use strict';
    var HEADERS = {'Content-Type': 'application/x-www-form-urlencoded'};
    var tienDuKien = 0;
    var maCaVuaChot = null;       // ma ca vua chot xong, dung cho nut "In phieu chot ca"
    var dangChan = false;         // true khi dang hien popup CHAN (nhan vien, cua hang chua mo ca)
    var timerKiemTra = null;

    function $(id) { return document.getElementById(id); }
    function tien(n) { return Math.round(Number(n) || 0).toLocaleString('vi-VN'); }
    function chiSo(chuoi) { return String(chuoi || '').replace(/[^\d]/g, ''); }     // chi giu chu so de gui len server
    function toast(noiDung, loi) {
        var t = $('toast'); t.textContent = noiDung; t.className = loi ? 'loi' : ''; t.style.display = 'block';
        clearTimeout(t._h); t._h = setTimeout(function () { t.style.display = 'none'; }, 3200);
    }
    function moLop(id) { $(id).classList.add('mo'); }
    function dongLop(id) { $(id).classList.remove('mo'); }
    function dinhDangO(o) { var s = chiSo(o.value); o.value = s ? tien(s) : ''; }    // go 1500000 -> hien 1.500.000

    function goi(url, tuyChon) {
        return fetch(url, tuyChon).then(function (r) {
            if (r.status === 401) { toast('Hết phiên đăng nhập, đang chuyển về trang đăng nhập...', true); setTimeout(function () { location.href = CTX + '/dang-nhap'; }, 1200); throw new Error('401'); }
            return r.json();
        });
    }
    function layCa() { return goi(CTX + '/pos/api/ca'); }
    function guiCa(thaoTac, tham) {
        var p = new URLSearchParams(tham); p.set('thaoTac', thaoTac);
        return goi(CTX + '/pos/api/ca', {method: 'POST', headers: HEADERS, body: p.toString()});
    }

    // ---------- MO CA ----------
    function kiemTraCa() {
        layCa().then(function (r) {
            if (!r.ok) { return; }
            // note code nhu nay nhe ban: nhan vien KHONG duoc chot ca => an nut "Chot ca" (server van chan neu goi API truc tiep)
            if (r.duocQuanLy === false) {
                $('btn-ca-chot').style.display = 'none';
                // nhan vien: kiem tra lai moi 15 giay de biet quan ly da mo / da chot ca chua
                if (!timerKiemTra) { timerKiemTra = setInterval(kiemTraCa, 15000); }
            }
            if (!r.dangMo) {
                if (r.duocQuanLy === false) {
                    // note code nhu nay nhe ban: NHAN VIEN + chua mo ca -> popup CHAN ban hang, khong co cach dong
                    dangChan = true; moLop('lop-ca-chua-mo');
                } else {
                    // note code nhu nay nhe ban: QUAN LY / QUAN TRI + chua mo ca -> bat popup MO CA bat buoc, khong co cach dong
                    $('ca-mo-loi').textContent = ''; moLop('lop-ca-mo'); $('ca-dau-ca').focus();
                }
            } else if (dangChan) {
                location.reload();      // quan ly vua mo ca -> tai lai trang de nhan vien ban hang binh thuong
            }
        }).catch(function () { });
    }
    function moCa() {
        guiCa('mo', {tienDauCa: chiSo($('ca-dau-ca').value)}).then(function (r) {
            if (r.ok) { toast(r.thongBao); dongLop('lop-ca-mo'); setTimeout(function () { location.reload(); }, 500); }
            else { $('ca-mo-loi').textContent = r.thongBao; }
        }).catch(function () { });
    }

    // ---------- THU / CHI NHANH ----------
    function moThuChi() { $('ca-tc-loi').textContent = ''; moLop('lop-ca-thuchi'); $('ca-tc-tien').focus(); }
    function luuThuChi() {
        guiCa('thuChi', {loai: $('ca-tc-loai').value, soTien: chiSo($('ca-tc-tien').value), lyDo: $('ca-tc-lydo').value}).then(function (r) {
            if (r.ok) {
                toast('Đã lưu phiếu ' + ($('ca-tc-loai').value === 'THU' ? 'thu' : 'chi') + ' ' + $('ca-tc-tien').value + ' đ');
                $('ca-tc-tien').value = ''; $('ca-tc-lydo').value = ''; dongLop('lop-ca-thuchi');
            } else { $('ca-tc-loi').textContent = r.thongBao; }
        }).catch(function () { });
    }

    // ---------- CHOT CA ----------
    function moChotCa() {
        layCa().then(function (r) {
            if (!r.ok) { toast(r.thongBao, true); return; }
            if (!r.dangMo) { kiemTraCa(); return; }
            if (r.duocQuanLy === false) { toast('Chỉ quản lý hoặc quản trị viên mới được chốt ca', true); return; }
            tienDuKien = r.tienDuKien;
            $('ca-c-moluc').textContent = r.moLuc;
            $('ca-c-dau').textContent = tien(r.tienDauCa) + ' đ';
            $('ca-c-mat').textContent = tien(r.tienMat) + ' đ';
            $('ca-c-ck').textContent = tien(r.chuyenKhoan) + ' đ';
            $('ca-c-thu').textContent = tien(r.tongThu) + ' đ';
            $('ca-c-chi').textContent = tien(r.tongChi) + ' đ';
            $('ca-c-nhan').textContent = tien(r.tienMatNhan) + ' đ';     // tien mat khach dua (chua tru tien thua)
            $('ca-c-the').textContent = tien(r.tongThe) + ' đ';
            $('ca-c-khac').textContent = 'thu ' + tien(r.thuKhac) + ' · chi ' + tien(r.chiKhac) + ' đ';
            $('ca-c-thua').textContent = tien(r.tienThua) + ' đ';       // tien thua tra khach cua cac hoa don trong ca
            $('ca-c-dukien').textContent = tien(r.tienDuKien) + ' đ';
            $('ca-c-thucte').value = ''; $('ca-c-ghichu').value = '';
            $('ca-c-chenh').textContent = ''; $('ca-c-chenh').className = 'ca-chenh'; $('ca-chot-loi').textContent = '';
            moLop('lop-ca-chot'); $('ca-c-thucte').focus();
        }).catch(function () { });
    }
    // chenh lech = thuc te - du kien: am = THIEU, duong = THUA
    function tinhChenhLech() {
        var o = $('ca-c-chenh'), s = chiSo($('ca-c-thucte').value);
        if (!s) { o.textContent = ''; o.className = 'ca-chenh'; return; }
        var cl = parseInt(s, 10) - tienDuKien;
        if (cl === 0) { o.textContent = 'Khớp tiền'; o.className = 'ca-chenh khop'; }
        else if (cl > 0) { o.textContent = 'Thừa ' + tien(cl) + ' đ'; o.className = 'ca-chenh thua'; }
        else { o.textContent = 'Thiếu ' + tien(-cl) + ' đ'; o.className = 'ca-chenh thieu'; }
    }
    function xacNhanChot() {
        guiCa('chot', {tienThucTe: chiSo($('ca-c-thucte').value), ghiChu: $('ca-c-ghichu').value}).then(function (r) {
            if (r.ok) {
                // note code nhu nay nhe ban: chot xong KHONG tai lai ngay, hien popup co nut IN PHIEU CHOT CA (bam Dong moi tai lai -> popup mo ca hien lai)
                toast('Đã chốt ca'); dongLop('lop-ca-chot');
                maCaVuaChot = r.maCa; $('ca-xong-ma').textContent = '#' + r.maCa; moLop('lop-ca-chot-xong');
            }
            else { $('ca-chot-loi').textContent = r.thongBao; }
        }).catch(function () { });
    }

    function enterThi(o, ham) { o.addEventListener('keydown', function (e) { if (e.key === 'Enter') { e.preventDefault(); ham(); } }); }

    // ---------- gan su kien ----------
    $('ca-mo-ok').addEventListener('click', moCa);
    $('ca-sang-quan-ly').addEventListener('click', function () { location.href = CTX + '/wp-admin'; });   // nut "Sang trang quan ly" tren popup mo ca
    $('ca-dau-ca').addEventListener('input', function () { dinhDangO(this); });
    enterThi($('ca-dau-ca'), moCa);

    $('btn-ca-thu-chi').addEventListener('click', function (e) { e.preventDefault(); moThuChi(); });
    $('ca-tc-ok').addEventListener('click', luuThuChi);
    $('ca-tc-dong').addEventListener('click', function () { dongLop('lop-ca-thuchi'); });
    $('ca-tc-tien').addEventListener('input', function () { dinhDangO(this); });
    enterThi($('ca-tc-lydo'), luuThuChi);

    $('btn-ca-chot').addEventListener('click', function (e) { e.preventDefault(); moChotCa(); });
    $('ca-chot-ok').addEventListener('click', xacNhanChot);
    $('ca-chot-dong').addEventListener('click', function () { dongLop('lop-ca-chot'); });
    $('ca-c-thucte').addEventListener('input', function () { dinhDangO(this); tinhChenhLech(); });
    enterThi($('ca-c-ghichu'), xacNhanChot);

    // ---------- IN PHIEU CHOT CA + DANG XUAT (popup moi) ----------
    $('ca-xong-in').addEventListener('click', function () {
        if (maCaVuaChot) { window.open(CTX + '/pos/in-phieu-chot-ca?id=' + maCaVuaChot + '&tuDong=1', '_blank'); }
    });
    $('ca-xong-dong').addEventListener('click', function () { dongLop('lop-ca-chot-xong'); location.reload(); });
    $('ca-chua-mo-thoat').addEventListener('click', function () { location.href = CTX + '/dang-xuat'; });

    kiemTraCa();        // vao POS la kiem tra ca ngay
})();
/* PickHub admin: thong bao (toast) + hop thoai xac nhan (confirm). Nap tu layout/header.jspf */
(function () {

    // ================= TOAST =================
    function layKhung() {
        var k = document.getElementById('phToastWrap');
        if (!k) {
            k = document.createElement('div');
            k.id = 'phToastWrap';
            k.className = 'ph-toast-wrap';
            document.body.appendChild(k);
        }
        return k;
    }

    // loai = 'ok' (thanh cong) | 'loi' (that bai)
    function hienToast(noiDung, loai) {
        if (!noiDung) return;
        var t = document.createElement('div');
        t.className = 'ph-toast ' + (loai === 'loi' ? 'loi' : 'ok');
        t.setAttribute('role', loai === 'loi' ? 'alert' : 'status');

        var bieuTuong = document.createElement('span');
        bieuTuong.className = 'ph-toast-icon';
        bieuTuong.textContent = loai === 'loi' ? '!' : '\u2713';

        var chu = document.createElement('span');
        chu.className = 'ph-toast-text';
        chu.textContent = noiDung;                       // textContent: khong bi chen HTML

        var dong = document.createElement('button');
        dong.type = 'button';
        dong.setAttribute('aria-label', 'Đóng');
        dong.textContent = '\u00d7';

        t.appendChild(bieuTuong); t.appendChild(chu); t.appendChild(dong);
        layKhung().appendChild(t);

        function tat() { if (t.parentNode) t.parentNode.removeChild(t); }
        dong.addEventListener('click', tat);
        // note code nhu nay nhe ban: thanh cong tu tat sau 4 giay, LOI giu lau hon (8 giay) de nguoi dung kip doc chi tiet
        setTimeout(tat, loai === 'loi' ? 8000 : 4000);
    }
    window.phToast = hienToast;

    // note code nhu nay nhe ban: server gui thong bao flash qua the an <div class="ph-flash"> (xem header.jspf), o day doc ra roi hien toast
    document.querySelectorAll('.ph-flash').forEach(function (el) {
        hienToast(el.textContent.trim(), el.getAttribute('data-loai'));
    });

    // ================= HOP THOAI XAC NHAN =================
    function hienXacNhan(cauHoi, khiDongY) {
        var nen = document.createElement('div');
        nen.className = 'ph-modal-bg';
        nen.innerHTML =
            '<div class="ph-modal" role="dialog" aria-modal="true">' +
            '<h3>Xác nhận</h3><p></p>' +
            '<div class="acts"><button type="button" class="btn line" data-huy>Hủy</button>' +
            '<button type="button" class="btn lime" data-dongy>Đồng ý</button></div></div>';
        nen.querySelector('p').textContent = cauHoi;
        document.body.appendChild(nen);

        function dong() { document.removeEventListener('keydown', phim); if (nen.parentNode) nen.parentNode.removeChild(nen); }
        function phim(e) { if (e.key === 'Escape') dong(); }
        document.addEventListener('keydown', phim);

        nen.querySelector('[data-huy]').addEventListener('click', dong);
        nen.addEventListener('click', function (e) { if (e.target === nen) dong(); });   // bam ra ngoai = huy
        var nutDongY = nen.querySelector('[data-dongy]');
        nutDongY.addEventListener('click', function () { dong(); khiDongY(); });
        nutDongY.focus();
    }
    window.phXacNhan = hienXacNhan;

    // note code nhu nay nhe ban: form nao co data-confirm="cau hoi" se hien hop thoai truoc khi gui.
    // Su kien submit chi chay SAU khi trinh duyet kiem tra xong required/pattern, nen xac nhan luon den sau validate.
    document.addEventListener('submit', function (e) {
        var form = e.target;
        var cauHoi = form.getAttribute ? form.getAttribute('data-confirm') : null;
        if (!cauHoi || form.getAttribute('data-da-xac-nhan') === '1') return;
        e.preventDefault();
        hienXacNhan(cauHoi, function () {
            form.setAttribute('data-da-xac-nhan', '1');      // danh dau de lan submit sau khong hoi lai
            var nut = form.querySelectorAll('button[type=submit]');
            for (var i = 0; i < nut.length; i++) nut[i].disabled = true;   // chong bam 2 lan tao 2 san pham
            form.submit();
        });
    });
})();
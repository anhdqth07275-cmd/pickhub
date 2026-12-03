package service;

import dto.DanhMucNodeDTO;
import dto.PhanTrang;
import entity.DanhMuc;
import exception.NghiepVuException;
import repository.DanhMucRepository;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/**
 * Nghiep vu danh muc (cay cha - con 2 cap: Vot -> Carbon / Fiberglass / Graphite).
 * M3 (san pham) va storefront goi: layCayDanhMuc(), layDanhMucDangHoatDong().
 */
public class DanhMucService {

    private final DanhMucRepository repo = new DanhMucRepository();

    // ---------------- DANH SACH DANG CAY (man hinh quan ly danh muc) ----------------

    /**
     * Danh sach hien thi theo thu tu CAY: danh muc cha, ngay duoi la cac danh muc con cua no (khong tach cha len tren, con xuong duoi).
     * note code nhu nay nhe ban: luat tim kiem
     *   - tim ten CHA   -> hien cha + TAT CA con cua no
     *   - tim ten CON   -> hien con + cha cua no (de biet con thuoc cha nao)
     *   - loc trang thai -> chi hien dong dung trang thai; cha khac trang thai van hien neu con cua no khop (lam moc)
     * Tim kiem khong phan biet hoa thuong va khong phan biet dau (go "vot" van ra "Vợt").
     */
    public PhanTrang<DanhMuc> timKiemDangCay(String tuKhoa, String trangThai, int trang, int kichThuoc) {
        String tk = boDau(tuKhoa);
        boolean coTuKhoa = !tk.isEmpty();
        boolean coTrangThai = trangThai != null && !trangThai.trim().isEmpty();

        List<DanhMuc> tatCa = repo.layTatCa();          // da sap theo maDanhMuc tang dan
        List<DanhMuc> ketQua = new ArrayList<DanhMuc>();

        for (DanhMuc goc : tatCa) {
            if (goc.getDanhMucCha() != null) continue;   // chi lay goc lam moc, con se duoc gom ben duoi

            boolean gocKhopTen = !coTuKhoa || boDau(goc.getTenDanhMuc()).contains(tk);
            boolean gocKhop = gocKhopTen && (!coTrangThai || goc.getTrangThai().equals(trangThai));

            List<DanhMuc> conHienThi = new ArrayList<DanhMuc>();
            for (DanhMuc con : tatCa) {
                if (con.getDanhMucCha() == null || !con.getDanhMucCha().getMaDanhMuc().equals(goc.getMaDanhMuc())) continue;
                boolean conKhopTrangThai = !coTrangThai || con.getTrangThai().equals(trangThai);
                boolean conKhopTen = !coTuKhoa || boDau(con.getTenDanhMuc()).contains(tk);
                // note code nhu nay nhe ban: cha khop ten thi lay het con (theo trang thai); con tu khop ten thi cung lay
                if (conKhopTrangThai && (conKhopTen || (coTuKhoa && gocKhopTen))) conHienThi.add(con);
            }

            if (gocKhop || !conHienThi.isEmpty()) {
                ketQua.add(goc);               // cha truoc
                ketQua.addAll(conHienThi);     // con ngay duoi cha
            }
        }

        // phan trang thu cong tren danh sach da xep cay
        int tong = ketQua.size();
        int tu = Math.min((Math.max(trang, 1) - 1) * kichThuoc, tong);
        int den = Math.min(tu + kichThuoc, tong);
        return new PhanTrang<DanhMuc>(new ArrayList<DanhMuc>(ketQua.subList(tu, den)), Math.max(trang, 1), kichThuoc, tong);
    }

    /** Bo dau tieng Viet + chu thuong de so sanh tu khoa (Vợt -> vot, Đen -> den). */
    private static String boDau(String s) {
        if (s == null) return "";
        String t = Normalizer.normalize(s.trim().toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return t.replace('đ', 'd');
    }

    // ---------------- DU LIEU CHO MODULE KHAC ----------------

    // note code nhu nay nhe ban: tra ve cay (goc -> con) chi gom danh muc HOAT_DONG, dung cho menu / bo loc storefront
    public List<DanhMucNodeDTO> layCayDanhMuc() {
        List<DanhMucNodeDTO> cay = new ArrayList<DanhMucNodeDTO>();
        for (DanhMuc goc : repo.layDanhMucGoc()) {
            DanhMucNodeDTO nut = new DanhMucNodeDTO(goc.getMaDanhMuc(), goc.getTenDanhMuc());
            for (DanhMuc con : repo.layDanhMucCon(goc.getMaDanhMuc())) {
                nut.getCon().add(new DanhMucNodeDTO(con.getMaDanhMuc(), con.getTenDanhMuc()));
            }
            cay.add(nut);
        }
        return cay;
    }

    /** Dropdown chon danh muc cho form san pham (M3). */
    public List<DanhMuc> layDanhMucDangHoatDong() {
        return repo.layDangHoatDong();
    }

    /** Dropdown "danh muc cha" trong form: chi cho chon danh muc GOC, bo chinh no ra. */
    public List<DanhMuc> layDanhMucChaCoTheChon(Long idDangSua) {
        List<DanhMuc> ds = new ArrayList<DanhMuc>();
        for (DanhMuc goc : repo.layDanhMucGoc()) {
            if (!goc.getMaDanhMuc().equals(idDangSua)) ds.add(goc);
        }
        return ds;
    }

    public long demSanPham(Long maDanhMuc) {
        return repo.demSanPham(maDanhMuc);
    }

    // ---------------- THEM / SUA ----------------

    /**
     * Them moi (id = null) hoac sua (id != null). Loi nghiep vu thi nem NghiepVuException kem thong bao tieng Viet.
     * Tra ve danh muc da luu.
     */
    public DanhMuc luu(Long id, String ten, Long maCha, String moTa) {
        ten = ten == null ? "" : ten.trim();
        moTa = moTa == null ? "" : moTa.trim();

        // ---- 1. kiem tra ten / mo ta (theo do dai cot trong SQL) ----
        if (ten.isEmpty()) throw new NghiepVuException("Tên danh mục không được để trống");
        if (ten.length() > 100) throw new NghiepVuException("Tên danh mục tối đa 100 ký tự");
        if (moTa.length() > 500) throw new NghiepVuException("Mô tả tối đa 500 ký tự");

        DanhMuc dm = new DanhMuc();
        if (id != null) {
            dm = repo.timTheoId(id);
            if (dm == null) throw new NghiepVuException("Không tìm thấy danh mục");
        }

        // ---- 2. kiem tra danh muc cha ----
        DanhMuc cha = null;
        if (maCha != null) {
            cha = repo.timTheoId(maCha);
            if (cha == null) throw new NghiepVuException("Danh mục cha không tồn tại");
            kiemTraCha(id, cha);
        }

        // ---- 3. khong trung (cha, ten) ----
        if (repo.daTonTai(maCha, ten, id)) {
            throw new NghiepVuException(cha == null ? "Đã có danh mục gốc trùng tên này" : "Danh mục cha \"" + cha.getTenDanhMuc() + "\" đã có danh mục con trùng tên");
        }

        dm.setTenDanhMuc(ten);
        dm.setMoTa(moTa.isEmpty() ? null : moTa);
        dm.setDanhMucCha(cha);
        if (id == null) {
            dm.setTrangThai("HOAT_DONG");
            repo.luu(dm);
        } else {
            repo.capNhat(dm);
        }
        return dm;
    }

    // note code nhu nay nhe ban: cac luat chan khi chon cha. id = danh muc dang sua (null khi them moi)
    private void kiemTraCha(Long id, DanhMuc cha) {
        // luat 1: khong duoc chon chinh no lam cha
        if (id != null && id.equals(cha.getMaDanhMuc())) {
            throw new NghiepVuException("Danh mục không thể là cha của chính nó");
        }
        // luat 2: chan vong lap - di nguoc len theo chuoi cha, gap lai chinh no la vong lap (vd A -> B -> A)
        if (id != null) {
            DanhMuc dangXet = cha;
            while (dangXet != null) {
                if (id.equals(dangXet.getMaDanhMuc())) throw new NghiepVuException("Chọn như vậy sẽ tạo vòng lặp cha – con");
                dangXet = dangXet.getDanhMucCha();
            }
        }
        // luat 3: cay chi 2 cap -> cha phai la danh muc goc (khong co cha)
        if (cha.getDanhMucCha() != null) {
            throw new NghiepVuException("Chỉ được chọn danh mục gốc làm cha (cây chỉ có 2 cấp)");
        }
        // luat 4: danh muc da co con thi khong the tro thanh con cua danh muc khac (se thanh 3 cap)
        if (id != null && repo.demDanhMucCon(id, null) > 0) {
            throw new NghiepVuException("Danh mục này đang có danh mục con nên không thể làm con của danh mục khác");
        }
        // luat 5: khong gan vao cha dang NGUNG
        if (!"HOAT_DONG".equals(cha.getTrangThai())) {
            throw new NghiepVuException("Danh mục cha đang ngừng hoạt động");
        }
    }

    // ---------------- NGUNG / KICH HOAT ----------------

    // note code nhu nay nhe ban: khong xoa cung (SanPham dang tro toi danh muc -> loi khoa ngoai), chi doi HOAT_DONG <-> NGUNG
    public void doiTrangThai(Long id) {
        DanhMuc dm = repo.timTheoId(id);
        if (dm == null) throw new NghiepVuException("Không tìm thấy danh mục");

        if ("HOAT_DONG".equals(dm.getTrangThai())) {
            // ngung cha: phai ngung het con truoc, tranh con "mo coi" van hien tren web
            if (repo.demDanhMucCon(id, "HOAT_DONG") > 0) {
                throw new NghiepVuException("Còn danh mục con đang hoạt động, hãy ngừng danh mục con trước");
            }
            dm.setTrangThai("NGUNG");
        } else {
            // kich hoat lai con: cha cua no cung phai dang hoat dong
            if (dm.getDanhMucCha() != null && !"HOAT_DONG".equals(dm.getDanhMucCha().getTrangThai())) {
                throw new NghiepVuException("Danh mục cha đang ngừng, hãy kích hoạt danh mục cha trước");
            }
            dm.setTrangThai("HOAT_DONG");
        }
        repo.capNhat(dm);
    }

    // ---------------- XOA ----------------

    /**
     * XOA CUNG danh muc (chuc nang "Delete" cua CRUD).
     * note code nhu nay nhe ban: chi cho xoa khi danh muc "trong" - khong co danh muc con va khong co san pham.
     * Neu dang duoc dung thi bao loi va goi y dung nut "Ngung" (doiTrangThai) de an di thay vi xoa.
     */
    public void xoa(Long id) {
        DanhMuc dm = repo.timTheoId(id);
        if (dm == null) throw new NghiepVuException("Không tìm thấy danh mục");

        long soCon = repo.demDanhMucCon(id, null);          // null = dem moi trang thai (ca danh muc con dang ngung)
        if (soCon > 0) throw new NghiepVuException("Danh mục \"" + dm.getTenDanhMuc() + "\" đang có " + soCon + " danh mục con, hãy xóa hoặc chuyển danh mục con trước");

        long soSanPham = repo.demSanPham(id);
        if (soSanPham > 0) throw new NghiepVuException("Danh mục \"" + dm.getTenDanhMuc() + "\" đang có " + soSanPham + " sản phẩm nên không thể xóa. Hãy dùng nút \"Ngừng\" để ẩn danh mục");

        repo.xoa(id);
    }
}

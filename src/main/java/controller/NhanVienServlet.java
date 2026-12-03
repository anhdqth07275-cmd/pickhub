package controller;

import dto.BoLoc;
import dto.TaiKhoanDangNhap;
import entity.NhanVien;
import exception.NghiepVuException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import repository.NhanVienRepository;
import util.MatKhauUtil;
import util.PhanQuyenUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

/** Quan ly nhan vien trong Admin. */
@WebServlet("/wp-admin/nhan-vien")
public class NhanVienServlet extends BaseServlet {
    private final NhanVienRepository repo = new NhanVienRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TaiKhoanDangNhap toi = taiKhoan(req);
        String action = docChuoi(req, "hanhDong");

        if ("them".equals(action)) {
            // note code nhu nay nhe ban: man hinh them nhan vien; quan ly chi duoc tao NHAN_VIEN nen form se khoa san o vai tro
            req.setAttribute("laQuanTri", "QUAN_TRI".equals(toi.getVaiTro()));
            hienThi(req, resp, "nhan-vien-them", "nhan-vien", "Thêm nhân viên");
            return;
        }

        if ("sua".equals(action)) {
            Long id = docLong(req, "id");
            NhanVien nv = repo.timTheoId(id);
            if (nv == null) {
                chuyenHuongLoi(req, resp, "/wp-admin/nhan-vien", "Không tìm thấy nhân viên");
                return;
            }
            if (nv.getMaNhanVien().equals(toi.getId())
                    || !PhanQuyenUtil.duocQuanLyNhanVien(toi.getVaiTro(), nv.getVaiTro())) {
                chuyenHuongLoi(req, resp, "/wp-admin/nhan-vien", "Bạn không có quyền chỉnh sửa tài khoản này");
                return;
            }
            req.setAttribute("nhanVien", nv);
            req.setAttribute("laQuanTri", "QUAN_TRI".equals(toi.getVaiTro()));
            hienThi(req, resp, "nhan-vien-form", "nhan-vien", "Chỉnh sửa nhân viên");
            return;
        }

        BoLoc loc = new BoLoc().cotTim("hoTen,thuDienTu,soDienThoai")
                .tuKhoa(docChuoi(req, "tuKhoa"))
                .cotTrangThai("trangThai").trangThai(docChuoi(req, "trangThai"))
                .sapXep("x.maNhanVien asc").trang(docSo(req, "trang", 1)).kichThuoc(10);

        // Quan ly chi duoc xem tai khoan NHAN_VIEN; quan tri duoc xem tat ca.
        if (!"QUAN_TRI".equals(toi.getVaiTro())) {
            loc.dieuKienThem("x.vaiTro = 'NHAN_VIEN'");
        }
        req.setAttribute("pt", repo.timKiem(loc));
        req.setAttribute("duongDan", "/wp-admin/nhan-vien");
        hienThi(req, resp, "nhan-vien", "nhan-vien", "Quản lý nhân viên");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        TaiKhoanDangNhap toi = taiKhoan(req);
        String action = docChuoi(req, "hanhDong");
        String listUrl = "/wp-admin/nhan-vien";

        if ("them".equals(action)) {
            themNhanVien(req, resp, toi, listUrl);
            return;
        }

        try {
            Long id = docLong(req, "id");
            NhanVien nv = repo.timTheoId(id);
            if (nv == null) throw new NghiepVuException("Không tìm thấy nhân viên");

            if (nv.getMaNhanVien().equals(toi.getId())) {
                throw new NghiepVuException("Bạn không thể tự khóa hoặc thay đổi quyền, mật khẩu của chính mình tại đây");
            }
            if (!PhanQuyenUtil.duocQuanLyNhanVien(toi.getVaiTro(), nv.getVaiTro())) {
                throw new NghiepVuException("Bạn không có quyền thao tác với tài khoản này");
            }

            if ("khoa".equals(action)) {
                String lyDo = docChuoi(req, "lyDo");
                if (lyDo.isEmpty()) throw new NghiepVuException("Vui lòng nhập lý do khóa");
                nv.setTrangThai("KHOA");
                nv.setLyDoKhoa(lyDo.length() > 255 ? lyDo.substring(0, 255) : lyDo);
                nv.setNgayKhoa(LocalDateTime.now());
            } else if ("mo-khoa".equals(action)) {
                nv.setTrangThai("HOAT_DONG");
                nv.setSoLanDangNhapSai(0);
                nv.setLyDoKhoa(null);
                nv.setNgayKhoa(null);
            } else if ("cap-nhat".equals(action)) {
                capNhatThongTin(req, nv, toi);
            } else if ("dat-lai-mat-khau".equals(action)) {
                if (!"QUAN_TRI".equals(toi.getVaiTro())) {
                    throw new NghiepVuException("Chỉ quản trị viên được đặt lại mật khẩu nhân viên");
                }
                String mk = req.getParameter("matKhauMoi");
                String xacNhan = req.getParameter("xacNhanMatKhau");
                kiemTraMatKhau(mk);
                if (xacNhan == null || !mk.equals(xacNhan)) {
                    throw new NghiepVuException("Mật khẩu xác nhận không khớp");
                }
                nv.setMatKhauMaHoa(MatKhauUtil.bam(mk));
                nv.setSoLanDangNhapSai(0);
            } else {
                throw new NghiepVuException("Hành động không hợp lệ");
            }

            repo.capNhat(nv);
            if ("cap-nhat".equals(action) || "dat-lai-mat-khau".equals(action)) {
                chuyenHuong(req, resp, listUrl + "?hanhDong=sua&id=" + id,
                        "Đã cập nhật thông tin nhân viên " + nv.getHoTen());
            } else {
                chuyenHuong(req, resp, listUrl, "Đã cập nhật tài khoản " + nv.getHoTen());
            }
        } catch (NghiepVuException e) {
            chuyenHuongLoi(req, resp, listUrl, e.getMessage());
        } catch (Exception e) {
            chuyenHuongLoi(req, resp, listUrl, "Dữ liệu không hợp lệ hoặc email/số điện thoại đã tồn tại");
        }
    }

    /**
     * Them nhan vien moi (POST hanhDong=them).
     * - QUAN_TRI: chon NHAN_VIEN hoac QUAN_LY. QUAN_LY: chi tao duoc NHAN_VIEN.
     * - Khong tao QUAN_TRI qua man hinh nay. Mat khau do nguoi tao nhap, luu dang BCrypt.
     * - Loi: hien lai form va giu nguyen du lieu da nhap (khong redirect).
     */
    private void themNhanVien(HttpServletRequest req, HttpServletResponse resp, TaiKhoanDangNhap toi, String listUrl)
            throws ServletException, IOException {
        try {
            NhanVien nv = new NhanVien();
            ganThongTinCaNhan(req, nv, null);

            String role = "QUAN_TRI".equals(toi.getVaiTro()) ? docChuoi(req, "vaiTro") : "NHAN_VIEN";
            kiemTraVaiTro(role);
            if (!PhanQuyenUtil.duocQuanLyNhanVien(toi.getVaiTro(), role)) {
                throw new NghiepVuException("Bạn không có quyền tạo tài khoản với vai trò này");
            }
            nv.setVaiTro(role);

            String mk = req.getParameter("matKhauMoi");
            String xacNhan = req.getParameter("xacNhanMatKhau");
            kiemTraMatKhau(mk);
            if (xacNhan == null || !mk.equals(xacNhan)) {
                throw new NghiepVuException("Mật khẩu xác nhận không khớp");
            }
            nv.setMatKhauMaHoa(MatKhauUtil.bam(mk));

            // Tai khoan do quan tri / quan ly tao nen coi nhu da xac thuc, dang nhap duoc ngay
            nv.setTrangThai("HOAT_DONG");
            nv.setNgayXacThucThuDienTu(LocalDateTime.now());
            nv.setSoLanDangNhapSai(0);
            nv.setMaNguoiTao(toi.getId());

            repo.luu(nv);
            chuyenHuong(req, resp, listUrl, "Đã thêm nhân viên " + nv.getHoTen());
        } catch (NghiepVuException e) {
            hienFormThemLoi(req, resp, toi, e.getMessage());
        } catch (Exception e) {
            hienFormThemLoi(req, resp, toi, "Dữ liệu không hợp lệ hoặc email/số điện thoại đã tồn tại");
        }
    }

    private void hienFormThemLoi(HttpServletRequest req, HttpServletResponse resp, TaiKhoanDangNhap toi, String loi)
            throws ServletException, IOException {
        req.setAttribute("flashLoai", "loi");
        req.setAttribute("flashNoiDung", loi);
        req.setAttribute("laQuanTri", "QUAN_TRI".equals(toi.getVaiTro()));
        hienThi(req, resp, "nhan-vien-them", "nhan-vien", "Thêm nhân viên");
    }

    /** Doc + kiem tra ho ten, email, SDT, ngay sinh roi gan vao nv. idLoaiTru = id dang sua (them moi thi null). */
    private void ganThongTinCaNhan(HttpServletRequest req, NhanVien nv, Long idLoaiTru) {
        String hoTen = docChuoi(req, "hoTen");
        if (hoTen.length() < 2 || hoTen.length() > 100) {
            throw new NghiepVuException("Họ tên phải từ 2 đến 100 ký tự");
        }

        String email = docChuoi(req, "email").toLowerCase(Locale.ROOT);
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new NghiepVuException("Email không hợp lệ");
        }
        String sdt = docChuoi(req, "soDienThoai");
        if (!sdt.matches("^[0-9]{9,15}$")) throw new NghiepVuException("Số điện thoại không hợp lệ");

        if (repo.daTonTai("thuDienTu", email, idLoaiTru)) {
            throw new NghiepVuException("Email đã được sử dụng");
        }
        if (repo.daTonTai("soDienThoai", sdt, idLoaiTru)) {
            throw new NghiepVuException("Số điện thoại đã được sử dụng");
        }

        LocalDate ngaySinh = null;
        String ns = docChuoi(req, "ngaySinh");
        if (!ns.isEmpty()) {
            try {
                ngaySinh = LocalDate.parse(ns);
            } catch (java.time.format.DateTimeParseException e) {
                throw new NghiepVuException("Ngày sinh không hợp lệ");
            }
            if (ngaySinh.isAfter(LocalDate.now())) throw new NghiepVuException("Ngày sinh không được ở tương lai");
        }

        nv.setHoTen(hoTen);
        nv.setThuDienTu(email);
        nv.setSoDienThoai(sdt);
        nv.setNgaySinh(ngaySinh);
    }

    private void capNhatThongTin(HttpServletRequest req, NhanVien nv, TaiKhoanDangNhap toi) {
        ganThongTinCaNhan(req, nv, nv.getMaNhanVien());

        if ("QUAN_TRI".equals(toi.getVaiTro())) {
            // Tai khoan QUAN_TRI khac: giu nguyen vai tro (form khong cho doi), khong the ha quyen o day.
            if (!"QUAN_TRI".equals(nv.getVaiTro())) {
                String role = docChuoi(req, "vaiTro");
                kiemTraVaiTro(role);
                nv.setVaiTro(role);
            }
        } else if (!"NHAN_VIEN".equals(nv.getVaiTro())) {
            throw new NghiepVuException("Quản lý chỉ được chỉnh sửa thông tin nhân viên");
        }
    }

    /** Chi cho gan NHAN_VIEN hoac QUAN_LY; khong cap them quyen QUAN_TRI qua man hinh nay. */
    private void kiemTraVaiTro(String role) {
        if (!"NHAN_VIEN".equals(role) && !"QUAN_LY".equals(role)) {
            throw new NghiepVuException("Vai trò không hợp lệ (không thể cấp quyền quản trị viên tại đây)");
        }
    }

    private void kiemTraMatKhau(String mk) {
        if (mk == null || mk.length() < 8 || !mk.matches(".*[A-Za-z].*") || !mk.matches(".*[0-9].*")) {
            throw new NghiepVuException("Mật khẩu phải có ít nhất 8 ký tự, gồm chữ và số");
        }
    }
}

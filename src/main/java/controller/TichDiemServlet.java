package controller;

import com.pickhub.service.IThanhVienService;
import com.pickhub.service.impl.ThanhVienServiceImpl;
import com.pickhub.util.NghiepVuException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Admin -> Giam gia, khuyen mai -> Tich diem thanh vien (QUAN_LY, QUAN_TRI). */
@WebServlet("/wp-admin/tich-diem")
public class TichDiemServlet extends BaseServlet {

    private final IThanhVienService thanhVienService = new ThanhVienServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("cauHinh", thanhVienService.layCauHinhHang());
        req.setAttribute("quyTac", thanhVienService.layQuyTacDiem());
        hienThi(req, resp, "tich-diem/cai-dat", "tich-diem", "Tích điểm thành viên");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, String> thamSo = new HashMap<String, String>();
        for (String ten : req.getParameterMap().keySet()) {
            thamSo.put(ten, req.getParameter(ten));
        }
        try {
            thanhVienService.luuCauHinh(thamSo);
            chuyenHuong(req, resp, "/wp-admin/tich-diem", "Đã lưu cấu hình tích điểm");
        } catch (NghiepVuException loi) {
            chuyenHuongLoi(req, resp, "/wp-admin/tich-diem", loi.getMessage());
        }
    }
}

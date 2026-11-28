package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.ThongBaoService;

import java.io.IOException;
import java.util.Map;

/**
 * API JSON thong bao. Dat duoi /wp-admin/* de WpAdminFilter bat dang nhap (KHONG dung /api/admin/* neu filter khong phu duong dan do).
 *   GET  /wp-admin/thong-bao/danh-sach?gioiHan=15   -> {unreadCount, items[]}
 *   POST /wp-admin/thong-bao/doc-tat-ca             -> danh dau tat ca da doc
 *   POST /wp-admin/thong-bao/doc?id=123             -> danh dau 1 thong bao da doc
 */
@WebServlet(urlPatterns = "/wp-admin/thong-bao/*")
public class ThongBaoServlet extends HttpServlet {

    private final ThongBaoService service = new ThongBaoService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String p = req.getPathInfo();
        if (p == null || p.equals("/") || p.equals("/danh-sach")) tra(resp, 200, layDuLieu(req));
        else resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // chan form gia mao tu trang khac (CSRF co ban): fetch cua minh luon gui header nay
        if (req.getHeader("X-Requested-With") == null) { resp.sendError(HttpServletResponse.SC_FORBIDDEN); return; }
        String p = req.getPathInfo();
        try {
            if ("/doc-tat-ca".equals(p)) service.danhDauTatCaDaDoc();
            else if ("/doc".equals(p)) service.danhDauDaDoc(Long.parseLong(req.getParameter("id")));
            else { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        tra(resp, 200, layDuLieu(req));
    }

    private Map<String, Object> layDuLieu(HttpServletRequest req) {
        int gioiHan = 15;
        try { gioiHan = Math.max(1, Math.min(30, Integer.parseInt(req.getParameter("gioiHan")))); } catch (NumberFormatException ignore) { }
        return service.laySnapshot(gioiHan);
    }

    private void tra(HttpServletResponse resp, int ma, Object data) throws IOException {
        resp.setStatus(ma);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        mapper.writeValue(resp.getWriter(), data);
    }
}

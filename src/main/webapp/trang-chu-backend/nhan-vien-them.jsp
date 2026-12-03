<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>

<div class="card nv-card">
    <div class="nv-head">
        <div>
            <h2 class="nv-title">Thêm nhân viên</h2>
            <p class="nv-sub">Tạo tài khoản mới và cấp quyền truy cập cho nhân viên.</p>
        </div>
        <a class="btn line nv-back" href="${ctx}/wp-admin/nhan-vien">Quay lại</a>
    </div>

    <form method="post" action="${ctx}/wp-admin/nhan-vien" class="nv-form" autocomplete="off"
          onsubmit="return this.matKhauMoi.value === this.xacNhanMatKhau.value
              ? true : (alert('Mật khẩu xác nhận không khớp.'), false)">
        <input type="hidden" name="hanhDong" value="them">

        <div class="nv-grid">
            <label class="nv-field nv-full">
                <span class="nv-label">Họ và tên</span>
                <input type="text" name="hoTen" maxlength="100" minlength="2" required
                       placeholder="Nguyễn Văn A" value="<c:out value='${param.hoTen}'/>">
            </label>
            <label class="nv-field nv-full">
                <span class="nv-label">Email</span>
                <input type="email" name="email" maxlength="255" required
                       placeholder="ten@pickhub.vn" value="<c:out value='${param.email}'/>">
            </label>
            <label class="nv-field">
                <span class="nv-label">Số điện thoại</span>
                <input type="tel" name="soDienThoai" maxlength="15" pattern="[0-9]{9,15}" required
                       placeholder="0901234567" value="<c:out value='${param.soDienThoai}'/>">
            </label>
            <label class="nv-field">
                <span class="nv-label">Ngày sinh</span>
                <input type="date" name="ngaySinh" value="<c:out value='${param.ngaySinh}'/>">
            </label>

            <c:choose>
                <c:when test="${laQuanTri}">
                    <label class="nv-field nv-full">
                        <span class="nv-label">Quyền nhân viên</span>
                        <select name="vaiTro" required>
                            <option value="NHAN_VIEN" ${param.vaiTro != 'QUAN_LY' ? 'selected' : ''}>Nhân viên</option>
                            <option value="QUAN_LY" ${param.vaiTro == 'QUAN_LY' ? 'selected' : ''}>Quản lý</option>
                        </select>
                    </label>
                </c:when>
                <c:otherwise>
                    <label class="nv-field nv-full">
                        <span class="nv-label">Quyền nhân viên</span>
                        <input type="text" value="Nhân viên" readonly tabindex="-1">
                        <span class="nv-hint">Quản lý chỉ được tạo tài khoản nhân viên.</span>
                    </label>
                </c:otherwise>
            </c:choose>

            <label class="nv-field">
                <span class="nv-label">Mật khẩu</span>
                <input type="password" name="matKhauMoi" minlength="8" autocomplete="new-password" required>
            </label>
            <label class="nv-field">
                <span class="nv-label">Xác nhận mật khẩu</span>
                <input type="password" name="xacNhanMatKhau" minlength="8" autocomplete="new-password" required>
            </label>
            <span class="nv-hint nv-full">Mật khẩu tối thiểu 8 ký tự, gồm cả chữ và số. Nhân viên đăng nhập được ngay sau khi tạo.</span>
        </div>

        <div class="nv-actions">
            <button class="btn lime" type="submit">Thêm nhân viên</button>
            <a class="btn line" href="${ctx}/wp-admin/nhan-vien">Hủy</a>
        </div>
    </form>
</div>

<%@ include file="/trang-chu-backend/layout/footer.jspf" %>

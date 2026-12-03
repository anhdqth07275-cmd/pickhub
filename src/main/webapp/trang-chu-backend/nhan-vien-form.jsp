<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/trang-chu-backend/layout/header.jspf" %>

<div class="card nv-card">
    <div class="nv-head">
        <div>
            <h2 class="nv-title">Thông tin nhân viên</h2>
            <p class="nv-sub">Cập nhật thông tin cá nhân và quyền truy cập.</p>
        </div>
        <a class="btn line nv-back" href="${ctx}/wp-admin/nhan-vien">Quay lại</a>
    </div>

    <form method="post" action="${ctx}/wp-admin/nhan-vien" class="nv-form">
        <input type="hidden" name="hanhDong" value="cap-nhat">
        <input type="hidden" name="id" value="${nhanVien.maNhanVien}">

        <div class="nv-grid">
            <label class="nv-field nv-full">
                <span class="nv-label">Họ và tên</span>
                <input type="text" name="hoTen" maxlength="100" minlength="2" required
                       value="<c:out value='${nhanVien.hoTen}'/>">
            </label>
            <label class="nv-field nv-full">
                <span class="nv-label">Email</span>
                <input type="email" name="email" maxlength="255" required
                       value="<c:out value='${nhanVien.thuDienTu}'/>">
            </label>
            <label class="nv-field">
                <span class="nv-label">Số điện thoại</span>
                <input type="tel" name="soDienThoai" maxlength="15" pattern="[0-9]{9,15}" required
                       value="<c:out value='${nhanVien.soDienThoai}'/>">
            </label>
            <label class="nv-field">
                <span class="nv-label">Ngày sinh</span>
                <input type="date" name="ngaySinh" value="${nhanVien.ngaySinh}">
            </label>

            <c:choose>
                <%-- Chi quan tri duoc doi quyen, va chi duoc chon NHAN_VIEN / QUAN_LY (khong cap them QUAN_TRI) --%>
                <c:when test="${laQuanTri and nhanVien.vaiTro != 'QUAN_TRI'}">
                    <label class="nv-field nv-full">
                        <span class="nv-label">Quyền nhân viên</span>
                        <select name="vaiTro" required>
                            <option value="NHAN_VIEN" ${nhanVien.vaiTro == 'NHAN_VIEN' ? 'selected' : ''}>Nhân viên</option>
                            <option value="QUAN_LY" ${nhanVien.vaiTro == 'QUAN_LY' ? 'selected' : ''}>Quản lý</option>
                        </select>
                    </label>
                </c:when>
                <c:otherwise>
                    <label class="nv-field nv-full">
                        <span class="nv-label">Quyền hiện tại</span>
                        <input type="text" value="${ph:nhan(nhanVien.vaiTro)}" readonly tabindex="-1">
                    </label>
                </c:otherwise>
            </c:choose>
        </div>

        <div class="nv-actions">
            <button class="btn lime" type="submit">Lưu thay đổi</button>
            <a class="btn line" href="${ctx}/wp-admin/nhan-vien">Hủy</a>
        </div>
    </form>
</div>

<c:if test="${laQuanTri}">
    <div class="card nv-card nv-card-pass">
        <h2 class="nv-title">Đặt lại mật khẩu</h2>
        <p class="nv-sub">Đặt mật khẩu mới không làm thay đổi thông tin cá nhân hoặc quyền của nhân viên.</p>
        <form method="post" action="${ctx}/wp-admin/nhan-vien" class="nv-form"
              onsubmit="return this.matKhauMoi.value === this.xacNhanMatKhau.value && this.matKhauMoi.value.length >= 8
                  ? true : (alert('Mật khẩu phải khớp nhau và có ít nhất 8 ký tự.'), false)">
            <input type="hidden" name="hanhDong" value="dat-lai-mat-khau">
            <input type="hidden" name="id" value="${nhanVien.maNhanVien}">
            <div class="nv-grid">
                <label class="nv-field">
                    <span class="nv-label">Mật khẩu mới</span>
                    <input type="password" name="matKhauMoi" minlength="8" autocomplete="new-password" required>
                </label>
                <label class="nv-field">
                    <span class="nv-label">Xác nhận mật khẩu mới</span>
                    <input type="password" name="xacNhanMatKhau" minlength="8" autocomplete="new-password" required>
                </label>
            </div>
            <div class="nv-actions">
                <button class="btn danger" type="submit">Đặt lại mật khẩu</button>
            </div>
        </form>
    </div>
</c:if>

<%@ include file="/trang-chu-backend/layout/footer.jspf" %>

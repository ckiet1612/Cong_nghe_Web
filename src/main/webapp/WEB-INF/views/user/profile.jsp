<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Tài khoản của tôi"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<div class="page-head">
    <div class="container">
        <div class="breadcrumb"><a href="${ctx}/home">Trang chủ</a> / Tài khoản</div>
        <h1>Tài khoản của tôi</h1>
    </div>
</div>
<div class="container">
    <div class="toolbar">
        <span class="result-count">Quản lý thông tin cá nhân và mật khẩu của bạn</span>
        <a href="${ctx}/user/orders" class="btn btn-sm">Đơn hàng của tôi</a>
    </div>
    <div class="form-row" style="align-items: start;">
        <div class="card">
            <h3>Thông tin cá nhân</h3>
            <form method="post" action="${ctx}/user/profile">
                <input type="hidden" name="action" value="info">
                <div class="form-row">
                    <div class="form-group">
                        <label>Tên đăng nhập</label>
                        <input type="text" value="${fn:escapeXml(user.username)}" readonly>
                    </div>
                    <div class="form-group">
                        <label>Vai trò</label>
                        <input type="text" value="${user.role == 'admin' ? 'Quản trị viên' : 'Khách hàng'}" readonly>
                    </div>
                </div>
                <div class="form-group">
                    <label for="fullName">Họ tên</label>
                    <input type="text" id="fullName" name="fullName" value="${fn:escapeXml(user.fullName)}" required>
                </div>
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="${fn:escapeXml(user.email)}">
                </div>
                <div class="form-group">
                    <label for="phone">Số điện thoại</label>
                    <input type="text" id="phone" name="phone" value="${fn:escapeXml(user.phone)}">
                </div>
                <div class="form-group">
                    <label for="address">Địa chỉ</label>
                    <input type="text" id="address" name="address" value="${fn:escapeXml(user.address)}">
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn btn-dark">Lưu thay đổi</button>
                </div>
            </form>
        </div>
        <div class="card" style="margin-top: 0;">
            <h3>Đổi mật khẩu</h3>
            <form method="post" action="${ctx}/user/profile">
                <input type="hidden" name="action" value="password">
                <div class="form-group">
                    <label for="currentPassword">Mật khẩu hiện tại</label>
                    <input type="password" id="currentPassword" name="currentPassword" required>
                </div>
                <div class="form-group">
                    <label for="newPassword">Mật khẩu mới (tối thiểu 6 ký tự)</label>
                    <input type="password" id="newPassword" name="newPassword" minlength="6" required>
                </div>
                <div class="form-group">
                    <label for="confirmPassword">Xác nhận mật khẩu mới</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" minlength="6" required>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn btn-dark">Đổi mật khẩu</button>
                </div>
            </form>
        </div>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

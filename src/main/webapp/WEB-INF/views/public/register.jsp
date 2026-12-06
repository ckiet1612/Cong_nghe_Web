<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Đăng ký"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>

<div class="container">
    <div class="form-box wide">
        <h1>Đăng ký tài khoản</h1>
        <p class="form-sub">Tạo tài khoản để mua sắm và theo dõi đơn hàng</p>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <form method="post" action="${ctx}/register">
            <div class="form-row">
                <div class="form-group">
                    <label for="username">Tên đăng nhập *</label>
                    <input type="text" id="username" name="username" value="${fn:escapeXml(username)}" maxlength="50" required>
                </div>
                <div class="form-group">
                    <label for="fullName">Họ và tên *</label>
                    <input type="text" id="fullName" name="fullName" value="${fn:escapeXml(fullName)}" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label for="password">Mật khẩu * (tối thiểu 6 ký tự)</label>
                    <input type="password" id="password" name="password" required>
                </div>
                <div class="form-group">
                    <label for="confirm">Nhập lại mật khẩu *</label>
                    <input type="password" id="confirm" name="confirm" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="${fn:escapeXml(email)}">
                </div>
                <div class="form-group">
                    <label for="phone">Số điện thoại</label>
                    <input type="text" id="phone" name="phone" value="${fn:escapeXml(phone)}">
                </div>
            </div>
            <div class="form-group">
                <label for="address">Địa chỉ</label>
                <input type="text" id="address" name="address" value="${fn:escapeXml(address)}">
            </div>
            <button type="submit" class="btn btn-dark btn-block">Đăng ký</button>
        </form>
        <div class="form-footer">Đã có tài khoản? <a href="${ctx}/login">Đăng nhập</a></div>
    </div>
</div>

<%@include file="/WEB-INF/views/common/footer.jsp"%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Đăng nhập"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>

<div class="container">
    <div class="form-box">
        <h1>Đăng nhập</h1>
        <p class="form-sub">Chào mừng bạn quay trở lại Mộc Leather</p>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <form method="post" action="${ctx}/login">
            <div class="form-group">
                <label for="username">Tên đăng nhập</label>
                <input type="text" id="username" name="username" value="${fn:escapeXml(username)}" required autofocus>
            </div>
            <div class="form-group">
                <label for="password">Mật khẩu</label>
                <input type="password" id="password" name="password" required>
            </div>
            <label class="checkbox-row"><input type="checkbox" name="remember" value="1"> Ghi nhớ đăng nhập</label>
            <button type="submit" class="btn btn-dark btn-block">Đăng nhập</button>
        </form>
        <div class="form-footer">Chưa có tài khoản? <a href="${ctx}/register">Đăng ký ngay</a></div>
        <div class="demo-accounts">
            <strong>Tài khoản demo</strong><br>
            admin / admin123 (Quản trị)<br>
            user / user123 (Khách hàng)
        </div>
    </div>
</div>

<%@include file="/WEB-INF/views/common/footer.jsp"%>

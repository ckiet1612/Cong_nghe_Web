<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Quản lý người dùng"/>
<c:set var="activeMenu" value="users"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Người dùng</div><h1>Quản lý người dùng</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <form method="get" action="${ctx}/admin/users" class="filter-bar">
        <div class="form-group">
            <label for="q">Tìm kiếm</label>
            <input type="text" id="q" name="q" value="${fn:escapeXml(q)}" placeholder="Tên đăng nhập, họ tên, email...">
        </div>
        <div class="form-group">
            <label for="role">Vai trò</label>
            <select id="role" name="role">
                <option value="">Tất cả</option>
                <option value="user" ${role == 'user' ? 'selected' : ''}>user</option>
                <option value="admin" ${role == 'admin' ? 'selected' : ''}>admin</option>
            </select>
        </div>
        <button type="submit" class="btn btn-dark">Lọc</button>
    </form>
    <div class="toolbar"><span class="result-count">${users.size()} người dùng</span></div>
    <div class="table-wrap">
        <table class="table">
            <thead>
                <tr><th>ID</th><th>Tên đăng nhập</th><th>Họ tên</th><th>Email</th><th>SĐT</th><th>Vai trò</th><th>Ngày tạo</th><th>Thao tác</th></tr>
            </thead>
            <tbody>
                <c:forEach var="u" items="${users}">
                    <tr>
                        <td>${u.id}</td>
                        <td>${fn:escapeXml(u.username)}</td>
                        <td>${fn:escapeXml(u.fullName)}</td>
                        <td>${fn:escapeXml(u.email)}</td>
                        <td>${fn:escapeXml(u.phone)}</td>
                        <td><span class="badge ${u.role == 'admin' ? 'badge-admin' : ''}">${u.role}</span></td>
                        <td><fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${u.id == sessionScope.account.id}">(Bạn)</c:when>
                                <c:otherwise>
                                    <div class="table-actions">
                                        <form method="post" action="${ctx}/admin/users">
                                            <input type="hidden" name="action" value="role">
                                            <input type="hidden" name="id" value="${u.id}">
                                            <select name="role">
                                                <option value="user" ${u.role == 'user' ? 'selected' : ''}>user</option>
                                                <option value="admin" ${u.role == 'admin' ? 'selected' : ''}>admin</option>
                                            </select>
                                            <button type="submit" class="btn btn-sm">Đổi</button>
                                        </form>
                                        <form method="post" action="${ctx}/admin/users" onsubmit="return confirm('Bạn có chắc muốn xóa người dùng này?')">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${u.id}">
                                            <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                        </form>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty users}">
                    <tr><td colspan="8" class="empty">Không tìm thấy người dùng nào.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

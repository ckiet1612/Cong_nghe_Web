<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Quản lý danh mục"/>
<c:set var="activeMenu" value="categories"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Danh mục</div><h1>Quản lý danh mục</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <div class="card">
        <h3>${empty editCategory ? 'Thêm danh mục' : 'Cập nhật danh mục #'}${editCategory.id}</h3>
        <form method="post" action="${ctx}/admin/categories">
            <input type="hidden" name="action" value="${empty editCategory ? 'add' : 'edit'}">
            <c:if test="${not empty editCategory}">
                <input type="hidden" name="id" value="${editCategory.id}">
            </c:if>
            <div class="form-row">
                <div class="form-group">
                    <label for="name">Tên danh mục</label>
                    <input type="text" id="name" name="name" value="${fn:escapeXml(editCategory.name)}" required>
                </div>
                <div class="form-group">
                    <label for="description">Mô tả</label>
                    <input type="text" id="description" name="description" value="${fn:escapeXml(editCategory.description)}">
                </div>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn btn-dark">${empty editCategory ? 'Thêm' : 'Cập nhật'}</button>
                <c:if test="${not empty editCategory}">
                    <a href="${ctx}/admin/categories" class="btn">Hủy</a>
                </c:if>
            </div>
        </form>
    </div>
    <div class="card">
        <h3>Danh sách danh mục</h3>
        <div class="table-wrap">
            <table class="table">
                <thead>
                    <tr><th>ID</th><th>Tên</th><th>Mô tả</th><th>Số sản phẩm</th><th>Thao tác</th></tr>
                </thead>
                <tbody>
                    <c:forEach var="c" items="${categories}">
                        <tr>
                            <td>${c.id}</td>
                            <td>${fn:escapeXml(c.name)}</td>
                            <td>${fn:escapeXml(c.description)}</td>
                            <td>${c.productCount}</td>
                            <td>
                                <div class="table-actions">
                                    <a href="${ctx}/admin/categories?action=edit&id=${c.id}" class="btn btn-sm">Sửa</a>
                                    <form method="post" action="${ctx}/admin/categories" onsubmit="return confirm('Bạn có chắc muốn xóa danh mục này?')">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="${c.id}">
                                        <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty categories}">
                        <tr><td colspan="5" class="empty">Chưa có danh mục nào.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Quản lý sản phẩm"/>
<c:set var="activeMenu" value="products"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Sản phẩm</div><h1>Quản lý sản phẩm</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <form method="get" action="${ctx}/admin/products" class="filter-bar">
        <div class="form-group">
            <label for="q">Từ khóa</label>
            <input type="text" id="q" name="q" value="${fn:escapeXml(q)}" placeholder="Tên, chất liệu, màu sắc...">
        </div>
        <div class="form-group">
            <label for="category">Danh mục</label>
            <select id="category" name="category">
                <option value="0">Tất cả danh mục</option>
                <c:forEach var="c" items="${categories}">
                    <option value="${c.id}" ${category == c.id ? 'selected' : ''}>${fn:escapeXml(c.name)}</option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-dark">Lọc</button>
        <a href="${ctx}/admin/products?action=add" class="btn btn-accent">Thêm sản phẩm</a>
    </form>
    <div class="toolbar"><span class="result-count">Hiển thị ${from}–${to} trong ${total} sản phẩm</span></div>
    <div class="table-wrap">
        <table class="table">
            <thead>
                <tr><th>Ảnh</th><th>Tên</th><th>Danh mục</th><th>Giá</th><th>Tồn kho</th><th>Thao tác</th></tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${products}">
                    <tr>
                        <td><img class="thumb" src="${fn:escapeXml(p.image)}" alt=""></td>
                        <td><a href="${ctx}/product?id=${p.id}">${fn:escapeXml(p.name)}</a></td>
                        <td>${fn:escapeXml(p.categoryName)}</td>
                        <td><fmt:formatNumber value="${p.price}" pattern="#,##0"/>₫</td>
                        <td>${p.stock}</td>
                        <td>
                            <div class="table-actions">
                                <a href="${ctx}/admin/products?action=edit&id=${p.id}" class="btn btn-sm">Sửa</a>
                                <form method="post" action="${ctx}/admin/products" onsubmit="return confirm('Bạn có chắc muốn xóa sản phẩm này?')">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${p.id}">
                                    <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty products}">
                    <tr><td colspan="6" class="empty">Không tìm thấy sản phẩm nào.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:choose>
                <c:when test="${pageNo > 1}"><a href="${pageBase}${pageNo - 1}">« Trước</a></c:when>
                <c:otherwise><span class="disabled">« Trước</span></c:otherwise>
            </c:choose>
            <c:forEach begin="1" end="${totalPages}" var="i">
                <c:choose>
                    <c:when test="${i == pageNo}"><span class="current">${i}</span></c:when>
                    <c:otherwise><a href="${pageBase}${i}">${i}</a></c:otherwise>
                </c:choose>
            </c:forEach>
            <c:choose>
                <c:when test="${pageNo < totalPages}"><a href="${pageBase}${pageNo + 1}">Sau »</a></c:when>
                <c:otherwise><span class="disabled">Sau »</span></c:otherwise>
            </c:choose>
        </div>
    </c:if>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

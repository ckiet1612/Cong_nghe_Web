<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Quản lý đánh giá"/>
<c:set var="activeMenu" value="reviews"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Đánh giá</div><h1>Quản lý đánh giá</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <form method="get" action="${ctx}/admin/reviews" class="filter-bar">
        <div class="form-group">
            <label for="q">Tìm kiếm</label>
            <input type="text" id="q" name="q" value="${fn:escapeXml(q)}" placeholder="Sản phẩm, khách hàng, nội dung...">
        </div>
        <div class="form-group">
            <label for="rating">Số sao</label>
            <select id="rating" name="rating">
                <option value="0">Tất cả</option>
                <c:forEach begin="1" end="5" var="i">
                    <c:set var="star" value="${6 - i}"/>
                    <option value="${star}" ${rating == star ? 'selected' : ''}>${star} sao</option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-dark">Lọc</button>
    </form>
    <div class="toolbar"><span class="result-count">${fn:length(reviews)} đánh giá</span></div>
    <div class="table-wrap">
        <table class="table">
            <thead>
                <tr><th>Sản phẩm</th><th>Khách hàng</th><th>Đánh giá</th><th>Nội dung</th><th>Ngày</th><th>Thao tác</th></tr>
            </thead>
            <tbody>
                <c:forEach var="r" items="${reviews}">
                    <tr>
                        <td>
                            <img src="${fn:escapeXml(r.productImage)}" alt="" class="thumb">
                            <a href="${ctx}/product?id=${r.productId}">${fn:escapeXml(r.productName)}</a>
                        </td>
                        <td>${fn:escapeXml(r.fullName)}<br><small>${fn:escapeXml(r.username)}</small></td>
                        <td><span class="stars"><c:forEach begin="1" end="5" var="i"><span class="${i <= r.rating ? 'on' : ''}">★</span></c:forEach></span></td>
                        <td><div style="max-width:280px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap" title="${fn:escapeXml(r.comment)}">${fn:escapeXml(r.comment)}</div></td>
                        <td><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                        <td>
                            <div class="table-actions">
                                <form method="post" action="${ctx}/admin/reviews" data-confirm="Xóa đánh giá này?">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${r.id}">
                                    <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty reviews}">
                    <tr><td colspan="6" class="empty">Không có đánh giá nào.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

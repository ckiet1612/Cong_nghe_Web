<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="${empty categoryName ? 'Tất cả sản phẩm' : categoryName}"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>

<div class="page-head">
    <div class="container">
        <div class="breadcrumb"><a href="${ctx}/home">Trang chủ</a> / <a href="${ctx}/products">Cửa hàng</a><c:if test="${not empty categoryName}"> / ${fn:escapeXml(categoryName)}</c:if></div>
        <h1>${empty categoryName ? 'Tất cả sản phẩm' : fn:escapeXml(categoryName)}</h1>
    </div>
</div>

<div class="container">
    <div class="layout-2col">
        <aside class="sidebar">
            <h4>Danh mục</h4>
            <ul>
                <li><a href="${ctx}/products" class="${categoryId == 0 ? 'active' : ''}">Tất cả</a></li>
                <c:forEach var="cat" items="${categories}">
                    <li><a href="${ctx}/products?category=${cat.id}" class="${categoryId == cat.id ? 'active' : ''}"><span>${fn:escapeXml(cat.name)}</span><span>${cat.productCount}</span></a></li>
                </c:forEach>
            </ul>
        </aside>

        <div>
            <div class="toolbar">
                <span class="result-count">${totalItems == 0 ? "0 sản phẩm" : "Hiển thị ".concat((page - 1) * perPage + 1).concat("–").concat(page * perPage < totalItems ? page * perPage : totalItems).concat(" trong ").concat(totalItems).concat(" sản phẩm")}</span>
                <form method="get" action="${ctx}/products">
                    <input type="hidden" name="category" value="${categoryId}">
                    <select name="sort" class="qty-input" style="width:auto" onchange="this.form.submit()">
                        <option value="">Mới nhất</option>
                        <option value="price_asc" ${sort == 'price_asc' ? 'selected' : ''}>Giá tăng dần</option>
                        <option value="price_desc" ${sort == 'price_desc' ? 'selected' : ''}>Giá giảm dần</option>
                        <option value="name" ${sort == 'name' ? 'selected' : ''}>Tên A - Z</option>
                    </select>
                </form>
            </div>

            <c:choose>
                <c:when test="${empty products}">
                    <div class="empty">
                        <h3>Chưa có sản phẩm nào</h3>
                        <p>Danh mục này hiện chưa có sản phẩm.</p>
                        <a href="${ctx}/products" class="btn btn-dark">Xem tất cả sản phẩm</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="product-grid cols-3">
                        <c:forEach var="p" items="${products}">
                            <div class="product-card">
                                <div class="product-img">
                                    <a href="${ctx}/product?id=${p.id}" style="display:block;height:100%">
                                        <img src="${fn:escapeXml(p.image)}" alt="${fn:escapeXml(p.name)}">
                                    </a>
                                    <c:if test="${p.stock == 0}"><span class="product-tag out">Hết hàng</span></c:if>
                                    <form class="js-wishlist" method="post" action="${ctx}/user/wishlist"><input type="hidden" name="action" value="toggle"><input type="hidden" name="productId" value="${p.id}"><button type="submit" class="heart-btn ${wishIds.contains(p.id) ? 'active' : ''}" title="Yêu thích">${wishIds.contains(p.id) ? '♥' : '♡'}</button></form>
                                </div>
                                <div class="product-info">
                                    <span class="product-cat">${fn:escapeXml(p.categoryName)}</span>
                                    <a href="${ctx}/product?id=${p.id}" class="product-name">${fn:escapeXml(p.name)}</a>
                                    <c:if test="${p.reviewCount > 0}">
                                        <div class="rating-line">
                                            <span class="stars"><c:forEach begin="1" end="5" var="i"><span class="${i <= p.avgRating + 0.5 ? 'on' : ''}">★</span></c:forEach></span>
                                            <span>(${p.reviewCount})</span>
                                        </div>
                                    </c:if>
                                    <span class="product-price"><fmt:formatNumber value="${p.price}" pattern="#,##0"/>₫</span>
                                    <div class="product-actions">
                                        <form method="post" action="${ctx}/user/cart">
                                            <input type="hidden" name="action" value="add">
                                            <input type="hidden" name="productId" value="${p.id}">
                                            <input type="hidden" name="quantity" value="1">
                                            <button type="submit" class="btn btn-dark btn-sm btn-block" ${p.stock == 0 ? 'disabled' : ''}>Thêm vào giỏ</button>
                                        </form>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                    <c:if test="${totalPages > 1}">
                        <div class="pagination">
                            <c:choose>
                                <c:when test="${page > 1}">
                                    <c:url var="prevUrl" value="/products"><c:param name="category" value="${categoryId}"/><c:if test="${not empty sort}"><c:param name="sort" value="${sort}"/></c:if><c:param name="page" value="${page - 1}"/></c:url>
                                    <a href="${prevUrl}">« Trước</a>
                                </c:when>
                                <c:otherwise><span class="disabled">« Trước</span></c:otherwise>
                            </c:choose>
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <c:choose>
                                    <c:when test="${i == page}"><span class="current">${i}</span></c:when>
                                    <c:otherwise>
                                        <c:url var="pageUrl" value="/products"><c:param name="category" value="${categoryId}"/><c:if test="${not empty sort}"><c:param name="sort" value="${sort}"/></c:if><c:param name="page" value="${i}"/></c:url>
                                        <a href="${pageUrl}">${i}</a>
                                    </c:otherwise>
                                </c:choose>
                            </c:forEach>
                            <c:choose>
                                <c:when test="${page < totalPages}">
                                    <c:url var="nextUrl" value="/products"><c:param name="category" value="${categoryId}"/><c:if test="${not empty sort}"><c:param name="sort" value="${sort}"/></c:if><c:param name="page" value="${page + 1}"/></c:url>
                                    <a href="${nextUrl}">Sau »</a>
                                </c:when>
                                <c:otherwise><span class="disabled">Sau »</span></c:otherwise>
                            </c:choose>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%@include file="/WEB-INF/views/common/footer.jsp"%>

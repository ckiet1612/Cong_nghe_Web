<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Tìm kiếm"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>

<div class="page-head">
    <div class="container">
        <div class="breadcrumb"><a href="${ctx}/home">Trang chủ</a> / Tìm kiếm</div>
        <h1>Tìm kiếm sản phẩm</h1>
    </div>
</div>

<div class="container">
    <form method="get" action="${ctx}/search" class="filter-bar">
        <div class="form-group">
            <label for="q">Từ khóa</label>
            <input type="text" id="q" name="q" placeholder="Tên, chất liệu, màu sắc..." value="${fn:escapeXml(q)}">
        </div>
        <div class="form-group">
            <label for="category">Danh mục</label>
            <select id="category" name="category">
                <option value="0">Tất cả danh mục</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${categoryId == cat.id ? 'selected' : ''}>${fn:escapeXml(cat.name)}</option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="min">Giá từ (₫)</label>
            <input type="number" id="min" name="min" min="0" step="1000" value="${fn:escapeXml(min)}">
        </div>
        <div class="form-group">
            <label for="max">Giá đến (₫)</label>
            <input type="number" id="max" name="max" min="0" step="1000" value="${fn:escapeXml(max)}">
        </div>
        <div class="form-group">
            <label for="sort">Sắp xếp</label>
            <select id="sort" name="sort">
                <option value="">Mới nhất</option>
                <option value="price_asc" ${sort == 'price_asc' ? 'selected' : ''}>Giá tăng dần</option>
                <option value="price_desc" ${sort == 'price_desc' ? 'selected' : ''}>Giá giảm dần</option>
                <option value="name" ${sort == 'name' ? 'selected' : ''}>Tên A - Z</option>
            </select>
        </div>
        <button type="submit" class="btn btn-dark">Tìm kiếm</button>
        <a href="${ctx}/search" class="btn btn-outline">Xóa lọc</a>
    </form>

    <c:choose>
        <c:when test="${searched}">
            <div class="toolbar">
                <c:set var="fromItem" value="${(page - 1) * perPage + 1}"/>
                <c:set var="toItem" value="${page * perPage < totalItems ? page * perPage : totalItems}"/>
                <span class="result-count"><c:choose><c:when test="${totalItems == 0}">Tìm thấy 0 sản phẩm</c:when><c:otherwise>Hiển thị ${fromItem}–${toItem} trong ${totalItems} sản phẩm</c:otherwise></c:choose><c:if test="${not empty q}"> cho từ khóa "${fn:escapeXml(q)}"</c:if></span>
            </div>
        </c:when>
        <c:otherwise>
            <div class="toolbar">
                <span class="result-count">Nhập từ khóa hoặc chọn bộ lọc để tìm sản phẩm. Dưới đây là một số sản phẩm mới nhất.</span>
            </div>
        </c:otherwise>
    </c:choose>

    <c:choose>
        <c:when test="${empty products}">
            <div class="empty">
                <h3>Không tìm thấy sản phẩm phù hợp</h3>
                <p>Hãy thử thay đổi từ khóa hoặc nới rộng bộ lọc.</p>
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
                            <c:url var="prevUrl" value="/search"><c:param name="category" value="${categoryId}"/><c:if test="${not empty q}"><c:param name="q" value="${q}"/></c:if><c:if test="${not empty min}"><c:param name="min" value="${min}"/></c:if><c:if test="${not empty max}"><c:param name="max" value="${max}"/></c:if><c:if test="${not empty sort}"><c:param name="sort" value="${sort}"/></c:if><c:param name="page" value="${page - 1}"/></c:url>
                            <a href="${prevUrl}">« Trước</a>
                        </c:when>
                        <c:otherwise><span class="disabled">« Trước</span></c:otherwise>
                    </c:choose>
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <c:choose>
                            <c:when test="${i == page}"><span class="current">${i}</span></c:when>
                            <c:otherwise>
                                <c:url var="pageUrl" value="/search"><c:param name="category" value="${categoryId}"/><c:if test="${not empty q}"><c:param name="q" value="${q}"/></c:if><c:if test="${not empty min}"><c:param name="min" value="${min}"/></c:if><c:if test="${not empty max}"><c:param name="max" value="${max}"/></c:if><c:if test="${not empty sort}"><c:param name="sort" value="${sort}"/></c:if><c:param name="page" value="${i}"/></c:url>
                                <a href="${pageUrl}">${i}</a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                    <c:choose>
                        <c:when test="${page < totalPages}">
                            <c:url var="nextUrl" value="/search"><c:param name="category" value="${categoryId}"/><c:if test="${not empty q}"><c:param name="q" value="${q}"/></c:if><c:if test="${not empty min}"><c:param name="min" value="${min}"/></c:if><c:if test="${not empty max}"><c:param name="max" value="${max}"/></c:if><c:if test="${not empty sort}"><c:param name="sort" value="${sort}"/></c:if><c:param name="page" value="${page + 1}"/></c:url>
                            <a href="${nextUrl}">Sau »</a>
                        </c:when>
                        <c:otherwise><span class="disabled">Sau »</span></c:otherwise>
                    </c:choose>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</div>

<%@include file="/WEB-INF/views/common/footer.jsp"%>

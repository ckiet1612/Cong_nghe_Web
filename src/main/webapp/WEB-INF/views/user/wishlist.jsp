<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Sản phẩm yêu thích"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>

<div class="page-head">
    <div class="container">
        <div class="breadcrumb"><a href="${ctx}/home">Trang chủ</a> / Sản phẩm yêu thích</div>
        <h1>Sản phẩm yêu thích</h1>
    </div>
</div>

<div class="container section">
    <c:choose>
        <c:when test="${empty products}">
            <div class="empty">
                <h3>Bạn chưa có sản phẩm yêu thích nào</h3>
                <p>Hãy bấm vào biểu tượng trái tim trên sản phẩm để lưu lại những món bạn thích.</p>
                <a href="${ctx}/products" class="btn btn-dark">Khám phá cửa hàng</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="toolbar"><span class="result-count">${fn:length(products)} sản phẩm</span></div>
            <div class="product-grid">
                <c:forEach var="p" items="${products}">
                    <div class="product-card">
                        <div class="product-img">
                            <a href="${ctx}/product?id=${p.id}" style="display:block;width:100%;height:100%">
                                <img src="${fn:escapeXml(p.image)}" alt="${fn:escapeXml(p.name)}">
                            </a>
                            <c:if test="${p.stock == 0}"><span class="product-tag out">Hết hàng</span></c:if>
                            <form method="post" action="${ctx}/user/wishlist" class="js-wishlist">
                                <input type="hidden" name="action" value="toggle">
                                <input type="hidden" name="productId" value="${p.id}">
                                <button type="submit" class="heart-btn active" title="Bỏ yêu thích">♥</button>
                            </form>
                        </div>
                        <div class="product-info">
                            <span class="product-cat">${fn:escapeXml(p.categoryName)}</span>
                            <a href="${ctx}/product?id=${p.id}" class="product-name">${fn:escapeXml(p.name)}</a>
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
        </c:otherwise>
    </c:choose>
</div>

<%@include file="/WEB-INF/views/common/footer.jsp"%>

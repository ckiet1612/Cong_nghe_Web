<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="${product.name}"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>

<div class="page-head">
    <div class="container">
        <div class="breadcrumb">
            <a href="${ctx}/home">Trang chủ</a> /
            <a href="${ctx}/products?category=${product.categoryId}">${fn:escapeXml(product.categoryName)}</a> /
            ${fn:escapeXml(product.name)}
        </div>
    </div>
</div>

<div class="container">
    <div class="detail">
        <div class="detail-img">
            <img src="${fn:escapeXml(product.image)}" alt="${fn:escapeXml(product.name)}">
        </div>
        <div class="detail-info">
            <span class="product-cat">${fn:escapeXml(product.categoryName)}</span>
            <h1>${fn:escapeXml(product.name)}</h1>
            <a href="#reviews" class="rating-line">
                <c:choose>
                    <c:when test="${product.reviewCount > 0}">
                        <span class="stars"><c:forEach begin="1" end="5" var="i"><span class="${i <= product.avgRating + 0.5 ? 'on' : ''}">★</span></c:forEach></span>
                        <span><fmt:formatNumber value="${product.avgRating}" pattern="0.0"/> (${product.reviewCount} đánh giá)</span>
                    </c:when>
                    <c:otherwise><span>Chưa có đánh giá</span></c:otherwise>
                </c:choose>
            </a>
            <div class="detail-price"><fmt:formatNumber value="${product.price}" pattern="#,##0"/>₫</div>
            <p class="detail-desc">${fn:escapeXml(product.description)}</p>
            <ul class="spec-list">
                <li><span>Chất liệu</span><span>${fn:escapeXml(product.material)}</span></li>
                <li><span>Màu sắc</span><span>${fn:escapeXml(product.color)}</span></li>
                <li><span>Danh mục</span><span>${fn:escapeXml(product.categoryName)}</span></li>
                <li><span>Tình trạng</span>
                    <span>
                        <c:choose>
                            <c:when test="${product.stock > 0}">Còn ${product.stock} sản phẩm</c:when>
                            <c:otherwise>Hết hàng</c:otherwise>
                        </c:choose>
                    </span>
                </li>
            </ul>
            <form method="post" action="${ctx}/user/cart" class="buy-box">
                <input type="hidden" name="action" value="add">
                <input type="hidden" name="productId" value="${product.id}">
                <input type="number" name="quantity" value="1" min="1" max="${product.stock}" class="qty-input" ${product.stock == 0 ? 'disabled' : ''}>
                <button type="submit" class="btn btn-dark" ${product.stock == 0 ? 'disabled' : ''}>Thêm vào giỏ hàng</button>
            </form>
            <form method="post" action="${ctx}/user/wishlist" class="js-wishlist" style="margin-top:12px">
                <input type="hidden" name="action" value="toggle">
                <input type="hidden" name="productId" value="${product.id}">
                <button type="submit" class="btn btn-outline btn-wishlist ${inWishlist ? 'active' : ''}" data-text-on="♥ Đã yêu thích" data-text-off="♡ Yêu thích">${inWishlist ? '♥ Đã yêu thích' : '♡ Yêu thích'}</button>
            </form>
        </div>
    </div>
</div>

<section class="section" id="reviews">
    <div class="container">
        <h2 class="section-title">Đánh giá từ khách hàng</h2>
        <c:set var="totalReviews" value="${fn:length(reviews)}"/>
        <div class="rating-summary">
            <div class="rating-score">
                <strong><fmt:formatNumber value="${product.avgRating}" pattern="0.0"/></strong>
                <span class="stars stars-lg"><c:forEach begin="1" end="5" var="i"><span class="${i <= product.avgRating + 0.5 ? 'on' : ''}">★</span></c:forEach></span>
                <div class="rating-line" style="justify-content:center;margin-top:6px">${totalReviews} đánh giá</div>
            </div>
            <div class="rating-bars">
                <c:forEach begin="1" end="5" var="i">
                    <c:set var="star" value="${6 - i}"/>
                    <c:set var="starCount" value="${ratingCounts[star]}"/>
                    <fmt:formatNumber var="percent" value="${totalReviews == 0 ? 0 : starCount * 100 / totalReviews}" pattern="0"/>
                    <div class="rating-bar">
                        <span>${star} ★</span>
                        <div class="bar"><span style="width:${percent}%"></span></div>
                        <span>${starCount}</span>
                    </div>
                </c:forEach>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty account}">
                <p class="section-sub"><a href="${ctx}/login" class="btn btn-outline btn-sm">Đăng nhập để đánh giá</a></p>
            </c:when>
            <c:when test="${canReview}">
                <div class="card" style="margin-bottom:24px">
                    <h3>${empty myReview ? 'Viết đánh giá của bạn' : 'Cập nhật đánh giá của bạn'}</h3>
                    <form method="post" action="${ctx}/user/review">
                        <input type="hidden" name="action" value="save">
                        <input type="hidden" name="productId" value="${product.id}">
                        <div class="form-group">
                            <div class="star-input">
                                <c:forEach begin="1" end="5" var="i">
                                    <c:set var="star" value="${6 - i}"/>
                                    <input type="radio" id="star${star}" name="rating" value="${star}" ${myReview.rating == star ? 'checked' : ''}>
                                    <label for="star${star}" title="${star} sao">★</label>
                                </c:forEach>
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="comment">Nhận xét</label>
                            <textarea id="comment" name="comment" rows="4" maxlength="1000" placeholder="Chia sẻ cảm nhận của bạn về sản phẩm...">${fn:escapeXml(myReview.comment)}</textarea>
                        </div>
                        <div class="form-actions">
                            <button type="submit" class="btn btn-dark">${empty myReview ? 'Gửi đánh giá' : 'Cập nhật đánh giá'}</button>
                        </div>
                    </form>
                    <c:if test="${not empty myReview}">
                        <form method="post" action="${ctx}/user/review" data-confirm="Xóa đánh giá của bạn?" style="margin-top:12px">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="productId" value="${product.id}">
                            <input type="hidden" name="id" value="${myReview.id}">
                            <button type="submit" class="btn btn-danger btn-sm">Xóa đánh giá của tôi</button>
                        </form>
                    </c:if>
                </div>
            </c:when>
            <c:when test="${not account.admin}">
                <p class="section-sub">Chỉ khách hàng đã mua và nhận sản phẩm mới có thể đánh giá.</p>
            </c:when>
        </c:choose>

        <c:choose>
            <c:when test="${empty reviews}">
                <div class="empty">
                    <h3>Chưa có đánh giá nào</h3>
                    <p>Hãy là người đầu tiên đánh giá sản phẩm này.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="review-list">
                    <c:forEach var="r" items="${reviews}">
                        <div class="review-item">
                            <div class="review-head">
                                <div>
                                    <span class="review-author">${fn:escapeXml(r.fullName)}</span>
                                    <span class="badge badge-verified">Đã mua hàng</span>
                                </div>
                                <span class="review-date"><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy"/></span>
                            </div>
                            <span class="stars"><c:forEach begin="1" end="5" var="i"><span class="${i <= r.rating ? 'on' : ''}">★</span></c:forEach></span>
                            <c:if test="${not empty r.comment}">
                                <p style="white-space:pre-line;margin-top:8px">${fn:escapeXml(r.comment)}</p>
                            </c:if>
                            <c:if test="${account.admin}">
                                <form method="post" action="${ctx}/admin/reviews" data-confirm="Xóa đánh giá này?" style="margin-top:8px">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${r.id}">
                                    <button type="submit" class="btn btn-danger btn-sm">Xóa</button>
                                </form>
                            </c:if>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<c:if test="${not empty related}">
    <section class="section">
        <div class="container">
            <h2 class="section-title">Có thể bạn cũng thích</h2>
            <p class="section-sub">Những sản phẩm cùng danh mục</p>
            <div class="product-grid">
                <c:forEach var="p" items="${related}">
                    <div class="product-card">
                        <a href="${ctx}/product?id=${p.id}" class="product-img">
                            <img src="${fn:escapeXml(p.image)}" alt="${fn:escapeXml(p.name)}">
                            <c:if test="${p.stock == 0}"><span class="product-tag out">Hết hàng</span></c:if>
                        </a>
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
        </div>
    </section>
</c:if>

<%@include file="/WEB-INF/views/common/footer.jsp"%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Trang chủ"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>

<section class="hero" style="background-image:url('https://images.unsplash.com/photo-1637868796504-32f45a96d5a0?w=1600&h=900&fit=crop&q=80')">
    <div class="container">
        <div class="hero-content">
            <span class="eyebrow">Bộ sưu tập mới</span>
            <h1>Đồ da thủ công cho cuộc sống thường ngày</h1>
            <p>Mỗi sản phẩm được may tay từ da bò thật, giữ trọn vẻ đẹp mộc mạc và độ bền theo năm tháng.</p>
            <a href="${ctx}/products" class="btn btn-accent">Mua sắm ngay</a>
            <a href="${ctx}/search" class="btn btn-light">Tìm kiếm</a>
        </div>
    </div>
</section>

<section class="usp-bar">
    <div class="container usp-grid">
        <div class="usp-item"><strong>Da bò thật 100%</strong><span>Nguyên liệu tuyển chọn kỹ lưỡng</span></div>
        <div class="usp-item"><strong>Miễn phí vận chuyển</strong><span>Cho đơn từ 1.000.000₫</span></div>
        <div class="usp-item"><strong>Đổi trả 30 ngày</strong><span>Hoàn tiền nếu chưa hài lòng</span></div>
        <div class="usp-item"><strong>Bảo hành trọn đời</strong><span>Đường may và phụ kiện</span></div>
    </div>
</section>

<section class="section">
    <div class="container">
        <h2 class="section-title">Danh mục sản phẩm</h2>
        <p class="section-sub">Chọn món đồ da phù hợp với phong cách của bạn</p>
        <div class="category-grid">
            <c:forEach var="cat" items="${categories}">
                <a href="${ctx}/products?category=${cat.id}" class="category-card">
                    <c:choose>
                        <c:when test="${cat.id == 1}"><c:set var="catImg" value="https://images.unsplash.com/photo-1616406432452-07bc5938759d?w=800&h=800&fit=crop&crop=focalpoint&fp-x=0.48&fp-y=0.5&fp-z=1.15&q=80"/></c:when>
                        <c:when test="${cat.id == 2}"><c:set var="catImg" value="https://images.unsplash.com/photo-1605733513549-de9b150bd70d?w=800&h=800&fit=crop&crop=focalpoint&fp-x=0.55&fp-y=0.55&fp-z=1&q=80"/></c:when>
                        <c:when test="${cat.id == 3}"><c:set var="catImg" value="https://images.unsplash.com/photo-1641958091456-d9064476c0b1?w=800&h=800&fit=crop&crop=focalpoint&fp-x=0.34&fp-y=0.54&fp-z=1.5&q=80"/></c:when>
                        <c:when test="${cat.id == 4}"><c:set var="catImg" value="https://images.unsplash.com/photo-1691480150204-66dd1eb77391?w=800&h=800&fit=crop&crop=focalpoint&fp-x=0.5&fp-y=0.5&fp-z=1.1&q=80"/></c:when>
                        <c:when test="${cat.id == 5}"><c:set var="catImg" value="https://images.unsplash.com/photo-1612023395494-1c4050b68647?w=800&h=800&fit=crop&crop=focalpoint&fp-x=0.48&fp-y=0.47&fp-z=1.6&q=80"/></c:when>
                        <c:when test="${cat.id == 6}"><c:set var="catImg" value="https://images.unsplash.com/photo-1711443982852-b3df5c563448?w=800&h=800&fit=crop&crop=focalpoint&fp-x=0.5&fp-y=0.5&fp-z=1.2&q=80"/></c:when>
                        <c:otherwise><c:set var="catImg" value="https://images.unsplash.com/photo-1628483211662-9bcc692c46dc?w=800&q=80"/></c:otherwise>
                    </c:choose>
                    <img src="${catImg}" alt="${fn:escapeXml(cat.name)}">
                    <div class="category-label">
                        <h3>${fn:escapeXml(cat.name)}</h3>
                        <span>${cat.productCount} sản phẩm</span>
                    </div>
                </a>
            </c:forEach>
        </div>
    </div>
</section>

<section class="section" style="padding-top:0">
    <div class="container">
        <h2 class="section-title">Sản phẩm mới</h2>
        <p class="section-sub">Những thiết kế vừa được ra mắt tại xưởng</p>
        <c:choose>
            <c:when test="${empty latest}">
                <div class="empty">
                    <h3>Chưa có sản phẩm nào</h3>
                    <p>Vui lòng quay lại sau.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="product-grid">
                    <c:forEach var="p" items="${latest}">
                        <div class="product-card">
                            <div class="product-img">
                                <a href="${ctx}/product?id=${p.id}" style="display:block;height:100%">
                                    <img src="${fn:escapeXml(p.image)}" alt="${fn:escapeXml(p.name)}">
                                </a>
                                <c:choose>
                                    <c:when test="${p.stock == 0}"><span class="product-tag out">Hết hàng</span></c:when>
                                    <c:otherwise><span class="product-tag">Mới</span></c:otherwise>
                                </c:choose>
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
            </c:otherwise>
        </c:choose>
        <div class="text-center mt-20">
            <a href="${ctx}/products" class="btn btn-outline">Xem tất cả sản phẩm</a>
        </div>
    </div>
</section>

<section class="story">
    <div class="story-img" style="background-image:url('https://images.unsplash.com/photo-1793502618517-e888f447ee42?w=1600&h=900&fit=crop&crop=entropy&q=80')"></div>
    <div class="story-text">
        <h2>Câu chuyện từ xưởng da</h2>
        <p>Tại xưởng nhỏ của chúng tôi, từng tấm da được chọn lọc, cắt và may thủ công bởi những người thợ có hơn 20 năm kinh nghiệm. Chúng tôi tin rằng một món đồ da tốt không chỉ đẹp ngày hôm nay mà còn đẹp hơn theo thời gian, mang dấu ấn riêng của người sử dụng.</p>
        <div><a href="${ctx}/products" class="btn btn-dark">Khám phá bộ sưu tập</a></div>
    </div>
</section>

<%@include file="/WEB-INF/views/common/footer.jsp"%>

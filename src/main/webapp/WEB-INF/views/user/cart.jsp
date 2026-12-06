<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Giỏ hàng"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<div class="page-head">
    <div class="container">
        <div class="breadcrumb"><a href="${ctx}/home">Trang chủ</a> / Giỏ hàng</div>
        <h1>Giỏ hàng của bạn</h1>
    </div>
</div>
<div class="container">
    <c:choose>
        <c:when test="${empty cart}">
            <div class="empty">
                <h3>Giỏ hàng đang trống</h3>
                <p>Hãy chọn cho mình những món đồ da ưng ý nhé.</p>
                <a href="${ctx}/products" class="btn btn-dark">Mua sắm ngay</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="cart-layout">
                <div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead>
                                <tr>
                                    <th>Sản phẩm</th>
                                    <th>Đơn giá</th>
                                    <th>Số lượng</th>
                                    <th>Thành tiền</th>
                                    <th></th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="entry" items="${cart}">
                                    <c:set var="item" value="${entry.value}"/>
                                    <tr>
                                        <td>
                                            <div class="cart-product">
                                                <img class="thumb" src="${item.product.image}" alt="${fn:escapeXml(item.product.name)}">
                                                <div>
                                                    <a href="${ctx}/product?id=${item.product.id}" class="product-name">${fn:escapeXml(item.product.name)}</a><br>
                                                    <span class="product-cat">${fn:escapeXml(item.product.categoryName)}</span>
                                                </div>
                                            </div>
                                        </td>
                                        <td><fmt:formatNumber value="${item.product.price}" pattern="#,##0"/>₫</td>
                                        <td>
                                            <form method="post" action="${ctx}/user/cart" class="table-actions">
                                                <input type="hidden" name="action" value="update">
                                                <input type="hidden" name="productId" value="${item.product.id}">
                                                <input type="number" name="quantity" class="qty-input" value="${item.quantity}" min="0" max="${item.product.stock}">
                                                <button type="submit" class="btn btn-sm">Cập nhật</button>
                                            </form>
                                        </td>
                                        <td><fmt:formatNumber value="${item.subtotal}" pattern="#,##0"/>₫</td>
                                        <td>
                                            <form method="post" action="${ctx}/user/cart">
                                                <input type="hidden" name="action" value="remove">
                                                <input type="hidden" name="productId" value="${item.product.id}">
                                                <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="toolbar mt-20">
                        <form method="post" action="${ctx}/user/cart" onsubmit="return confirm('Xóa toàn bộ giỏ hàng?')">
                            <input type="hidden" name="action" value="clear">
                            <button type="submit" class="btn btn-sm btn-danger">Xóa toàn bộ giỏ</button>
                        </form>
                        <a href="${ctx}/products" class="btn btn-sm">Tiếp tục mua sắm</a>
                    </div>
                </div>
                <div class="cart-summary">
                    <h3>Tóm tắt đơn hàng</h3>
                    <c:if test="${not empty couponError}">
                        <div class="alert alert-error">${couponError}</div>
                    </c:if>
                    <c:choose>
                        <c:when test="${empty coupon}">
                            <form method="post" action="${ctx}/user/cart" class="coupon-form">
                                <input type="hidden" name="action" value="coupon">
                                <input type="text" name="code" placeholder="Nhập mã giảm giá" maxlength="30">
                                <button type="submit" class="btn btn-sm btn-dark">Áp dụng</button>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${ctx}/user/cart" class="coupon-form">
                                <input type="hidden" name="action" value="removeCoupon">
                                <span class="coupon-tag">${fn:escapeXml(coupon.code)}</span>
                                <button type="submit" class="btn btn-sm">Bỏ mã</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                    <div class="summary-row">
                        <span>Tạm tính</span>
                        <span><fmt:formatNumber value="${subtotal}" pattern="#,##0"/>₫</span>
                    </div>
                    <c:if test="${discount > 0}">
                        <div class="summary-row discount">
                            <span>Giảm giá (${fn:escapeXml(coupon.code)})</span>
                            <span>-<fmt:formatNumber value="${discount}" pattern="#,##0"/>₫</span>
                        </div>
                    </c:if>
                    <div class="summary-row">
                        <span>Phí vận chuyển</span>
                        <span>
                            <c:choose>
                                <c:when test="${shippingFee == 0}">Miễn phí</c:when>
                                <c:otherwise><fmt:formatNumber value="${shippingFee}" pattern="#,##0"/>₫</c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                    <c:if test="${shippingFee > 0}">
                        <p class="text-muted">Mua thêm <fmt:formatNumber value="${1000000 - subtotal + discount}" pattern="#,##0"/>₫ để được miễn phí vận chuyển</p>
                    </c:if>
                    <div class="summary-row total">
                        <span>Tổng cộng</span>
                        <span><fmt:formatNumber value="${grandTotal}" pattern="#,##0"/>₫</span>
                    </div>
                    <a href="${ctx}/user/checkout" class="btn btn-dark btn-block mt-20">Tiến hành đặt hàng</a>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Thanh toán"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<div class="page-head">
    <div class="container">
        <div class="breadcrumb"><a href="${ctx}/home">Trang chủ</a> / <a href="${ctx}/user/cart">Giỏ hàng</a> / Thanh toán</div>
        <h1>Đặt hàng</h1>
    </div>
</div>
<div class="container">
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <div class="cart-layout">
        <div class="card">
            <h3>Thông tin nhận hàng</h3>
            <form method="post" action="${ctx}/user/checkout">
                <div class="form-row">
                    <div class="form-group">
                        <label for="fullName">Họ tên</label>
                        <input type="text" id="fullName" name="fullName" value="${fn:escapeXml(fullName)}" required>
                    </div>
                    <div class="form-group">
                        <label for="phone">Số điện thoại</label>
                        <input type="text" id="phone" name="phone" value="${fn:escapeXml(phone)}" pattern="[0-9]{9,11}" title="Số điện thoại gồm 9 đến 11 chữ số" required>
                    </div>
                </div>
                <div class="form-group">
                    <label for="address">Địa chỉ nhận hàng</label>
                    <input type="text" id="address" name="address" value="${fn:escapeXml(address)}" required>
                </div>
                <div class="form-group">
                    <label for="note">Ghi chú</label>
                    <textarea id="note" name="note" placeholder="Ví dụ: giao giờ hành chính">${fn:escapeXml(note)}</textarea>
                </div>
                <div class="form-group">
                    <label>Phương thức thanh toán</label>
                    <div class="checkbox-row">
                        <input type="radio" id="payCod" name="payment" value="cod" ${payment == 'bank' ? '' : 'checked'}>
                        <label for="payCod">Thanh toán khi nhận hàng (COD)</label>
                    </div>
                    <div class="checkbox-row">
                        <input type="radio" id="payBank" name="payment" value="bank" ${payment == 'bank' ? 'checked' : ''}>
                        <label for="payBank">Chuyển khoản ngân hàng</label>
                    </div>
                </div>
                <div class="form-actions">
                    <button type="submit" class="btn btn-dark">Đặt hàng</button>
                    <a href="${ctx}/user/cart" class="btn">Quay lại giỏ hàng</a>
                </div>
            </form>
        </div>
        <div class="cart-summary">
            <h3>Đơn hàng của bạn</h3>
            <c:forEach var="entry" items="${cart}">
                <c:set var="item" value="${entry.value}"/>
                <div class="summary-row">
                    <span>${fn:escapeXml(item.product.name)} x ${item.quantity}</span>
                    <span><fmt:formatNumber value="${item.subtotal}" pattern="#,##0"/>₫</span>
                </div>
            </c:forEach>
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
            <div class="summary-row total">
                <span>Tổng cộng</span>
                <span><fmt:formatNumber value="${grandTotal}" pattern="#,##0"/>₫</span>
            </div>
        </div>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

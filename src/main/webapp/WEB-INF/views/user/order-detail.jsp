<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Đơn hàng #${order.id}"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<div class="page-head">
    <div class="container">
        <div class="breadcrumb"><a href="${ctx}/home">Trang chủ</a> / <a href="${ctx}/user/orders">Đơn hàng của tôi</a> / #${order.id}</div>
        <h1>Đơn hàng #${order.id}</h1>
    </div>
</div>
<div class="container">
    <div class="card">
        <h3>Thông tin đơn hàng</h3>
        <div class="form-row">
            <div>
                <p><strong>Người nhận:</strong> ${fn:escapeXml(order.fullName)}</p>
                <p><strong>Số điện thoại:</strong> ${fn:escapeXml(order.phone)}</p>
                <p><strong>Địa chỉ:</strong> ${fn:escapeXml(order.address)}</p>
            </div>
            <div>
                <p><strong>Ngày đặt:</strong> <fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm"/></p>
                <p><strong>Trạng thái:</strong>
                    <c:choose>
                        <c:when test="${order.status == 'Chờ xác nhận'}"><span class="badge badge-pending">${order.status}</span></c:when>
                        <c:when test="${order.status == 'Đang giao'}"><span class="badge badge-shipping">${order.status}</span></c:when>
                        <c:when test="${order.status == 'Đã giao'}"><span class="badge badge-done">${order.status}</span></c:when>
                        <c:otherwise><span class="badge badge-cancel">${order.status}</span></c:otherwise>
                    </c:choose>
                </p>
                <p><strong>Ghi chú:</strong>
                    <c:choose>
                        <c:when test="${bankTransfer}">
                            <c:set var="plainNote" value="${fn:trim(fn:substringAfter(order.note, '[Chuyển khoản]'))}"/>
                            <c:choose>
                                <c:when test="${empty plainNote}"><span class="text-muted">Không có</span></c:when>
                                <c:otherwise>${fn:escapeXml(plainNote)}</c:otherwise>
                            </c:choose>
                        </c:when>
                        <c:when test="${empty order.note}"><span class="text-muted">Không có</span></c:when>
                        <c:otherwise>${fn:escapeXml(order.note)}</c:otherwise>
                    </c:choose>
                </p>
            </div>
        </div>
    </div>
    <div class="table-wrap mt-20">
        <table class="table">
            <thead>
                <tr>
                    <th>Sản phẩm</th>
                    <th>Đơn giá</th>
                    <th>Số lượng</th>
                    <th>Thành tiền</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${order.items}">
                    <tr>
                        <td>
                            <div class="cart-product">
                                <img class="thumb" src="${item.image}" alt="${fn:escapeXml(item.productName)}">
                                <c:choose>
                                    <c:when test="${item.productId > 0}">
                                        <a href="${ctx}/product?id=${item.productId}" class="product-name">${fn:escapeXml(item.productName)}</a>
                                    </c:when>
                                    <c:otherwise><span>${fn:escapeXml(item.productName)}</span></c:otherwise>
                                </c:choose>
                            </div>
                        </td>
                        <td><fmt:formatNumber value="${item.price}" pattern="#,##0"/>₫</td>
                        <td>${item.quantity}</td>
                        <td><fmt:formatNumber value="${item.subtotal}" pattern="#,##0"/>₫</td>
                    </tr>
                </c:forEach>
            </tbody>
            <tfoot>
                <tr>
                    <td colspan="3">Tạm tính</td>
                    <td><fmt:formatNumber value="${orderSubtotal}" pattern="#,##0"/>₫</td>
                </tr>
                <c:if test="${order.discount > 0}">
                    <tr>
                        <td colspan="3">Giảm giá <c:if test="${not empty order.couponCode}"><span class="coupon-tag">${fn:escapeXml(order.couponCode)}</span></c:if></td>
                        <td>-<fmt:formatNumber value="${order.discount}" pattern="#,##0"/>₫</td>
                    </tr>
                </c:if>
                <tr>
                    <td colspan="3">Phí vận chuyển</td>
                    <td>
                        <c:choose>
                            <c:when test="${shippingFee <= 0}">Miễn phí</c:when>
                            <c:otherwise><fmt:formatNumber value="${shippingFee}" pattern="#,##0"/>₫</c:otherwise>
                        </c:choose>
                    </td>
                </tr>
                <tr>
                    <td colspan="3"><strong>Tổng cộng</strong></td>
                    <td><strong><fmt:formatNumber value="${order.total}" pattern="#,##0"/>₫</strong></td>
                </tr>
            </tfoot>
        </table>
    </div>
    <c:if test="${bankTransfer and order.status == 'Chờ xác nhận'}">
        <div class="card mt-20">
            <h3>Thanh toán chuyển khoản</h3>
            <p>Quét mã để chuyển khoản (tài khoản demo)</p>
            <img src="https://img.vietqr.io/image/970436-1234567890-compact2.png?amount=<fmt:formatNumber value="${order.total}" pattern="0" groupingUsed="false"/>&amp;addInfo=MOCLEATHER%20DH${order.id}&amp;accountName=MOC%20LEATHER" alt="VietQR" style="max-width: 280px; width: 100%;">
            <p class="text-muted">Nội dung chuyển khoản: MOCLEATHER DH${order.id}</p>
        </div>
    </c:if>
    <div class="toolbar mt-20">
        <a href="${ctx}/user/orders" class="btn">Quay lại danh sách</a>
        <c:if test="${ownOrder and order.status == 'Chờ xác nhận'}">
            <form method="post" action="${ctx}/user/orders" onsubmit="return confirm('Bạn có chắc muốn hủy đơn hàng này?')">
                <input type="hidden" name="action" value="cancel">
                <input type="hidden" name="id" value="${order.id}">
                <button type="submit" class="btn btn-danger">Hủy đơn hàng</button>
            </form>
        </c:if>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Chi tiết đơn hàng"/>
<c:set var="activeMenu" value="orders"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<c:set var="o" value="${order}"/>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Đơn hàng / #${order.id}</div><h1>Đơn hàng #${order.id}</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <div class="card">
        <h3>Thông tin người nhận</h3>
        <p><strong>Khách hàng:</strong> ${fn:escapeXml(order.fullName)} (${fn:escapeXml(order.username)})</p>
        <p><strong>Số điện thoại:</strong> ${fn:escapeXml(order.phone)}</p>
        <p><strong>Địa chỉ:</strong> ${fn:escapeXml(order.address)}</p>
        <p><strong>Ghi chú:</strong> ${empty order.note ? 'Không có' : fn:escapeXml(order.note)}</p>
        <p><strong>Ngày đặt:</strong> <fmt:formatDate value="${order.createdAt}" pattern="dd/MM/yyyy HH:mm"/></p>
        <p><strong>Trạng thái:</strong> <span class="badge ${o.status == 'Chờ xác nhận' ? 'badge-pending' : (o.status == 'Đang giao' ? 'badge-shipping' : (o.status == 'Đã giao' ? 'badge-done' : 'badge-cancel'))}">${order.status}</span></p>
    </div>
    <div class="card">
        <h3>Sản phẩm trong đơn</h3>
        <div class="table-wrap">
            <table class="table">
                <thead>
                    <tr><th>Ảnh</th><th>Sản phẩm</th><th>Đơn giá</th><th>Số lượng</th><th>Thành tiền</th></tr>
                </thead>
                <tbody>
                    <c:forEach var="i" items="${order.items}">
                        <tr>
                            <td><img class="thumb" src="${fn:escapeXml(i.image)}" alt=""></td>
                            <td>${fn:escapeXml(i.productName)}</td>
                            <td><fmt:formatNumber value="${i.price}" pattern="#,##0"/>₫</td>
                            <td>${i.quantity}</td>
                            <td><fmt:formatNumber value="${i.subtotal}" pattern="#,##0"/>₫</td>
                        </tr>
                    </c:forEach>
                </tbody>
                <c:set var="subtotal" value="0"/>
                <c:forEach var="i" items="${order.items}">
                    <c:set var="subtotal" value="${subtotal + i.subtotal}"/>
                </c:forEach>
                <c:set var="shipping" value="${order.total - subtotal + order.discount}"/>
                <tfoot>
                    <tr><td colspan="4">Tạm tính</td><td><fmt:formatNumber value="${subtotal}" pattern="#,##0"/>₫</td></tr>
                    <c:if test="${order.discount > 0}">
                        <tr>
                            <td colspan="4">Giảm giá <c:if test="${not empty order.couponCode}"><span class="coupon-tag">${fn:escapeXml(order.couponCode)}</span></c:if></td>
                            <td>-<fmt:formatNumber value="${order.discount}" pattern="#,##0"/>₫</td>
                        </tr>
                    </c:if>
                    <tr>
                        <td colspan="4">Phí vận chuyển</td>
                        <td><c:choose><c:when test="${shipping > 0}"><fmt:formatNumber value="${shipping}" pattern="#,##0"/>₫</c:when><c:otherwise>Miễn phí</c:otherwise></c:choose></td>
                    </tr>
                    <tr><td colspan="4">Tổng cộng</td><td><fmt:formatNumber value="${order.total}" pattern="#,##0"/>₫</td></tr>
                </tfoot>
            </table>
        </div>
    </div>
    <div class="card">
        <h3>Cập nhật trạng thái</h3>
        <form method="post" action="${ctx}/admin/orders" class="filter-bar">
            <input type="hidden" name="action" value="status">
            <input type="hidden" name="id" value="${order.id}">
            <div class="form-group">
                <label for="status">Trạng thái</label>
                <select id="status" name="status">
                    <c:forEach var="s" items="${statuses}">
                        <option value="${s}" ${order.status == s ? 'selected' : ''}>${s}</option>
                    </c:forEach>
                </select>
            </div>
            <button type="submit" class="btn btn-dark">Cập nhật trạng thái</button>
        </form>
        <div class="form-actions">
            <a href="${ctx}/admin/orders" class="btn">Quay lại danh sách</a>
            <form method="post" action="${ctx}/admin/orders" onsubmit="return confirm('Bạn có chắc muốn xóa đơn hàng này?')">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="${order.id}">
                <button type="submit" class="btn btn-danger">Xóa đơn hàng</button>
            </form>
        </div>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Đơn hàng của tôi"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<div class="page-head">
    <div class="container">
        <div class="breadcrumb"><a href="${ctx}/home">Trang chủ</a> / Đơn hàng của tôi</div>
        <h1>Đơn hàng của tôi</h1>
    </div>
</div>
<div class="container">
    <c:choose>
        <c:when test="${empty orders}">
            <div class="empty">
                <h3>Bạn chưa có đơn hàng nào</h3>
                <p>Hãy khám phá bộ sưu tập đồ da của chúng tôi.</p>
                <a href="${ctx}/products" class="btn btn-dark">Mua sắm ngay</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr>
                            <th>Mã đơn</th>
                            <th>Ngày đặt</th>
                            <th>Người nhận</th>
                            <th>Tổng tiền</th>
                            <th>Trạng thái</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="o" items="${orders}">
                            <tr>
                                <td>#${o.id}</td>
                                <td><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                <td>${fn:escapeXml(o.fullName)}</td>
                                <td>
                                    <fmt:formatNumber value="${o.total}" pattern="#,##0"/>₫
                                    <c:if test="${o.discount > 0}">
                                        <br><small class="text-muted">-<fmt:formatNumber value="${o.discount}" pattern="#,##0"/>₫</small>
                                    </c:if>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${o.status == 'Chờ xác nhận'}"><span class="badge badge-pending">${o.status}</span></c:when>
                                        <c:when test="${o.status == 'Đang giao'}"><span class="badge badge-shipping">${o.status}</span></c:when>
                                        <c:when test="${o.status == 'Đã giao'}"><span class="badge badge-done">${o.status}</span></c:when>
                                        <c:otherwise><span class="badge badge-cancel">${o.status}</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <div class="table-actions">
                                        <a href="${ctx}/user/order?id=${o.id}" class="btn btn-sm">Xem</a>
                                        <c:if test="${o.status == 'Chờ xác nhận'}">
                                            <form method="post" action="${ctx}/user/orders" onsubmit="return confirm('Bạn có chắc muốn hủy đơn hàng này?')">
                                                <input type="hidden" name="action" value="cancel">
                                                <input type="hidden" name="id" value="${o.id}">
                                                <button type="submit" class="btn btn-sm btn-danger">Hủy đơn</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Quản lý đơn hàng"/>
<c:set var="activeMenu" value="orders"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Đơn hàng</div><h1>Quản lý đơn hàng</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <form method="get" action="${ctx}/admin/orders" class="filter-bar">
        <div class="form-group">
            <label for="q">Tìm kiếm</label>
            <input type="text" id="q" name="q" value="${fn:escapeXml(q)}" placeholder="Mã đơn, tên, SĐT, tên đăng nhập...">
        </div>
        <div class="form-group">
            <label for="status">Trạng thái</label>
            <select id="status" name="status">
                <option value="">Tất cả</option>
                <c:forEach var="s" items="${statuses}">
                    <option value="${s}" ${status == s ? 'selected' : ''}>${s}</option>
                </c:forEach>
            </select>
        </div>
        <button type="submit" class="btn btn-dark">Lọc</button>
        <a href="${exportUrl}" class="btn btn-accent">Xuất Excel (CSV)</a>
    </form>
    <div class="toolbar"><span class="result-count">${orders.size()} đơn · Tổng giá trị <fmt:formatNumber value="${orderSum}" pattern="#,##0"/>₫</span></div>
    <div class="table-wrap">
        <table class="table">
            <thead>
                <tr><th>Mã</th><th>Khách hàng</th><th>SĐT</th><th>Ngày đặt</th><th>Tổng tiền</th><th>Trạng thái</th><th>Thao tác</th></tr>
            </thead>
            <tbody>
                <c:forEach var="o" items="${orders}">
                    <tr>
                        <td>#${o.id}</td>
                        <td>${fn:escapeXml(o.fullName)}<br><small>${fn:escapeXml(o.username)}</small></td>
                        <td>${fn:escapeXml(o.phone)}</td>
                        <td><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                        <td><fmt:formatNumber value="${o.total}" pattern="#,##0"/>₫</td>
                        <td><span class="badge ${o.status == 'Chờ xác nhận' ? 'badge-pending' : (o.status == 'Đang giao' ? 'badge-shipping' : (o.status == 'Đã giao' ? 'badge-done' : 'badge-cancel'))}">${o.status}</span></td>
                        <td>
                            <div class="table-actions">
                                <a href="${ctx}/admin/orders?action=view&id=${o.id}" class="btn btn-sm">Xem</a>
                                <form method="post" action="${ctx}/admin/orders" onsubmit="return confirm('Bạn có chắc muốn xóa đơn hàng này?')">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${o.id}">
                                    <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty orders}">
                    <tr><td colspan="7" class="empty">Không tìm thấy đơn hàng nào.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

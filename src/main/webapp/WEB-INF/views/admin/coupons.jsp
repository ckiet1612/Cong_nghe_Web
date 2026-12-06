<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Quản lý mã giảm giá"/>
<c:set var="activeMenu" value="coupons"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Mã giảm giá</div><h1>Quản lý mã giảm giá</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <div class="card">
        <h3>${empty editCoupon ? 'Thêm mã giảm giá' : 'Cập nhật mã giảm giá #'}${editCoupon.id}</h3>
        <form method="post" action="${ctx}/admin/coupons">
            <input type="hidden" name="action" value="${empty editCoupon ? 'add' : 'edit'}">
            <c:if test="${not empty editCoupon}">
                <input type="hidden" name="id" value="${editCoupon.id}">
            </c:if>
            <div class="form-row">
                <div class="form-group">
                    <label for="code">Mã giảm giá</label>
                    <input type="text" id="code" name="code" value="${fn:escapeXml(editCoupon.code)}" pattern="[A-Za-z0-9]{3,30}" title="3-30 ký tự chữ hoặc số" maxlength="30" style="text-transform: uppercase;" required>
                </div>
                <div class="form-group">
                    <label for="discountPercent">Phần trăm giảm (1-90%)</label>
                    <input type="number" id="discountPercent" name="discountPercent" value="${empty editCoupon ? 10 : editCoupon.discountPercent}" min="1" max="90" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label for="maxDiscount">Giảm tối đa (₫, 0 = không giới hạn)</label>
                    <input type="number" id="maxDiscount" name="maxDiscount" value="<fmt:formatNumber value="${empty editCoupon ? 0 : editCoupon.maxDiscount}" pattern="0" groupingUsed="false"/>" min="0" step="1000" required>
                </div>
                <div class="form-group">
                    <label for="minOrder">Đơn tối thiểu (₫)</label>
                    <input type="number" id="minOrder" name="minOrder" value="<fmt:formatNumber value="${empty editCoupon ? 0 : editCoupon.minOrder}" pattern="0" groupingUsed="false"/>" min="0" step="1000" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label for="quantity">Số lượt còn lại</label>
                    <input type="number" id="quantity" name="quantity" value="${empty editCoupon ? 100 : editCoupon.quantity}" min="0" required>
                </div>
                <div class="form-group">
                    <label for="expiredAt">Hạn dùng</label>
                    <input type="date" id="expiredAt" name="expiredAt" value="${editCoupon.expiredAt}" required>
                </div>
            </div>
            <div class="checkbox-row">
                <input type="checkbox" id="active" name="active" value="1" ${empty editCoupon or editCoupon.active ? 'checked' : ''}>
                <label for="active">Đang bật</label>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn btn-dark">${empty editCoupon ? 'Thêm' : 'Cập nhật'}</button>
                <c:if test="${not empty editCoupon}">
                    <a href="${ctx}/admin/coupons" class="btn">Hủy</a>
                </c:if>
            </div>
        </form>
    </div>
    <form method="get" action="${ctx}/admin/coupons" class="filter-bar">
        <div class="form-group">
            <label for="q">Tìm kiếm</label>
            <input type="text" id="q" name="q" value="${fn:escapeXml(q)}" placeholder="Mã giảm giá...">
        </div>
        <button type="submit" class="btn btn-dark">Lọc</button>
    </form>
    <div class="toolbar"><span class="result-count">${coupons.size()} mã giảm giá</span></div>
    <div class="table-wrap">
        <table class="table">
            <thead>
                <tr><th>Mã</th><th>Giảm</th><th>Đơn tối thiểu</th><th>Còn lại</th><th>Hạn dùng</th><th>Trạng thái</th><th>Thao tác</th></tr>
            </thead>
            <tbody>
                <c:forEach var="cp" items="${coupons}">
                    <tr>
                        <td><strong>${fn:escapeXml(cp.code)}</strong></td>
                        <td>
                            ${cp.discountPercent}%
                            <c:if test="${cp.maxDiscount > 0}">
                                <br><small class="text-muted">tối đa <fmt:formatNumber value="${cp.maxDiscount}" pattern="#,##0"/>₫</small>
                            </c:if>
                        </td>
                        <td><fmt:formatNumber value="${cp.minOrder}" pattern="#,##0"/>₫</td>
                        <td>${cp.quantity}</td>
                        <td>
                            <fmt:formatDate value="${cp.expiredAt}" pattern="dd/MM/yyyy"/>
                            <c:if test="${cp.expired}"><span class="badge badge-cancel">Hết hạn</span></c:if>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${cp.active}"><span class="badge badge-done">Đang bật</span></c:when>
                                <c:otherwise><span class="badge badge-cancel">Tắt</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <div class="table-actions">
                                <a href="${ctx}/admin/coupons?action=edit&id=${cp.id}" class="btn btn-sm">Sửa</a>
                                <form method="post" action="${ctx}/admin/coupons">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="id" value="${cp.id}">
                                    <button type="submit" class="btn btn-sm">${cp.active ? 'Tắt' : 'Bật'}</button>
                                </form>
                                <form method="post" action="${ctx}/admin/coupons" data-confirm="Xóa mã giảm giá này?">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${cp.id}">
                                    <button type="submit" class="btn btn-sm btn-danger">Xóa</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty coupons}">
                    <tr><td colspan="7" class="empty">Chưa có mã giảm giá nào.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

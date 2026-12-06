<%@page contentType="text/html" pageEncoding="UTF-8"%>
<div class="admin-nav">
    <a href="${ctx}/admin/dashboard" class="${activeMenu == 'dashboard' ? 'active' : ''}">Tổng quan</a>
    <a href="${ctx}/admin/products" class="${activeMenu == 'products' ? 'active' : ''}">Sản phẩm</a>
    <a href="${ctx}/admin/categories" class="${activeMenu == 'categories' ? 'active' : ''}">Danh mục</a>
    <a href="${ctx}/admin/orders" class="${activeMenu == 'orders' ? 'active' : ''}">Đơn hàng</a>
    <a href="${ctx}/admin/users" class="${activeMenu == 'users' ? 'active' : ''}">Người dùng</a>
    <a href="${ctx}/admin/coupons" class="${activeMenu == 'coupons' ? 'active' : ''}">Mã giảm giá</a>
    <a href="${ctx}/admin/reviews" class="${activeMenu == 'reviews' ? 'active' : ''}">Đánh giá</a>
</div>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${empty pageTitle ? 'Mộc Leather' : pageTitle} | Mộc Leather</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Noto+Serif+Display:wght@400;500;600&family=Plus+Jakarta+Sans:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
</head>
<body data-ctx="${ctx}">
<div class="topbar">Miễn phí vận chuyển cho đơn từ 1.000.000₫ &nbsp;·&nbsp; Đổi trả trong 30 ngày &nbsp;·&nbsp; Bảo hành da trọn đời</div>
<header class="site-header">
    <div class="container header-inner">
        <a href="${ctx}/home" class="logo">MỘC<span>leather</span></a>
        <nav class="main-nav">
            <a href="${ctx}/home">Trang chủ</a>
            <a href="${ctx}/products">Cửa hàng</a>
            <a href="${ctx}/search">Tìm kiếm</a>
            <c:if test="${not empty sessionScope.account}">
                <a href="${ctx}/user/orders">Đơn hàng</a>
            </c:if>
            <c:if test="${sessionScope.account.role == 'admin'}">
                <a href="${ctx}/admin/dashboard" class="nav-admin">Quản trị</a>
            </c:if>
        </nav>
        <div class="nav-actions">
            <div class="search-wrap">
            <form action="${ctx}/search" method="get" class="search-mini" autocomplete="off">
                <input type="text" name="q" id="searchInput" placeholder="Tìm giày, túi, ví..." value="${fn:escapeXml(param.q)}">
                <button type="submit" aria-label="Tìm kiếm">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>
                </button>
            </form>
            <div class="suggest-box" id="suggestBox"></div>
            </div>
            <c:choose>
                <c:when test="${not empty sessionScope.account}">
                    <div class="account-menu">
                        <span class="account-name">Xin chào, ${fn:escapeXml(sessionScope.account.fullName)}</span>
                        <div class="account-dropdown">
                            <a href="${ctx}/user/profile">Tài khoản của tôi</a>
                            <a href="${ctx}/user/orders">Đơn hàng của tôi</a>
                            <a href="${ctx}/user/wishlist">Sản phẩm yêu thích</a>
                            <c:if test="${sessionScope.account.role == 'admin'}">
                                <a href="${ctx}/admin/dashboard">Trang quản trị</a>
                            </c:if>
                            <a href="${ctx}/logout">Đăng xuất</a>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/login" class="nav-link">Đăng nhập</a>
                    <a href="${ctx}/register" class="nav-link">Đăng ký</a>
                </c:otherwise>
            </c:choose>
            <a href="${ctx}/user/cart" class="cart-link" aria-label="Giỏ hàng">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M6 7h12l-1 13H7L6 7Z"/><path d="M9 7a3 3 0 0 1 6 0"/></svg>
                <span class="cart-count" id="cartCount">${empty sessionScope.cart ? 0 : sessionScope.cart.size()}</span>
            </a>
        </div>
    </div>
</header>
<main class="site-main">
<c:if test="${not empty sessionScope.msg}">
    <div class="container"><div class="alert alert-success">${sessionScope.msg}</div></div>
    <c:remove var="msg" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.error}">
    <div class="container"><div class="alert alert-error">${sessionScope.error}</div></div>
    <c:remove var="error" scope="session"/>
</c:if>

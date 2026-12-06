<%@page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Không tìm thấy trang"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<div class="container section empty">
    <h1 class="section-title">404</h1>
    <p>Trang bạn tìm không tồn tại hoặc đã bị xóa.</p>
    <a href="${ctx}/home" class="btn btn-dark">Về trang chủ</a>
</div>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

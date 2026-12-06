<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="isEdit" value="${product.id > 0}"/>
<c:set var="pageTitle" value="${isEdit ? 'Cập nhật sản phẩm' : 'Thêm sản phẩm'}"/>
<c:set var="activeMenu" value="products"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Sản phẩm / ${isEdit ? 'Cập nhật' : 'Thêm mới'}</div><h1>${isEdit ? 'Cập nhật sản phẩm' : 'Thêm sản phẩm'}</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <div class="form-box wide">
        <h2>${isEdit ? 'Cập nhật sản phẩm #' : 'Thêm sản phẩm'}${isEdit ? product.id : ''}</h2>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <form method="post" action="${ctx}/admin/products" enctype="multipart/form-data">
            <input type="hidden" name="action" value="${isEdit ? 'edit' : 'add'}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${product.id}">
            </c:if>
            <div class="form-row">
                <div class="form-group">
                    <label for="name">Tên sản phẩm</label>
                    <input type="text" id="name" name="name" value="${fn:escapeXml(product.name)}" required>
                </div>
                <div class="form-group">
                    <label for="categoryId">Danh mục</label>
                    <select id="categoryId" name="categoryId" required>
                        <option value="">-- Chọn danh mục --</option>
                        <c:forEach var="c" items="${categories}">
                            <option value="${c.id}" ${product.categoryId == c.id ? 'selected' : ''}>${fn:escapeXml(c.name)}</option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label for="price">Giá (₫)</label>
                    <input type="number" id="price" name="price" min="1" step="1" value="<c:if test="${product.price > 0}"><fmt:formatNumber value="${product.price}" pattern="0" groupingUsed="false"/></c:if>" required>
                </div>
                <div class="form-group">
                    <label for="stock">Tồn kho</label>
                    <input type="number" id="stock" name="stock" min="0" step="1" value="${product.stock}" required>
                </div>
            </div>
            <div class="form-row">
                <div class="form-group">
                    <label for="material">Chất liệu</label>
                    <input type="text" id="material" name="material" value="${fn:escapeXml(product.material)}">
                </div>
                <div class="form-group">
                    <label for="color">Màu sắc</label>
                    <input type="text" id="color" name="color" value="${fn:escapeXml(product.color)}">
                </div>
            </div>
            <div class="form-group">
                <label for="image">Link ảnh</label>
                <input type="text" id="image" name="image" value="${fn:escapeXml(product.image)}" placeholder="https://...">
            </div>
            <div class="form-group upload-box">
                <label for="imageFile">Ảnh từ máy</label>
                <input type="file" id="imageFile" name="imageFile" accept="image/png,image/jpeg,image/webp">
                <small>Chọn ảnh từ máy (JPG, PNG, WEBP, tối đa 5MB) — nếu có sẽ thay cho link ảnh</small>
                <div>
                    <img id="imagePreview" class="upload-preview" src="${fn:escapeXml(product.image)}" alt="Xem trước ảnh" style="${empty product.image ? 'display:none;' : ''}">
                </div>
            </div>
            <div class="form-group">
                <label for="description">Mô tả</label>
                <textarea id="description" name="description">${fn:escapeXml(product.description)}</textarea>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn btn-dark">Lưu</button>
                <a href="${ctx}/admin/products" class="btn">Hủy</a>
            </div>
        </form>
    </div>
</div>
<script>
    var urlInput = document.getElementById('image');
    var fileInput = document.getElementById('imageFile');
    var preview = document.getElementById('imagePreview');

    function showPreview(src) {
        if (src) {
            preview.src = src;
            preview.style.display = 'block';
        } else {
            preview.removeAttribute('src');
            preview.style.display = 'none';
        }
    }

    urlInput.addEventListener('input', function () {
        if (!fileInput.files.length) {
            showPreview(urlInput.value.trim());
        }
    });

    fileInput.addEventListener('change', function () {
        if (fileInput.files.length) {
            var reader = new FileReader();
            reader.onload = function (e) {
                showPreview(e.target.result);
            };
            reader.readAsDataURL(fileInput.files[0]);
        } else {
            showPreview(urlInput.value.trim());
        }
    });
</script>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

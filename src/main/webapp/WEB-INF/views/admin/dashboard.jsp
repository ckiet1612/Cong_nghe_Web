<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Tổng quan quản trị"/>
<c:set var="activeMenu" value="dashboard"/>
<%@include file="/WEB-INF/views/common/header.jsp"%>
<section class="page-head"><div class="container"><div class="breadcrumb">Quản trị / Tổng quan</div><h1>Tổng quan</h1></div></section>
<div class="container">
    <%@include file="/WEB-INF/views/admin/_nav.jsp"%>
    <div class="stat-grid">
        <div class="stat-card"><span>Doanh thu</span><strong><fmt:formatNumber value="${revenue}" pattern="#,##0"/>₫</strong><span>${doneCount} đơn đã giao</span></div>
        <div class="stat-card"><span>Đơn hàng</span><strong>${orderCount}</strong><span>Đơn chờ xác nhận: ${pendingCount}</span></div>
        <div class="stat-card"><span>Sản phẩm</span><strong>${productCount}</strong><span>${categoryCount} danh mục · ${lowStockCount} sắp hết hàng</span></div>
        <div class="stat-card"><span>Khách hàng</span><strong>${userCount}</strong></div>
    </div>

    <div class="chart-grid">
        <div class="chart-card">
            <h3>Doanh thu 6 tháng gần nhất</h3>
            <div class="chart-box"><canvas id="revenueChart"></canvas></div>
        </div>
        <div class="chart-card">
            <h3>Trạng thái đơn hàng</h3>
            <div class="chart-box"><canvas id="statusChart"></canvas></div>
        </div>
    </div>

    <div class="chart-grid">
        <div class="chart-card">
            <h3>Top 5 sản phẩm bán chạy</h3>
            <div class="table-wrap">
                <table class="table">
                    <thead>
                        <tr><th>#</th><th>Sản phẩm</th><th>Đã bán</th><th>Doanh thu</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="t" items="${topProducts}" varStatus="st">
                            <tr>
                                <td>${st.index + 1}</td>
                                <td>${fn:escapeXml(t[0])}</td>
                                <td>${t[1]}</td>
                                <td><fmt:formatNumber value="${t[2]}" pattern="#,##0"/>₫</td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty topProducts}">
                            <tr><td colspan="4" class="empty">Chưa có dữ liệu bán hàng.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
        <div class="chart-card">
            <h3>Doanh thu theo danh mục</h3>
            <div class="chart-box"><canvas id="categoryChart"></canvas></div>
        </div>
    </div>

    <div class="card">
        <h3>Đơn hàng mới nhất</h3>
        <div class="table-wrap">
            <table class="table">
                <thead>
                    <tr><th>Mã</th><th>Khách hàng</th><th>Ngày đặt</th><th>Tổng tiền</th><th>Trạng thái</th><th></th></tr>
                </thead>
                <tbody>
                    <c:forEach var="o" items="${latestOrders}">
                        <tr>
                            <td>#${o.id}</td>
                            <td>${fn:escapeXml(o.fullName)}</td>
                            <td><fmt:formatDate value="${o.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td><fmt:formatNumber value="${o.total}" pattern="#,##0"/>₫</td>
                            <td><span class="badge ${o.status == 'Chờ xác nhận' ? 'badge-pending' : (o.status == 'Đang giao' ? 'badge-shipping' : (o.status == 'Đã giao' ? 'badge-done' : 'badge-cancel'))}">${o.status}</span></td>
                            <td><a href="${ctx}/admin/orders?action=view&id=${o.id}" class="btn btn-sm">Xem</a></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty latestOrders}">
                        <tr><td colspan="6" class="empty">Chưa có đơn hàng nào.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <h3>Sắp hết hàng</h3>
        <div class="table-wrap">
            <table class="table">
                <thead>
                    <tr><th>Ảnh</th><th>Sản phẩm</th><th>Danh mục</th><th>Tồn kho</th><th></th></tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${lowStock}">
                        <tr>
                            <td><img class="thumb" src="${fn:escapeXml(p.image)}" alt=""></td>
                            <td>${fn:escapeXml(p.name)}</td>
                            <td>${fn:escapeXml(p.categoryName)}</td>
                            <td><span class="badge ${p.stock == 0 ? 'badge-cancel' : 'badge-pending'}">${p.stock}</span></td>
                            <td><a href="${ctx}/admin/products?action=edit&id=${p.id}" class="btn btn-sm">Cập nhật</a></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty lowStock}">
                        <tr><td colspan="5" class="empty">Tất cả sản phẩm đều còn đủ hàng.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
    var palette = ['#8b5a2b', '#2a211b', '#c8902f', '#3f7d4e', '#b23a2e', '#2c5d8f', '#d8cdbf'];
    var money = function (v) { return Number(v).toLocaleString('vi-VN') + '₫'; };

    new Chart(document.getElementById('revenueChart'), {
        data: {
            labels: ${revenueLabels},
            datasets: [
                {
                    type: 'bar',
                    label: 'Doanh thu',
                    data: ${revenueData},
                    backgroundColor: '#8b5a2b',
                    yAxisID: 'y'
                },
                {
                    type: 'line',
                    label: 'Số đơn',
                    data: ${orderData},
                    borderColor: '#c8902f',
                    backgroundColor: '#c8902f',
                    tension: 0.3,
                    yAxisID: 'y1'
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: { callback: function (v) { return money(v); } }
                },
                y1: {
                    beginAtZero: true,
                    position: 'right',
                    grid: { drawOnChartArea: false },
                    ticks: { precision: 0 }
                }
            },
            plugins: {
                tooltip: {
                    callbacks: {
                        label: function (ctx) {
                            if (ctx.dataset.yAxisID === 'y') {
                                return ctx.dataset.label + ': ' + money(ctx.parsed.y);
                            }
                            return ctx.dataset.label + ': ' + ctx.parsed.y;
                        }
                    }
                }
            }
        }
    });

    new Chart(document.getElementById('statusChart'), {
        type: 'doughnut',
        data: {
            labels: ${statusLabels},
            datasets: [{
                data: ${statusData},
                backgroundColor: ['#c8902f', '#2c5d8f', '#3f7d4e', '#b23a2e']
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'bottom' } }
        }
    });

    new Chart(document.getElementById('categoryChart'), {
        type: 'doughnut',
        data: {
            labels: ${categoryLabels},
            datasets: [{
                data: ${categoryData},
                backgroundColor: palette
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'bottom' },
                tooltip: {
                    callbacks: {
                        label: function (ctx) { return ctx.label + ': ' + money(ctx.parsed); }
                    }
                }
            }
        }
    });
</script>
<%@include file="/WEB-INF/views/common/footer.jsp"%>

<%@ page language="java" contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="alerts"
       value="${stats.lowStock + stats.expiringSoon + stats.expired}" />

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Admin Dashboard - PharmaCare</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/CSS/styles.css">
</head>

<body>

<div class="layout">

    <!-- ================= SIDEBAR MENU ================= -->
    <aside class="sidebar">

        <!-- 1. website name -->
        <h2>&#10010; PharmaCare</h2>

        <!-- 2. navigation (current page in bold) -->
        <nav>
            <a href="${pageContext.request.contextPath}/medicines/dashboard">
                <b>&#9635; Dashboard</b>
            </a>

            <a href="${pageContext.request.contextPath}/medicines/list">
                &#9776; Medicine Inventory
            </a>

            <a href="${pageContext.request.contextPath}/medicines/new">
                &#43; Add Medicine
            </a>
        </nav>

        <!-- 3. flexible spacer: pushes Logout to the bottom -->
        <div class="main-content" aria-hidden="true"></div>

        <!-- 4. logout -->
        <form method="post"
              action="${pageContext.request.contextPath}/logout">

            <button type="submit" class="logout-btn">
                &#8617; Logout
            </button>

        </form>

    </aside>

    <main class="main-content">

        <!-- ================= ADMIN DASHBOARD ================= -->
        <header class="topbar">

            <div>
                <h1>Admin Dashboard</h1>
                <span>Inventory control centre</span>
            </div>

            <div>
                <span>Signed in as</span>
                <h2><c:out value="${sessionScope.fullname}" /></h2>
                <span class="badge badge-ok">
                    <c:out value="${sessionScope.role}" />
                </span>
            </div>

        </header>

        <!-- ROW 1: stock status | next action -->
        <div class="stats-grid">

            <article class="stat-card ${alerts == 0 ? '' : 'danger'}">
                <h3>Stock status</h3>
                <c:choose>
                    <c:when test="${alerts == 0}">
                        <h2>All clear</h2>
                        <span class="badge badge-ok">No inventory alerts</span>
                    </c:when>
                    <c:otherwise>
                        <h2><c:out value="${alerts}" /> alerts</h2>
                        <span class="badge badge-danger">Need attention</span>
                    </c:otherwise>
                </c:choose>
            </article>

            <article class="stat-card soon">
                <h3>Next action</h3>
                <c:choose>
                    <c:when test="${stats.expired > 0}">
                        <h2>Remove expired medicines</h2>
                        <span class="badge badge-danger">Most urgent</span>
                    </c:when>
                    <c:when test="${stats.expiringSoon > 0}">
                        <h2>Review upcoming expiries</h2>
                        <span class="badge badge-soon">Within 30 days</span>
                    </c:when>
                    <c:when test="${stats.lowStock > 0}">
                        <h2>Reorder low-stock medicines</h2>
                        <span class="badge badge-warn">Running low</span>
                    </c:when>
                    <c:otherwise>
                        <h2>Nothing to do</h2>
                        <span class="badge badge-ok">Inventory is healthy</span>
                    </c:otherwise>
                </c:choose>
            </article>

        </div>
        <!-- ROW 2: inventory statistics -->
        <div class="stats-grid">

            <article class="stat-card">
                <h3>Total Medicines</h3>
                <h1><c:out value="${stats.total}" /></h1>
                <span class="badge badge-ok">Inventory records</span>
            </article>

            <article class="stat-card warn">
                <h3>Low Stock</h3>
                <h1><c:out value="${stats.lowStock}" /></h1>
                <span class="badge badge-warn">Reorder required</span>
            </article>

            <article class="stat-card soon">
                <h3>Expiring Soon</h3>
                <h1><c:out value="${stats.expiringSoon}" /></h1>
                <span class="badge badge-soon">Within 30 days</span>
            </article>

            <article class="stat-card danger">
                <h3>Expired</h3>
                <h1><c:out value="${stats.expired}" /></h1>
                <span class="badge badge-danger">Review required</span>
            </article>

        </div>

        <!-- ROW 3: live list of medicines that need attention -->
        <div class="stats-grid">
            <section class="content-card">

                <div class="table-header">
                    <h2>Needs Attention</h2>
                    <span>Medicines that are expired, expiring or low on stock</span>
                </div>

                <div class="table-wrapper">
                    <table>
                        <thead>
                            <tr>
                                <th>Medicine</th>
                                <th>Manufacturer</th>
                                <th>Stock</th>
                                <th>Expiry Date</th>
                                <th>Alert</th>
                            </tr>
                        </thead>

                        <tbody>

                            <c:forEach var="m" items="${medicines}">
                                <c:if test="${m.expired or m.expiringSoon or m.lowStock}">
                                    <tr class="${m.expired ? 'row-expired' : ''}">
                                        <td><c:out value="${m.name}" /></td>
                                        <td><c:out value="${m.manufacturer}" /></td>
                                        <td><c:out value="${m.stockQuantity}" /></td>
                                        <td><c:out value="${m.expiryDate}" /></td>
                                        <td>
                                            <c:if test="${m.expired}">
                                                <span class="badge badge-danger">Expired</span>
                                            </c:if>
                                            <c:if test="${m.expiringSoon}">
                                                <span class="badge badge-soon">Expiring soon</span>
                                            </c:if>
                                            <c:if test="${m.lowStock}">
                                                <span class="badge badge-warn">Low stock</span>
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:if>
                            </c:forEach>

                            <c:if test="${alerts == 0}">
                                <tr>
                                    <td colspan="5">All clear. Nothing needs your attention.</td>
                                </tr>
                            </c:if>

                        </tbody>
                    </table>
                </div>

            </section>
        </div>

        <!-- ROW 4: today's checklist as three steps -->
        <section class="content-card">

            <div class="table-header">
                <h2>Today's Checklist</h2>
                <span>Work through the steps from left to right</span>
            </div>

            <div class="grid-3">

                <article class="stat-card danger">
                    <h3>Step 1</h3>
                    <h2>Remove expired medicines</h2>
                    <c:choose>
                        <c:when test="${stats.expired > 0}">
                            <span class="badge badge-danger">
                                <c:out value="${stats.expired}" /> pending
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-ok">Done</span>
                        </c:otherwise>
                    </c:choose>
                </article>

                <article class="stat-card soon">
                    <h3>Step 2</h3>
                    <h2>Review upcoming expiries</h2>
                    <c:choose>
                        <c:when test="${stats.expiringSoon > 0}">
                            <span class="badge badge-soon">
                                <c:out value="${stats.expiringSoon}" /> pending
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-ok">Done</span>
                        </c:otherwise>
                    </c:choose>
                </article>

                <article class="stat-card warn">
                    <h3>Step 3</h3>
                    <h2>Reorder low-stock medicines</h2>
                    <c:choose>
                        <c:when test="${stats.lowStock > 0}">
                            <span class="badge badge-warn">
                                <c:out value="${stats.lowStock}" /> pending
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-ok">Done</span>
                        </c:otherwise>
                    </c:choose>
                </article>

            </div>

        </section>

    </main>

</div>

</body>
</html>

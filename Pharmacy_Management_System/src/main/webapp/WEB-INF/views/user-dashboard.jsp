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

    <title>My Dashboard - PharmaCare</title>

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
            <a href="${pageContext.request.contextPath}/medicines/user-dashboard">
                <b>&#9635; My Dashboard</b>
            </a>

            <a href="${pageContext.request.contextPath}/medicines/list">
                &#9776; Browse Medicines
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

        <!-- ================= USER DASHBOARD ================= -->
        <header class="topbar">

            <div>
                <h1>My Dashboard</h1>
                <span>Medicines available at the pharmacy</span>
            </div>

            <div>
                <span>Signed in as</span>
                <h2><c:out value="${sessionScope.fullname}" /></h2>
                <span class="badge badge-ok">
                    <c:out value="${sessionScope.role}" />
                </span>
            </div>

        </header>

        <!-- ROW 1: stock status | access level -->
        <div class="stats-grid">

            <article class="stat-card ${alerts == 0 ? '' : 'warn'}">
                <h3>Stock status</h3>
                <c:choose>
                    <c:when test="${alerts == 0}">
                        <h2>All good</h2>
                        <span class="badge badge-ok">No stock alerts</span>
                    </c:when>
                    <c:otherwise>
                        <h2><c:out value="${alerts}" /> alerts</h2>
                        <span class="badge badge-warn">See the catalogue below</span>
                    </c:otherwise>
                </c:choose>
            </article>

            <article class="stat-card soon">
                <h3>Your access</h3>
                <h2>View only</h2>
                <span class="badge badge-soon">Changes are made by the admin</span>
            </article>

        </div>
        <!-- ROW 2: inventory statistics -->
        <div class="stats-grid">

            <article class="stat-card">
                <h3>Total Medicines</h3>
                <h1><c:out value="${stats.total}" /></h1>
                <span class="badge badge-ok">Listed</span>
            </article>

            <article class="stat-card warn">
                <h3>Low Stock</h3>
                <h1><c:out value="${stats.lowStock}" /></h1>
                <span class="badge badge-warn">Fewer than 10</span>
            </article>

            <article class="stat-card soon">
                <h3>Expiring Soon</h3>
                <h1><c:out value="${stats.expiringSoon}" /></h1>
                <span class="badge badge-soon">Within 30 days</span>
            </article>

            <article class="stat-card danger">
                <h3>Expired</h3>
                <h1><c:out value="${stats.expired}" /></h1>
                <span class="badge badge-danger">Not for sale</span>
            </article>

        </div>

        <!-- ROW 3: the full medicine list, read only -->
        <section class="content-card">

            <div class="table-header">
                <h2>Medicine Catalogue</h2>
                <span>Provided by the pharmacy admin</span>
            </div>

            <input type="text" id="searchInput" class="search-input"
                   placeholder="Search by name or manufacturer...">

            <div class="table-wrapper">
                <table id="medicineTable">

                    <thead>
                        <tr>
                            <th>Medicine</th>
                            <th>Manufacturer</th>
                            <th>Price (&#8377;)</th>
                            <th>Stock</th>
                            <th>Expiry Date</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="m" items="${medicines}">
                            <tr class="${m.expired ? 'row-expired' : ''}">
                                <td><c:out value="${m.name}" /></td>
                                <td><c:out value="${m.manufacturer}" /></td>
                                <td><c:out value="${m.price}" /></td>
                                <td><c:out value="${m.stockQuantity}" /></td>
                                <td><c:out value="${m.expiryDate}" /></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${m.expired}">
                                            <span class="badge badge-danger">Expired</span>
                                        </c:when>
                                        <c:when test="${m.expiringSoon}">
                                            <span class="badge badge-soon">Expiring soon</span>
                                        </c:when>
                                    </c:choose>
                                    <c:if test="${m.lowStock}">
                                        <span class="badge badge-warn">Low stock</span>
                                    </c:if>
                                    <c:if test="${not m.expired and not m.expiringSoon and not m.lowStock}">
                                        <span class="badge badge-ok">Available</span>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty medicines}">
                            <tr>
                                <td colspan="6">No medicines have been added yet.</td>
                            </tr>
                        </c:if>

                    </tbody>
                </table>
            </div>

        </section>

    </main>

</div>

<script>
    document.getElementById("searchInput").addEventListener("keyup", function () {
        var value = this.value.toLowerCase();
        document.querySelectorAll("#medicineTable tbody tr").forEach(function (row) {
            row.style.display = row.innerText.toLowerCase().includes(value) ? "" : "none";
        });
    });
</script>

</body>
</html>

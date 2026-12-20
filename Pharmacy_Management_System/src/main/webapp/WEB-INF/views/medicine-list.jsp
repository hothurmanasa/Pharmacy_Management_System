<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Manage Medicines</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/styles.css">
</head>
<body>
<div class="layout">
	<%@ include file="sidebar.jsp"%>

	<main class="main-content">
		<header class="topbar">
			<h2>Medicine Inventory</h2>
			<span>Welcome, <c:out value="${sessionScope.fullname}" /></span>
		</header>

		<div class="content-card">
			<div class="table-header">
				<h2>All Medicines</h2>
				<%-- Admin only: users do not see the Add Medicine button --%>
				<c:if test="${sessionScope.role == 'ADMIN'}">
					<a href="${pageContext.request.contextPath}/medicines/new" class="btn-primary">+ Add Medicine</a>
				</c:if>
			</div>

			<input type="text" id="searchInput" placeholder="Search by name or manufacturer..." class="search-input">

			<div class="table-wrapper">
				<table id="medicineTable">
					<thead>
						<tr>
							<th>ID</th>
							<th>Medicine Name</th>
							<th>Manufacturer</th>
							<th>Price (&#8377;)</th>
							<th>Stock</th>
							<th>Expiry Date</th>
							<th>Status</th>
							<%-- Admin only: users do not see the Actions column --%>
							<c:if test="${sessionScope.role == 'ADMIN'}"><th>Actions</th></c:if>
						</tr>
					</thead>
					<tbody>
						<c:forEach var="m" items="${medicines}">
							<tr class="${m.expired ? 'row-expired' : ''}">
								<td><c:out value="${m.id}" /></td>
								<td><c:out value="${m.name}" /></td>
								<td><c:out value="${m.manufacturer}" /></td>
								<td><c:out value="${m.price}" /></td>
								<td><c:out value="${m.stockQuantity}" /></td>
								<td><c:out value="${m.expiryDate}" /></td>
								<td>
									<c:choose>
										<c:when test="${m.expired}"><span class="badge badge-danger">Expired</span></c:when>
										<c:when test="${m.expiringSoon}"><span class="badge badge-soon">Expiring soon</span></c:when>
									</c:choose>
									<c:if test="${m.lowStock}"><span class="badge badge-warn">Low stock</span></c:if>
									<c:if test="${not m.expired and not m.expiringSoon and not m.lowStock}"><span class="badge badge-ok">OK</span></c:if>
								</td>
								<%-- Admin only: Edit and Delete --%>
								<c:if test="${sessionScope.role == 'ADMIN'}">
								<td class="actions">
									<a class="edit-link" href="${pageContext.request.contextPath}/medicines/edit?id=${m.id}">Edit</a>
									<form action="${pageContext.request.contextPath}/medicines/delete" method="post" class="inline-form"
										onsubmit="return confirm('Delete this medicine permanently?');">
										<input type="hidden" name="id" value="${m.id}">
										<button type="submit" class="delete-btn">Delete</button>
									</form>
								</td>
								</c:if>
							</tr>
						</c:forEach>

						<c:if test="${empty medicines}">
							<tr><td colspan="${sessionScope.role == 'ADMIN' ? 8 : 7}">No medicines found.</td></tr>
						</c:if>
					</tbody>
				</table>
			</div>
		</div>
	</main>
</div>

<script>
	document.getElementById("searchInput").addEventListener("keyup", function() {
		var value = this.value.toLowerCase();
		document.querySelectorAll("#medicineTable tbody tr").forEach(function(row) {
			row.style.display = row.innerText.toLowerCase().includes(value) ? "" : "none";
		});
	});
</script>
</body>
</html>
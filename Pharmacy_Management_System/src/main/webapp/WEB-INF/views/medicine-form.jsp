<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Medicine Form</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/styles.css">
</head>
<body class="auth-body">
	<div class="auth-container">
		<div class="auth-card wide">

			<h2><c:out value="${editing ? 'Edit Medicine' : 'Add Medicine'}" /></h2>

			<c:if test="${not empty error}">
				<div class="error"><c:out value="${error}" /></div>
			</c:if>

			<form action="${pageContext.request.contextPath}/medicines/${editing ? 'update' : 'create'}" method="post">

				<c:if test="${editing}">
					<input type="hidden" name="id" value="${medicine.id}">
				</c:if>

				<label for="name">Medicine Name</label>
				<input id="name" type="text" name="name" value="<c:out value='${medicine.name}'/>" minlength="2" maxlength="120" required>

				<label for="manufacturer">Manufacturer</label>
				<input id="manufacturer" type="text" name="manufacturer" value="<c:out value='${medicine.manufacturer}'/>" minlength="2" maxlength="120" required>

				<div class="grid-3">
					<div>
						<label for="price">Price (&#8377;)</label>
						<input id="price" type="number" name="price" step="0.01" min="0.01"
							value="<c:out value='${medicine.price}'/>" required>
					</div>
					<div>
						<label for="stockQuantity">Stock Quantity</label>
						<input id="stockQuantity" type="number" name="stockQuantity" min="0" step="1"
							value="<c:out value='${medicine.stockQuantity}'/>" required>
					</div>
					<div>
						<label for="expiryDate">Expiry Date</label>
						<input id="expiryDate" type="date" name="expiryDate"
							value="<c:out value='${medicine.expiryDate}'/>" required>
					</div>
				</div>

				<button type="submit" class="btn-primary btn-block">Save Medicine</button>
			</form>

			<a href="${pageContext.request.contextPath}/medicines/list" class="back-link">&larr; Back to Medicines</a>
		</div>
	</div>
</body>
</html>

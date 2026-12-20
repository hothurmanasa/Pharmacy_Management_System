<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Pharmacy Login</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/styles.css">
</head>
<body class="auth-body">
	<div class="auth-container">
		<div class="auth-card">
			<div class="brand-mark">&#10010;</div>
			<h2>Pharmacy Management</h2>
			<p class="subtitle">Sign in with your registered email address</p>

			<c:if test="${param.registered == '1'}">
				<div class="success">Registration successful. Please login.</div>
			</c:if>

			<c:if test="${not empty error}">
				<div class="error"><c:out value="${error}" /></div>
			</c:if>

			<form action="${pageContext.request.contextPath}/login" method="post">
				<label for="email">Email address</label>
				<input id="email" type="email" name="email" value="<c:out value='${email}'/>"
					placeholder="name@example.com" maxlength="100"
					pattern="[A-Za-z0-9]+([._%+\-][A-Za-z0-9]+)*@([A-Za-z0-9]([A-Za-z0-9\-]*[A-Za-z0-9])?\.)+[A-Za-z]{2,}"
					title="Enter a valid email address, for example name@example.com" required>

				<label for="password">Password</label>
				<input id="password" type="password" name="password" placeholder="Enter password" maxlength="100" required>

				<button type="submit" class="btn-primary btn-block">Login</button>
			</form>

			<a href="${pageContext.request.contextPath}/register" class="back-link">New user? Register here</a>
		</div>
	</div>
</body>
</html>

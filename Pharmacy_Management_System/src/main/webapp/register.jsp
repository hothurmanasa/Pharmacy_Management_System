<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Register - Pharmacy</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/styles.css">
</head>
<body class="auth-body">
	<div class="auth-container">
		<div class="auth-card">
			<div class="brand-mark">&#10010;</div>
			<h2>Create Account</h2>
			<p class="subtitle">Register to manage medicine stock</p>

			<c:if test="${not empty error}">
				<div class="error"><c:out value="${error}" /></div>
			</c:if>

			<form action="${pageContext.request.contextPath}/register" method="post">
				<label for="fullname">Full name</label>
				<input id="fullname" type="text" name="fullname" value="<c:out value='${fullname}'/>"
					minlength="3" maxlength="60" pattern="[A-Za-z][A-Za-z .'\-]{2,59}"
					title="3 to 60 letters; spaces, . ' and - are allowed" placeholder="Enter full name" required>

				<label for="email">Email address</label>
				<input id="email" type="email" name="email" value="<c:out value='${email}'/>"
					placeholder="you@example.com" maxlength="100"
					pattern="[A-Za-z0-9]+([._%+\-][A-Za-z0-9]+)*@([A-Za-z0-9]([A-Za-z0-9\-]*[A-Za-z0-9])?\.)+[A-Za-z]{2,}"
					title="Enter a valid email address, for example name@example.com" required>

				<label for="password">Password</label>
				<input id="password" type="password" name="password" minlength="8"
					placeholder="Minimum 8 characters" required>

				<label for="confirmPassword">Confirm password</label>
				<input id="confirmPassword" type="password" name="confirmPassword" minlength="8"
					placeholder="Re-enter password" required>

				<button type="submit" class="btn-primary btn-block">Register</button>
			</form>

			<a href="${pageContext.request.contextPath}/login.jsp" class="back-link">Already have an account? Login</a>
		</div>
	</div>
</body>
</html>

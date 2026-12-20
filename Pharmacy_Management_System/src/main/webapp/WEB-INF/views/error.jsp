<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Error</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/CSS/styles.css">
</head>
<body class="auth-body">
	<div class="auth-container">
		<div class="auth-card">
			<h2>Something went wrong</h2>
			<div class="error"><c:out value="${error}" /></div>
			<a href="${pageContext.request.contextPath}/medicines/list" class="btn-primary btn-block center">Back to Medicines</a>
		</div>
	</div>
</body>
</html>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<aside class="sidebar">
	<h2>&#10010; PharmaCare</h2>
	<a href="${pageContext.request.contextPath}/medicines/dashboard">Dashboard</a>
	<a href="${pageContext.request.contextPath}/medicines/list">Medicines</a>
	<a href="${pageContext.request.contextPath}/medicines/new">Add Medicine</a>
	<form action="${pageContext.request.contextPath}/logout" method="post">
		<button type="submit" class="logout-btn">Logout</button>
	</form>
</aside>
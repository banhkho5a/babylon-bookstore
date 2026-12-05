<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Babylon - Online Book Store</title>
<%@ include file="WEB-INF/views/head.jspf" %>
</head>
<body>
<main class="main health">
<div class="page-head">
<div class="label">Online book store · CS 157A</div>
<h1 class="h1">Babylon</h1>
</div>
<div class="card">
<div>A members-only bookshop. Log in to browse the shelf.</div>
<div class="btn-row">
<a class="btn" href="${pageContext.request.contextPath}/login">Log in</a>
<a class="btn-2" href="${pageContext.request.contextPath}/health">Check the database connection</a>
</div>
</div>
</main>
</body>
</html>

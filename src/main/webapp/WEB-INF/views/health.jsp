<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Health check - Babylon</title>
<%@ include file="head.jspf" %>
</head>
<body>
<main class="main health">
<div class="page-head">
<div class="label">Database</div>
<h1 class="h1">Health check</h1>
</div>
<div class="card">
<c:choose>
<c:when test="${ok}">
<div class="good">Connected to MySQL through JDBC.</div>
<table>
<tr><th>MySQL version</th><td><c:out value="${mysqlVersion}"/></td></tr>
<tr><th>Database</th><td><c:out value="${database}"/></td></tr>
<tr><th>Connected as</th><td><c:out value="${dbUser}"/></td></tr>
<tr><th>JDBC URL</th><td><code><c:out value="${jdbcUrl}"/></code></td></tr>
<tr>
<th>Tables (${tables.size()})</th>
<td>
<c:if test="${empty tables}">None yet. Run db/create_schema.sql once it exists.</c:if>
<c:forEach var="table" items="${tables}" varStatus="row"><c:out value="${table}"/><c:if test="${not row.last}">, </c:if></c:forEach>
</td>
</tr>
</table>
</c:when>
<c:otherwise>
<div class="err" role="alert">Could not connect to the database.</div>
<pre><c:out value="${error}"/></pre>
<div>JDBC URL: <code><c:out value="${jdbcUrl}"/></code></div>
<div class="muted">See the "Run it locally" section of the README.</div>
</c:otherwise>
</c:choose>
<a class="btn-s" style="align-self: flex-start" href="${ctx}/">Back to Babylon</a>
</div>
</main>
</body>
</html>

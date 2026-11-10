<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Babylon - Health check</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="card">
    <h1>Health check</h1>

    <c:choose>
      <c:when test="${ok}">
        <p class="ok">Connected to MySQL through JDBC.</p>
        <table>
          <tr><th>MySQL version</th><td><c:out value="${mysqlVersion}"/></td></tr>
          <tr><th>Database</th><td><c:out value="${database}"/></td></tr>
          <tr><th>Connected as</th><td><c:out value="${dbUser}"/></td></tr>
          <tr><th>JDBC URL</th><td><code><c:out value="${jdbcUrl}"/></code></td></tr>
          <tr>
            <th>Tables (${tables.size()})</th>
            <td>
              <c:if test="${empty tables}">None yet. Run db/01_schema.sql once it exists.</c:if>
              <c:forEach var="t" items="${tables}" varStatus="s">
                <c:out value="${t}"/><c:if test="${not s.last}">, </c:if>
              </c:forEach>
            </td>
          </tr>
        </table>
      </c:when>
      <c:otherwise>
        <p class="err">Could not connect to the database.</p>
        <pre><c:out value="${error}"/></pre>
        <p>JDBC URL: <code><c:out value="${jdbcUrl}"/></code></p>
        <p>See the "Run it locally" section of the README.</p>
      </c:otherwise>
    </c:choose>

    <p><a href="${pageContext.request.contextPath}/">&larr; Home</a></p>
  </main>
</body>
</html>

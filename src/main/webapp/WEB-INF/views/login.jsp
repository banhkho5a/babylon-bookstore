<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Log in - Babylon</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="card narrow">
    <h1>Babylon</h1>
    <p class="muted">Members sign in to browse and order.</p>
    <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>
    <form method="post" action="${pageContext.request.contextPath}/login">
      <label>Email <input type="email" name="email" value="<c:out value='${email}'/>" required></label>
      <label>Password <input type="password" name="password" required></label>
      <button type="submit">Log in</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/register">Create an account</a></p>
    <p class="muted">Sample member: ava.nguyen@example.com / bookstore1</p>
  </main>
</body>
</html>

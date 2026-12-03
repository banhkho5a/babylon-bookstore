<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Register - Babylon</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="card narrow">
    <h1>Create an account</h1>
    <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>
    <form method="post" action="${pageContext.request.contextPath}/register">
      <label>First name <input name="firstName" value="<c:out value='${firstName}'/>" required></label>
      <label>Last name <input name="lastName" value="<c:out value='${lastName}'/>" required></label>
      <label>Address <input name="address" value="<c:out value='${address}'/>" required></label>
      <label>Email <input type="email" name="email" value="<c:out value='${email}'/>" required></label>
      <label>Password <input type="password" name="password" minlength="8" required></label>
      <label>Confirm password <input type="password" name="confirm" minlength="8" required></label>
      <button type="submit">Register</button>
    </form>
    <p><a href="${pageContext.request.contextPath}/login">Already a member? Log in</a></p>
  </main>
</body>
</html>

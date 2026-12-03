<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Profile - Babylon</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="shop">
    <%@ include file="header.jspf" %>
    <h1>Profile</h1>
    <form class="stack" method="post" action="${pageContext.request.contextPath}/profile">
      <label>First name <input name="firstName" value="<c:out value='${sessionScope.member.firstName}'/>" required></label>
      <label>Last name <input name="lastName" value="<c:out value='${sessionScope.member.lastName}'/>" required></label>
      <label>Address <input name="address" value="<c:out value='${sessionScope.member.address}'/>" required></label>
      <label>Email <input value="<c:out value='${sessionScope.member.emailAddress}'/>" disabled></label>
      <button type="submit">Save profile</button>
    </form>
  </main>
</body>
</html>

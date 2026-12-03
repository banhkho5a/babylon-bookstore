<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Reviews - Babylon</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="shop">
    <%@ include file="header.jspf" %>
    <h1>Reviews</h1>
    <p>A review can be written after that book has been delivered.</p>
    <c:choose>
      <c:when test="${empty waiting}">
        <p>No delivered books are waiting for a review.</p>
      </c:when>
      <c:otherwise>
        <ul>
          <c:forEach var="book" items="${waiting}">
            <li><a href="${pageContext.request.contextPath}/book?id=${book.bookId}"><c:out value="${book.title}"/></a></li>
          </c:forEach>
        </ul>
      </c:otherwise>
    </c:choose>
  </main>
</body>
</html>

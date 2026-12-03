<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Catalog - Babylon</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="shop">
    <%@ include file="header.jspf" %>
    <h1>Catalog</h1>
    <form class="search" method="get" action="${pageContext.request.contextPath}/catalog">
      <label>Search by
        <select name="by">
          <option value="title" ${by == 'title' ? 'selected' : ''}>Title</option>
          <option value="author" ${by == 'author' ? 'selected' : ''}>Author</option>
          <option value="genre" ${by == 'genre' ? 'selected' : ''}>Genre</option>
        </select>
      </label>
      <input name="q" value="<c:out value='${q}'/>" placeholder="Leave blank to list every book">
      <button type="submit">Search</button>
    </form>
    <c:choose>
      <c:when test="${empty books}">
        <p>No books matched that search.</p>
      </c:when>
      <c:otherwise>
        <table>
          <tr><th>Title</th><th>Authors</th><th>Genre</th><th>Price</th><th>In stock</th></tr>
          <c:forEach var="book" items="${books}">
            <tr>
              <td><a href="${pageContext.request.contextPath}/book?id=${book.bookId}"><c:out value="${book.title}"/></a></td>
              <td><c:out value="${book.authors}"/></td>
              <td><c:out value="${book.genre}"/></td>
              <td><c:out value="${book.price}"/></td>
              <td><c:out value="${book.inventoryQuantity}"/></td>
            </tr>
          </c:forEach>
        </table>
      </c:otherwise>
    </c:choose>
  </main>
</body>
</html>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title><c:out value="${book.title}"/> - Babylon</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="shop">
    <%@ include file="header.jspf" %>
    <h1><c:out value="${book.title}"/></h1>
    <p class="muted"><c:out value="${book.authors}"/> · <c:out value="${book.genre}"/> · <c:out value="${book.releaseDate}"/></p>
    <p>$<c:out value="${book.price}"/> · <c:out value="${book.inventoryQuantity}"/> in stock
      <c:if test="${book.reviewCount > 0}">
        · <c:out value="${book.averageRating}"/> / 5 from <c:out value="${book.reviewCount}"/>
        <c:out value="${book.reviewCount == 1 ? 'review' : 'reviews'}"/>
      </c:if>
    </p>
    <c:choose>
      <c:when test="${book.inventoryQuantity > 0}">
        <form class="inline" method="post" action="${pageContext.request.contextPath}/cart">
          <input type="hidden" name="action" value="add">
          <input type="hidden" name="bookId" value="${book.bookId}">
          <label>Copies <input type="number" name="quantity" min="1" max="${book.inventoryQuantity}" value="1" required></label>
          <button type="submit">Add to cart</button>
        </form>
      </c:when>
      <c:otherwise><p class="err">Out of stock.</p></c:otherwise>
    </c:choose>

    <h2>Reviews</h2>
    <c:if test="${empty reviews}"><p>No reviews yet.</p></c:if>
    <c:forEach var="review" items="${reviews}">
      <article class="review">
        <p><c:out value="${review.rating}"/> / 5 · <c:out value="${review.postDate}"/>
          <c:if test="${review.userId == sessionScope.member.userId}"> · Your review</c:if>
        </p>
        <p><c:out value="${review.bodyText}"/></p>
      </article>
    </c:forEach>

    <c:if test="${canReview}">
      <h2>Write a review</h2>
      <form class="stack" method="post" action="${pageContext.request.contextPath}/book">
        <input type="hidden" name="action" value="write">
        <input type="hidden" name="id" value="${book.bookId}">
        <label>Rating
          <select name="rating">
            <option value="5">5</option><option value="4">4</option><option value="3">3</option>
            <option value="2">2</option><option value="1">1</option>
          </select>
        </label>
        <label>Review <textarea name="bodyText" required></textarea></label>
        <button type="submit">Post review</button>
      </form>
    </c:if>

    <c:if test="${ownReview != null}">
      <h2>Edit your review</h2>
      <form class="stack" method="post" action="${pageContext.request.contextPath}/book">
        <input type="hidden" name="action" value="edit">
        <input type="hidden" name="id" value="${book.bookId}">
        <input type="hidden" name="reviewId" value="${ownReview.reviewId}">
        <label>Rating
          <select name="rating">
            <c:forEach var="score" begin="1" end="5">
              <option value="${score}" ${ownReview.rating == score ? 'selected' : ''}><c:out value="${score}"/></option>
            </c:forEach>
          </select>
        </label>
        <label>Review <textarea name="bodyText" required><c:out value="${ownReview.bodyText}"/></textarea></label>
        <button type="submit">Save review</button>
      </form>
      <form method="post" action="${pageContext.request.contextPath}/book">
        <input type="hidden" name="action" value="delete">
        <input type="hidden" name="id" value="${book.bookId}">
        <input type="hidden" name="reviewId" value="${ownReview.reviewId}">
        <button class="danger" type="submit">Delete review</button>
      </form>
    </c:if>
  </main>
</body>
</html>

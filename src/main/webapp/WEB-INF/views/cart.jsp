<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Cart - Babylon</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="shop">
    <%@ include file="header.jspf" %>
    <h1>Cart</h1>
    <c:choose>
      <c:when test="${empty lines}">
        <p>Your cart is empty. <a href="${pageContext.request.contextPath}/catalog">Browse the catalog</a>.</p>
      </c:when>
      <c:otherwise>
        <table>
          <tr><th>Book</th><th>Price</th><th>Copies</th><th>Line total</th><th></th></tr>
          <c:forEach var="line" items="${lines}">
            <tr>
              <td><a href="${pageContext.request.contextPath}/book?id=${line.bookId}"><c:out value="${line.title}"/></a></td>
              <td><c:out value="${line.price}"/></td>
              <td>
                <form class="inline" method="post" action="${pageContext.request.contextPath}/cart">
                  <input type="hidden" name="action" value="update">
                  <input type="hidden" name="cartItemId" value="${line.cartItemId}">
                  <input type="number" name="quantity" min="1" value="${line.quantity}" required>
                  <button type="submit">Update</button>
                </form>
              </td>
              <td><c:out value="${line.lineTotal}"/></td>
              <td>
                <form method="post" action="${pageContext.request.contextPath}/cart">
                  <input type="hidden" name="action" value="remove">
                  <input type="hidden" name="cartItemId" value="${line.cartItemId}">
                  <button class="danger" type="submit">Remove</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </table>
        <h2>Checkout</h2>
        <form class="stack" method="post" action="${pageContext.request.contextPath}/orders">
          <input type="hidden" name="action" value="place">
          <label>Payment
            <select name="paymentMethod">
              <option value="card">Card</option>
              <option value="paypal">PayPal</option>
            </select>
          </label>
          <label>Expected arrival <input type="date" name="arrivalDate" value="${defaultArrival}" required></label>
          <button type="submit">Place order</button>
        </form>
      </c:otherwise>
    </c:choose>
  </main>
</body>
</html>

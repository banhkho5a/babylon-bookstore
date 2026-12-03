<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Orders - Babylon</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <main class="shop">
    <%@ include file="header.jspf" %>
    <h1>Orders</h1>
    <c:if test="${empty history}"><p>You have not placed an order yet.</p></c:if>
    <c:forEach var="entry" items="${history}">
      <section class="order">
        <h2>Order <c:out value="${entry.order.orderId}"/></h2>
        <p>
          <c:out value="${entry.order.status}"/>
          · ordered <c:out value="${entry.order.orderDate}"/>
          · arrival <c:out value="${entry.order.arrivalDate}"/>
        </p>
        <c:if test="${entry.payment != null}">
          <p>
            <c:out value="${entry.payment.paymentMethod}"/>
            · <c:out value="${entry.payment.paymentStatus}"/>
            · $<c:out value="${entry.payment.amount}"/>
          </p>
        </c:if>
        <table>
          <tr><th>Book</th><th>Copies</th><th>Price</th><th>Line total</th></tr>
          <c:forEach var="line" items="${entry.lines}">
            <tr>
              <td><a href="${pageContext.request.contextPath}/book?id=${line.bookId}"><c:out value="${line.title}"/></a></td>
              <td><c:out value="${line.quantity}"/></td>
              <td><c:out value="${line.priceAtPurchase}"/></td>
              <td><c:out value="${line.lineTotal}"/></td>
            </tr>
          </c:forEach>
        </table>
        <c:if test="${entry.order.status == 'Placed'}">
          <form method="post" action="${pageContext.request.contextPath}/orders">
            <input type="hidden" name="action" value="cancel">
            <input type="hidden" name="orderId" value="${entry.order.orderId}">
            <button class="danger" type="submit">Cancel order</button>
          </form>
        </c:if>
      </section>
    </c:forEach>
  </main>
</body>
</html>

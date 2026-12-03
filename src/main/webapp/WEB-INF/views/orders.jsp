<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="nav" value="orders"/>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Orders - Babylon</title>
<%@ include file="head.jspf" %>
</head>
<body>
<%@ include file="header.jspf" %>
<main id="page" data-swap class="main main-narrow">
<div class="page-head">
<div class="label">Newest first</div>
<h1 class="h1">Orders</h1>
</div>
<c:if test="${not empty placedOrderId}">
<div class="placed-banner" role="status">
<span class="tick" aria-hidden="true"><t:icon name="check"/></span>
<div class="words"><b>Order ${placedOrderId} is placed.</b>Payment taken. It can be cancelled below until it ships.</div>
<a class="btn-s" href="${ctx}/catalog">Back to the shelf</a>
</div>
</c:if>
<c:choose>
<c:when test="${orderCount == 0}">
<div class="card empty-card">
<h2 class="h2 h2-big">No orders yet.</h2>
<p>When you place an order it shows up here with its status, and you can cancel it until it ships.</p>
<a class="btn" href="${ctx}/catalog">Browse the shelf</a>
</div>
</c:when>
<c:otherwise>
<div class="pill-row" role="group" aria-label="Filter by status">
<c:forEach var="tab" items="${tabs}">
<c:url var="tabUrl" value="/orders"><c:if test="${not empty tab.value}"><c:param name="status" value="${tab.value}"/></c:if></c:url>
<a class="pill clear" href="<c:out value='${tabUrl}'/>" data-live ${tab.selected ? 'aria-current="true"' : ''}><c:out value="${tab.label}"/><span>${tab.count}</span></a>
</c:forEach>
</div>
<c:if test="${empty history}">
<div class="tab-empty"><span>No orders with this status.</span><a class="link-btn" href="${ctx}/orders" data-live>Show all orders</a></div>
</c:if>
<div class="order-list">
<c:forEach var="entry" items="${history}" varStatus="row">
<c:set var="order" value="${entry.order}"/>
<c:set var="state" value="${order.status}"/>
<c:set var="at" value="${state == 'Placed' ? 0 : (state == 'En route' ? 1 : 2)}"/>
<c:set var="key" value="order-${order.orderId}"/>
<details class="order${order.orderId == placedOrderId ? ' fresh' : ''}" ${row.first or order.orderId == placedOrderId ? 'open' : ''}>
<summary>
<span class="id"><b>Order ${order.orderId}</b><span>Placed ${fmt.date(order.orderDate)} · ${fmt.plural(entry.copies, 'copy', 'copies')}</span></span>
<span class="status status-${fmt.slug(state)}"><c:out value="${state}"/></span>
<span class="total">${fmt.money(entry.total)}</span>
<span class="chev" aria-hidden="true"><t:icon name="chev"/></span>
</summary>
<div class="order-body">
<c:if test="${state != 'Cancelled'}">
<div class="track">
<div class="done${at == 0 ? ' now' : ''}">Placed</div>
<div class="${at >= 1 ? 'done' : ''}${at == 1 ? ' now' : ''}">En route</div>
<div class="${at >= 2 ? 'done' : ''}${at == 2 ? ' now' : ''}">Delivered</div>
</div>
</c:if>
<div class="order-when">
<b><c:choose>
<c:when test="${state == 'Delivered'}">Delivered ${fmt.date(order.arrivalDate)}</c:when>
<c:when test="${state == 'Cancelled'}">Cancelled before it shipped</c:when>
<c:otherwise>Arriving ${fmt.date(order.arrivalDate)}</c:otherwise>
</c:choose></b>
<c:if test="${not empty entry.payment}"><span>${fmt.payment(entry.payment.paymentMethod)} · <c:out value="${entry.payment.paymentStatus}"/></span></c:if>
</div>
<div class="order-items">
<c:forEach var="line" items="${entry.lines}">
<div class="order-item">
<div class="art"><t:cover title="${line.title}" authors="${line.authors}" genre="${line.genre}" bookId="${line.bookId}"/></div>
<div class="names"><a class="text-btn" href="${ctx}/book?id=${line.bookId}"><c:out value="${line.title}"/></a><span><c:out value="${line.authors}"/></span></div>
<span class="qty">${line.quantity} × ${fmt.money(line.priceAtPurchase)}</span>
<span class="sum">${fmt.money(line.lineTotal)}</span>
<c:if test="${state == 'Delivered'}">
<c:choose>
<c:when test="${reviewedBooks.contains(line.bookId)}"><a class="btn-s" href="${ctx}/book?id=${line.bookId}&amp;edit=1#reviews">Edit review</a></c:when>
<c:otherwise><a class="btn-s" href="${ctx}/book?id=${line.bookId}#reviews">Write a review</a></c:otherwise>
</c:choose>
</c:if>
</div>
</c:forEach>
</div>
<c:if test="${state == 'Placed'}">
<div class="small-note">Not shipped yet, so it can still be cancelled.</div>
<button type="button" class="btn-d start" data-ask="${key}" data-idle="${key}">Cancel order</button>
<form class="confirm cancel" method="post" action="${ctx}/orders" role="group" aria-label="Confirm cancel" data-asking="${key}" data-live hidden>
<input type="hidden" name="action" value="cancel">
<input type="hidden" name="orderId" value="${order.orderId}">
<input type="hidden" name="back" value="<c:out value='${here}'/>">
<span><b>Cancel order ${order.orderId}?</b> The ${fmt.money(entry.total)} payment is refunded and the copies go back on the shelf.</span>
<button type="submit" class="btn-d">Yes, cancel it</button>
<button type="button" class="btn-s" data-keep="${key}">Keep the order</button>
</form>
</c:if>
<c:if test="${state == 'En route'}">
<div class="small-note">On its way. Shipped orders cannot be cancelled.</div>
</c:if>
</div>
</details>
</c:forEach>
</div>
</c:otherwise>
</c:choose>
</main>
<%@ include file="panels.jspf" %>
</body>
</html>

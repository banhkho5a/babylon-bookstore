<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="nav" value=""/>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Checkout - Babylon</title>
<%@ include file="head.jspf" %>
</head>
<body>
<%@ include file="header.jspf" %>
<main id="page" data-swap class="main">
<c:set var="method" value="${paymentMethod == 'paypal' ? 'paypal' : 'card'}"/>
<div class="back-head">
<a class="btn-s" href="${ctx}/catalog"><t:icon name="left" small="true"/> Keep browsing</a>
<h1 class="h1">Checkout</h1>
</div>
<c:choose>
<c:when test="${empty cartLines}">
<div class="card empty-card">
<h2 class="h2">Your cart is empty.</h2>
<p>Add a book from the shelf and it will be waiting here.</p>
<a class="btn" href="${ctx}/catalog">Browse the shelf</a>
</div>
</c:when>
<c:otherwise>
<form class="checkout" method="post" action="${ctx}/orders">
<input type="hidden" name="action" value="place">
<div class="checkout-steps">
<section class="card step-card">
<div class="label">1 · Deliver to</div>
<div class="deliver">
<div><b><c:out value="${sessionScope.member.firstName} ${sessionScope.member.lastName}"/></b><span class="muted"><c:out value="${sessionScope.member.address}"/></span></div>
<a class="btn-s" href="${ctx}/profile">Change address</a>
</div>
</section>
<section class="card step-card">
<div id="pay-label" class="label">2 · Pay with</div>
<div class="pay-row" role="radiogroup" aria-labelledby="pay-label">
<label class="pay">
<input type="radio" name="paymentMethod" value="card" ${method == 'card' ? 'checked' : ''}>
<span class="dot" aria-hidden="true"></span>
<span class="words"><b>Card</b><span>Charged when you place the order</span></span>
</label>
<label class="pay">
<input type="radio" name="paymentMethod" value="paypal" ${method == 'paypal' ? 'checked' : ''}>
<span class="dot" aria-hidden="true"></span>
<span class="words"><b>PayPal</b><span>Paid from your PayPal balance</span></span>
</label>
</div>
</section>
<section class="card step-card">
<label for="co-arrival" class="label">3 · Expected arrival</label>
<input id="co-arrival" class="input" style="max-width: 280px" type="date" name="arrivalDate" min="${today}" value="<c:out value='${empty arrivalDate ? defaultArrival : arrivalDate}'/>" required data-arrival>
<div class="small-note">A week from today unless you pick another day. It must be today or later.</div>
</section>
</div>

<aside class="card summary" aria-label="Order summary">
<h2 class="h2">Your order</h2>
<div class="summary-lines">
<c:forEach var="line" items="${cartLines}">
<div><span>${line.quantity} × <c:out value="${line.title}"/></span><span>${fmt.money(line.lineTotal)}</span></div>
</c:forEach>
</div>
<div class="total-row"><b>Total</b><span>${fmt.money(cartTotal)}</span></div>
<c:if test="${not empty checkoutError}">
<div class="err" role="alert"><c:out value="${checkoutError}"/></div>
</c:if>
<button type="submit" class="btn btn-xl">Place order · ${fmt.money(cartTotal)}</button>
<div class="summary-foot"><span>Arriving <span data-arrival-text>${empty arrivalDate ? fmt.date(defaultArrival) : arrivalDate}</span>. You can cancel until it ships.</span><a class="link-btn" href="${ctx}/cart" data-open-cart>Edit cart</a></div>
</aside>
</form>
</c:otherwise>
</c:choose>
</main>
<%@ include file="panels.jspf" %>
</body>
</html>

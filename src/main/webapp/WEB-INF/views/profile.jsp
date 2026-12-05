<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="nav" value=""/>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Profile - Babylon</title>
<%@ include file="head.jspf" %>
</head>
<body>
<%@ include file="header.jspf" %>
<main id="page" data-swap class="main main-narrow">
<div class="page-head">
<div class="label">Your profile</div>
<h1 class="h1">Hello, <c:out value="${sessionScope.member.firstName}"/>.</h1>
</div>
<div class="stats">
<a class="card stat" href="${ctx}/orders"><b>${orderCount}</b><span>Orders</span></a>
<a class="card stat" href="${ctx}/reviews"><b>${reviewCount}</b><span>Reviews written</span></a>
<a class="card stat" href="${ctx}/cart" data-open-cart><b>${cartCount}</b><span>Copies in your cart</span></a>
</div>
<form class="card profile-form" method="post" action="${ctx}/profile">
<h2 class="h2">Your details</h2>
<c:if test="${not empty profileError}">
<div class="err" role="alert"><c:out value="${profileError}"/></div>
</c:if>
<div class="field-row wide">
<div class="field">
<label for="pf-first" class="label">First name</label>
<input id="pf-first" class="input" name="firstName" value="<c:out value='${firstName}'/>" autocomplete="given-name">
</div>
<div class="field">
<label for="pf-last" class="label">Last name</label>
<input id="pf-last" class="input" name="lastName" value="<c:out value='${lastName}'/>" autocomplete="family-name">
</div>
</div>
<div class="field">
<label for="pf-address" class="label">Delivery address</label>
<input id="pf-address" class="input" name="address" value="<c:out value='${address}'/>" autocomplete="street-address">
</div>
<div class="email-line">
<div class="label">Email (used to log in, cannot be changed here)</div>
<div class="mono"><c:out value="${sessionScope.member.emailAddress}"/></div>
</div>
<div class="btn-row">
<button type="submit" class="btn">Save changes</button>
<a class="btn-2" href="${ctx}/logout">Log out</a>
</div>
</form>
</main>
<%@ include file="panels.jspf" %>
</body>
</html>

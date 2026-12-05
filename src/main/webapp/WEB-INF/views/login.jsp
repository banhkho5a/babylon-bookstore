<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Log in - Babylon</title>
<%@ include file="head.jspf" %>
</head>
<body>
<div class="guest">
<div class="guest-wall">
<div class="guest-covers" aria-hidden="true">
<c:forEach var="book" items="${wall}">
<div><t:cover title="${book.title}" authors="${book.authors}" genre="${book.genre}" bookId="${book.bookId}"/></div>
</c:forEach>
</div>
<div class="guest-fade">
<div class="guest-brand"><svg aria-hidden="true" width="60" height="52" viewBox="0 0 30 26" fill="#16663A"><rect x="10" y="0" width="10" height="6" rx="1"></rect><rect x="5" y="10" width="20" height="6" rx="1"></rect><rect x="0" y="20" width="30" height="6" rx="1"></rect></svg><span>Babylon</span></div>
<p><c:out value="Browse the whole shelf. Log in to buy.${empty titleCount ? '' : ' '.concat(titleCount).concat(' titles across ').concat(genreCount).concat(' genres.')}"/></p>
</div>
</div>
<main class="guest-main">
<c:url var="otherUrl" value="/register"><c:param name="next" value="${next}"/></c:url>
<form class="guest-form" method="post" action="${ctx}/login">
<input type="hidden" name="next" value="<c:out value='${next}'/>">
<div class="head">
<div class="label">Member login</div>
<h1 class="h1 h1-form">Welcome back.</h1>
</div>
<c:if test="${not empty error}">
<div class="err" role="alert"><c:out value="${error}"/></div>
</c:if>
<div class="field">
<label for="lg-email" class="label">Email</label>
<input id="lg-email" class="input" type="email" name="email" value="<c:out value='${email}'/>" autocomplete="username" required>
</div>
<div class="field">
<label for="lg-pw" class="label">Password</label>
<div class="pw-wrap">
<input id="lg-pw" class="input" type="password" name="password" placeholder="Your password" autocomplete="current-password" required>
<button type="button" class="pw-toggle" data-pw-toggle="lg-pw">Show</button>
</div>
</div>
<button type="submit" class="btn btn-tall">Log in <t:icon name="right"/></button>
<div class="guest-switch"><span>New to Babylon?</span><a class="link-btn" href="<c:out value='${otherUrl}'/>">Create an account</a></div>
<div class="guest-switch"><span>Just looking?</span><a class="link-btn" href="${ctx}/catalog">Browse the shelf</a></div>
</form>
</main>
</div>
<script src="${ctx}/js/app.js?v=2" defer></script>
</body>
</html>

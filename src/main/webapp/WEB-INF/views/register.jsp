<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Register - Babylon</title>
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
<c:url var="otherUrl" value="/login"><c:param name="next" value="${next}"/></c:url>
<form class="guest-form wide" method="post" action="${ctx}/register">
<input type="hidden" name="next" value="<c:out value='${next}'/>">
<div class="head">
<div class="label">Join the shelf</div>
<h1 class="h1 h1-form">Create your account.</h1>
</div>
<c:if test="${not empty error}">
<div class="err" role="alert"><c:out value="${error}"/></div>
</c:if>
<div class="field-row">
<div class="field">
<label for="rg-first" class="label">First name</label>
<input id="rg-first" class="input" name="firstName" value="<c:out value='${firstName}'/>" autocomplete="given-name" required>
</div>
<div class="field">
<label for="rg-last" class="label">Last name</label>
<input id="rg-last" class="input" name="lastName" value="<c:out value='${lastName}'/>" autocomplete="family-name" required>
</div>
</div>
<div class="field">
<label for="rg-address" class="label">Delivery address</label>
<input id="rg-address" class="input" name="address" value="<c:out value='${address}'/>" placeholder="Street, city, state, ZIP" autocomplete="street-address" required>
</div>
<div class="field">
<label for="rg-email" class="label">Email</label>
<input id="rg-email" class="input" type="email" name="email" value="<c:out value='${email}'/>" autocomplete="username" required>
</div>
<div class="field" style="gap: 8px">
<label for="rg-pw" class="label">Password</label>
<input id="rg-pw" class="input" type="password" name="password" minlength="8" autocomplete="new-password" required data-meter-input>
<div class="meter-row">
<div class="meter" aria-hidden="true" data-meter><i></i><i></i><i></i><i></i></div>
<span class="meter-text" aria-live="polite" data-meter-text>At least 8 characters</span>
</div>
</div>
<div class="field">
<label for="rg-confirm" class="label">Confirm password</label>
<input id="rg-confirm" class="input" type="password" name="confirm" minlength="8" autocomplete="new-password" required data-confirm-input>
<div class="hint-ok" data-confirm-ok hidden><t:icon name="check" small="true"/> The passwords match</div>
<div class="hint-bad" data-confirm-bad hidden>The two passwords do not match yet</div>
</div>
<button type="submit" class="btn btn-tall">Create account <t:icon name="right"/></button>
<div class="guest-switch"><span>Already a member?</span><a class="link-btn" href="<c:out value='${otherUrl}'/>">Log in</a></div>
<div class="guest-switch"><span>Just looking?</span><a class="link-btn" href="${ctx}/catalog">Browse the shelf</a></div>
</form>
</main>
</div>
<script src="${ctx}/js/app.js?v=2" defer></script>
</body>
</html>

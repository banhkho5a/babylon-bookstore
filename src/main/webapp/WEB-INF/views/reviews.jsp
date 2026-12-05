<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="nav" value="reviews"/>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Reviews - Babylon</title>
<%@ include file="head.jspf" %>
</head>
<body>
<%@ include file="header.jspf" %>
<main id="page" data-swap class="main main-narrow">
<div class="page-head">
<div class="label">${fmt.plural(mine.size(), 'review', 'reviews')}</div>
<h1 class="h1">Reviews</h1>
</div>
<section class="section" aria-label="Waiting for your review">
<h2 class="h2">Waiting for your review</h2>
<c:if test="${empty waiting and not empty mine}">
<div class="dashed caught-up"><span aria-hidden="true"><t:icon name="check"/></span>You are all caught up. Every delivered book has your review.</div>
</c:if>
<c:if test="${not empty waiting}">
<div class="stack-12">
<c:forEach var="book" items="${waiting}">
<article class="card waiting">
<div class="art"><t:cover title="${book.title}" authors="${book.authors}" genre="${book.genre}" bookId="${book.bookId}"/></div>
<div class="names"><a class="text-btn" href="${ctx}/book?id=${book.bookId}#reviews"><c:out value="${book.title}"/></a><span>Delivered ${fmt.date(book.deliveredDate)}</span></div>
<div class="rate-links" role="group" aria-label="Rate <c:out value='${book.title}'/>">
<c:forEach var="i" begin="1" end="5">
<a href="${ctx}/book?id=${book.bookId}&amp;rating=${i}#reviews" aria-label="<c:out value='Rate ${book.title}: ${i} out of 5'/>"><t:star size="26"/></a>
</c:forEach>
</div>
</article>
</c:forEach>
</div>
</c:if>
</section>
<section class="section" aria-label="Your reviews">
<h2 class="h2">Your reviews</h2>
<c:if test="${empty mine}">
<div class="dashed">Nothing here yet. You can review a book after it has been delivered.</div>
</c:if>
<c:if test="${not empty mine}">
<div class="stack-12">
<c:forEach var="review" items="${mine}">
<c:set var="key" value="review-${review.reviewId}"/>
<article class="card mine">
<div class="art"><t:cover title="${review.title}" authors="${review.authors}" genre="${review.genre}" bookId="${review.bookId}"/></div>
<div class="body">
<div class="top"><a class="text-btn" href="${ctx}/book?id=${review.bookId}"><c:out value="${review.title}"/></a><span>${fmt.date(review.postDate)}</span></div>
<t:stars filled="${review.rating}" label="${review.rating} out of 5"/>
<p><c:out value="${review.bodyText}"/></p>
<div class="btn-row tight" data-idle="${key}">
<a class="btn-s" href="${ctx}/book?id=${review.bookId}&amp;edit=1#reviews">Edit</a>
<button type="button" class="btn-s" data-ask="${key}"><t:icon name="trash" small="true"/> Delete</button>
</div>
<form class="confirm" method="post" action="${ctx}/book" role="group" aria-label="Confirm delete" data-asking="${key}" data-live hidden>
<input type="hidden" name="action" value="delete">
<input type="hidden" name="id" value="${review.bookId}">
<input type="hidden" name="reviewId" value="${review.reviewId}">
<input type="hidden" name="back" value="/reviews">
<span>Delete this review? It cannot be brought back.</span>
<button type="submit" class="btn-d">Yes, delete it</button>
<button type="button" class="btn-s" data-keep="${key}">Keep it</button>
</form>
</div>
</article>
</c:forEach>
</div>
</c:if>
</section>
</main>
<%@ include file="panels.jspf" %>
</body>
</html>

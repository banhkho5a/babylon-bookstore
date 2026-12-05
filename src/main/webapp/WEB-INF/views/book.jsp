<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="nav" value="shelf"/>
<!DOCTYPE html>
<html lang="en">
<head>
<title><c:out value="${book.title}"/> - Babylon</title>
<%@ include file="head.jspf" %>
</head>
<body>
<%@ include file="header.jspf" %>
<main id="page" data-swap class="main" style="gap: 48px">
<c:set var="rated" value="${book.reviewCount > 0}"/>
<c:set var="countText" value="${fmt.plural(book.reviewCount, 'review', 'reviews')}"/>
<div class="book-top">
<a class="btn-s" style="align-self: flex-start" href="${ctx}/catalog"><t:icon name="left" small="true"/> Back to the shelf</a>
<div class="book-hero">
<div class="art"><t:cover title="${book.title}" authors="${book.authors}" genre="${book.genre}" bookId="${book.bookId}"/></div>
<div class="facts">
<div class="book-meta">
<c:url var="genreUrl" value="/catalog"><c:param name="genre" value="${book.genre}"/></c:url>
<a class="genre-link" href="<c:out value='${genreUrl}'/>">More in <c:out value="${book.genre}"/></a>
<span>Released ${fmt.date(book.releaseDate)}</span>
</div>
<h1 class="h1"><c:out value="${book.title}"/></h1>
<div class="book-authors"><c:out value="${book.authors}"/></div>
<a class="rating-link" href="#reviews"><t:stars filled="${fmt.stars(book.averageRating)}" size="20" label="${rated ? fmt.average(book.averageRating).concat(' out of 5') : 'No reviews yet'}"/><b>${fmt.average(book.averageRating)}</b><u>${countText}</u></a>
<div class="big-price">${fmt.money(book.price)}</div>
<t:buybox book="${book}"/>
</div>
</div>
</div>

<section id="reviews" class="reviews" aria-label="Reviews">
<h2 class="h2 h2-big">Reviews</h2>
<div class="reviews-body">
<div class="card score-card">
<div class="score-top"><b>${fmt.average(book.averageRating)}</b><span>${countText}</span></div>
<div class="spread">
<c:forEach var="row" items="${spread}">
<div><span class="n">${row.stars}</span><div class="bar" aria-hidden="true"><i style="width: ${row.width}%"></i></div><span class="c">${row.count}</span></div>
</c:forEach>
</div>
</div>

<div class="review-list">
<c:if test="${guest}">
<div class="dashed"><a class="link-btn" href="<c:out value='${loginUrl}'/>">Log in</a> to review a book you have received.</div>
</c:if>
<c:if test="${not guest and not canReview and empty ownReview}">
<div class="dashed">You can review a book after it has been delivered.</div>
</c:if>

<c:if test="${canReview or editing}">
<c:set var="draftStars" value="${not empty reviewError ? draftRating : startRating}"/>
<form id="review-form" class="review-form" method="post" action="${ctx}/book">
<input type="hidden" name="action" value="${empty ownReview ? 'write' : 'edit'}">
<input type="hidden" name="id" value="${book.bookId}">
<c:if test="${not empty ownReview}"><input type="hidden" name="reviewId" value="${ownReview.reviewId}"></c:if>
<h3 class="h2">${empty ownReview ? 'Write a review' : 'Edit your review'}</h3>
<c:if test="${not empty reviewError}">
<div class="err" role="alert"><c:out value="${reviewError}"/></div>
</c:if>
<div class="rate-row">
<div class="star-pick" role="radiogroup" aria-label="Your rating">
<c:forEach var="i" begin="1" end="5">
<c:set var="n" value="${6 - i}"/>
<input type="radio" id="rate-${n}" name="rating" value="${n}" ${draftStars == n ? 'checked' : ''}>
<label for="rate-${n}" aria-label="${n}${n == 1 ? ' star' : ' stars'}"><t:star size="30"/></label>
</c:forEach>
</div>
<span aria-live="polite" data-rating-text>${draftStars > 0 ? draftStars : ''}${draftStars > 0 ? ' of 5' : 'Pick a rating'}</span>
</div>
<div class="field">
<label for="rv-text" class="label">Your review</label>
<textarea id="rv-text" class="input" name="bodyText" rows="4" placeholder="What stayed with you?"><c:out value="${not empty reviewError ? draftText : startText}"/></textarea>
</div>
<div class="btn-row">
<button type="submit" class="btn">${empty ownReview ? 'Post review' : 'Save review'}</button>
<c:if test="${not empty ownReview}">
<a class="btn-2" href="${ctx}/book?id=${book.bookId}#reviews">Keep the old one</a>
</c:if>
</div>
</form>
</c:if>

<c:forEach var="review" items="${reviews}">
<c:set var="own" value="${not guest and review.userId == sessionScope.member.userId}"/>
<article class="review${own ? ' own' : ''}">
<div class="top">
<t:stars filled="${review.rating}" label="${review.rating} out of 5"/>
<span class="who">${own ? 'Your review' : 'Verified purchase'} · ${fmt.date(review.postDate)}</span>
</div>
<p><c:out value="${review.bodyText}"/></p>
<c:if test="${own and not editing}">
<div class="btn-row tight" data-idle="review">
<a class="btn-s" href="${ctx}/book?id=${book.bookId}&amp;edit=1#reviews">Edit</a>
<button type="button" class="btn-s" data-ask="review"><t:icon name="trash" small="true"/> Delete</button>
</div>
<form class="confirm" method="post" action="${ctx}/book" role="group" aria-label="Confirm delete" data-asking="review" hidden>
<input type="hidden" name="action" value="delete">
<input type="hidden" name="id" value="${book.bookId}">
<input type="hidden" name="reviewId" value="${review.reviewId}">
<span>Delete this review? It cannot be brought back.</span>
<button type="submit" class="btn-d">Yes, delete it</button>
<button type="button" class="btn-s" data-keep="review">Keep it</button>
</form>
</c:if>
</article>
</c:forEach>
</div>
</div>
</section>
</main>
<%@ include file="panels.jspf" %>
</body>
</html>

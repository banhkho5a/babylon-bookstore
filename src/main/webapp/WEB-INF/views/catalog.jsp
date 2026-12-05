<%@ page contentType="text/html;charset=UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="nav" value="shelf"/>
<!DOCTYPE html>
<html lang="en">
<head>
<title>Shelf - Babylon</title>
<%@ include file="head.jspf" %>
</head>
<body>
<%@ include file="header.jspf" %>
<main id="page" data-swap class="main">
<c:url var="shelfUrl" value="/catalog">
<c:param name="sort" value="${sort}"/>
<c:if test="${not empty q}"><c:param name="q" value="${q}"/></c:if>
<c:if test="${not empty genre}"><c:param name="genre" value="${genre}"/></c:if>
</c:url>
<c:set var="filtered" value="${not empty q or not empty genre}"/>
<div class="page-head">
<div class="label">The shelf</div>
<h1 class="h1"><c:out value="${guest ? 'What next?' : 'What next, '.concat(sessionScope.member.firstName).concat('?')}"/></h1>
</div>
<form class="shelf-tools" method="get" action="${ctx}/catalog" role="search" data-shelf-form>
<input type="hidden" name="genre" value="<c:out value='${genre}'/>">
<div class="shelf-search">
<span><t:icon name="search"/></span>
<label for="shelf-q" class="sr-only">Search the shelf</label>
<input id="shelf-q" class="input" type="search" name="q" value="<c:out value='${q}'/>" placeholder="Search by title, author or genre" autocomplete="off">
</div>
<div class="shelf-sort">
<label for="shelf-sort" class="sr-only">Sort the shelf</label>
<select id="shelf-sort" class="input" name="sort">
<option value="title" ${sort == 'title' ? 'selected' : ''}>Sort: title, A to Z</option>
<option value="rating" ${sort == 'rating' ? 'selected' : ''}>Sort: highest rated</option>
<option value="low" ${sort == 'low' ? 'selected' : ''}>Sort: price, low to high</option>
<option value="high" ${sort == 'high' ? 'selected' : ''}>Sort: price, high to low</option>
<option value="new" ${sort == 'new' ? 'selected' : ''}>Sort: newest release</option>
</select>
</div>
</form>
<div id="shelf-results" class="shelf-results">
<div class="pill-row" role="group" aria-label="Filter by genre">
<c:forEach var="chip" items="${chips}">
<c:url var="chipUrl" value="/catalog">
<c:param name="sort" value="${sort}"/>
<c:if test="${not empty q}"><c:param name="q" value="${q}"/></c:if>
<c:if test="${not empty chip.value}"><c:param name="genre" value="${chip.value}"/></c:if>
</c:url>
<a class="pill" href="<c:out value='${chipUrl}'/>" data-live ${chip.selected ? 'aria-current="true"' : ''}><c:out value="${chip.label}"/><span>${chip.count}</span></a>
</c:forEach>
</div>
<div class="shelf-count">
<div aria-live="polite">${fmt.plural(books.size(), 'book', 'books')}<c:if test="${filtered}"> of ${totalBooks}</c:if></div>
<c:if test="${filtered}">
<a class="link-btn" href="${ctx}/catalog?sort=${sort}" data-live>Clear search and filter</a>
</c:if>
</div>
<c:choose>
<c:when test="${empty books}">
<div class="card empty-card">
<h2 class="h2 h2-big">
<c:choose>
<c:when test="${not empty q}">Nothing on the shelf matches &ldquo;<c:out value="${q}"/>&rdquo;.</c:when>
<c:otherwise>Nothing on the shelf in <c:out value="${genre}"/> right now.</c:otherwise>
</c:choose>
</h2>
<p>Search looks at titles, authors and genres. Try a shorter word, or clear the filter to see all ${totalBooks} books.</p>
<a class="btn" href="${ctx}/catalog?sort=${sort}" data-live>Show every book</a>
</div>
</c:when>
<c:otherwise>
<div class="shelf-grid">
<c:forEach var="book" items="${books}">
<c:set var="held" value="${cartByBook[book.bookId]}"/>
<article class="book-card">
<a class="cover-link lift" href="<c:out value='${shelfUrl}'/>&amp;quick=${book.bookId}" data-live aria-label="Quick look: <c:out value='${book.title}'/>"><t:cover title="${book.title}" authors="${book.authors}" genre="${book.genre}" bookId="${book.bookId}"/></a>
<div class="names">
<a class="text-btn" href="${ctx}/book?id=${book.bookId}"><c:out value="${book.title}"/></a>
<div><c:out value="${book.authors}"/></div>
</div>
<div class="buy">
<div class="price">
<span>${fmt.money(book.price)}</span>
<span><t:star size="14" on="${book.reviewCount > 0}"/><c:choose><c:when test="${book.reviewCount > 0}">${fmt.average(book.averageRating)} (${book.reviewCount})</c:when><c:otherwise>No reviews yet</c:otherwise></c:choose></span>
</div>
<c:choose>
<c:when test="${not empty held}"><t:cartstep line="${held}"/></c:when>
<c:when test="${book.inventoryQuantity > 0 and guest}">
<a class="add-btn" href="<c:out value='${loginUrl}'/>" aria-label="Log in to add to cart: <c:out value='${book.title}'/>"><t:icon name="plus"/></a>
</c:when>
<c:when test="${book.inventoryQuantity > 0}">
<form method="post" action="${ctx}/cart" data-live>
<input type="hidden" name="action" value="add">
<input type="hidden" name="bookId" value="${book.bookId}">
<input type="hidden" name="quantity" value="1">
<input type="hidden" name="back" value="<c:out value='${here}'/>">
<button type="submit" class="add-btn" data-focus="c-plus-${book.bookId}" aria-label="Add to cart: <c:out value='${book.title}'/>"><t:icon name="plus"/></button>
</form>
</c:when>
<c:otherwise><span class="sold-out">Sold out</span></c:otherwise>
</c:choose>
</div>
<c:if test="${book.inventoryQuantity > 0 and book.inventoryQuantity <= 5}">
<div class="low">Only ${book.inventoryQuantity} left</div>
</c:if>
</article>
</c:forEach>
</div>
</c:otherwise>
</c:choose>
</div>
</main>
<div id="quick-panel" data-swap>
<c:if test="${not empty quickBook and not openCart}">
<c:url var="closeUrl" value="/catalog">
<c:param name="sort" value="${sort}"/>
<c:if test="${not empty q}"><c:param name="q" value="${q}"/></c:if>
<c:if test="${not empty genre}"><c:param name="genre" value="${genre}"/></c:if>
</c:url>
<div class="overlay">
<a class="scrim" href="<c:out value='${closeUrl}'/>" data-live data-close-quick tabindex="-1" aria-label="Close quick look"></a>
<aside class="panel slide" aria-label="Quick look">
<div class="panel-head">
<div class="label">Quick look</div>
<a class="icon-btn" href="<c:out value='${closeUrl}'/>" data-live aria-label="Close quick look"><t:icon name="x"/></a>
</div>
<div class="quick-art"><t:cover title="${quickBook.title}" authors="${quickBook.authors}" genre="${quickBook.genre}" bookId="${quickBook.bookId}"/></div>
<div class="quick-facts">
<div class="meta"><c:out value="${quickBook.genre}"/> · Released ${fmt.date(quickBook.releaseDate)}</div>
<h2 class="h2"><c:out value="${quickBook.title}"/></h2>
<div class="authors"><c:out value="${quickBook.authors}"/></div>
<div class="rating"><t:stars filled="${fmt.stars(quickBook.averageRating)}" label="${quickBook.reviewCount > 0 ? fmt.average(quickBook.averageRating).concat(' out of 5') : 'No reviews yet'}"/><span><c:choose><c:when test="${quickBook.reviewCount > 0}">${fmt.average(quickBook.averageRating)} (${quickBook.reviewCount})</c:when><c:otherwise>No reviews yet</c:otherwise></c:choose></span></div>
</div>
<div class="quick-price">${fmt.money(quickBook.price)}</div>
<t:buybox book="${quickBook}"/>
<a class="btn-2 push" href="${ctx}/book?id=${quickBook.bookId}">Open the full page and reviews <t:icon name="right"/></a>
</aside>
</div>
</c:if>
</div>
<%@ include file="panels.jspf" %>
</body>
</html>

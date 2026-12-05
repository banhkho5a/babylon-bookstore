<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" description="Stock line, quantity picker, and Add to cart for one book. Shared by the book page and the quick look panel." %>
<%@ attribute name="book" required="true" type="com.babylon.model.CatalogBook" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="held" value="${empty cartByBook[book.bookId] ? 0 : cartByBook[book.bookId].quantity}"/>
<c:set var="room" value="${book.inventoryQuantity - held}"/>
<div class="buybox">
<c:choose>
<c:when test="${book.inventoryQuantity <= 0}"><div class="stock out">Out of stock</div></c:when>
<c:when test="${book.inventoryQuantity <= 5}"><div class="stock low">Only ${book.inventoryQuantity} left</div></c:when>
<c:otherwise><div class="stock">${book.inventoryQuantity} in stock</div></c:otherwise>
</c:choose>
<c:if test="${room > 0 and guest}">
<a class="btn" href="<c:out value='${loginUrl}'/>"><t:icon name="bag"/><span>Log in to buy · ${fmt.money(book.price)}</span></a>
<div class="note-quiet">New here? <a class="link-btn" href="<c:out value='${joinUrl}'/>">Create an account</a> and come straight back.</div>
</c:if>
<c:if test="${room > 0 and not guest}">
<form class="buy-row" method="post" action="${pageContext.request.contextPath}/cart" data-live data-buy data-price="${book.price}" data-max="${room}">
<input type="hidden" name="action" value="add">
<input type="hidden" name="bookId" value="${book.bookId}">
<input type="hidden" name="quantity" value="1">
<input type="hidden" name="back" value="<c:out value='${here}'/>">
<div class="stepper">
<button type="button" class="sbtn" data-step="-1" aria-label="One fewer: copy"><t:icon name="minus" small="true"/></button>
<span class="qty" aria-live="polite">1</span>
<button type="button" class="sbtn" data-step="1" aria-label="One more: copy" ${room <= 1 ? 'disabled' : ''}><t:icon name="plus" small="true"/></button>
</div>
<button type="submit" class="btn" data-focus="buy-${book.bookId}"><t:icon name="bag"/><span>Add to cart · <span data-sum>${fmt.money(book.price)}</span></span></button>
</form>
</c:if>
<c:if test="${book.inventoryQuantity > 0 and room <= 0}">
<div class="note-amber">Every copy in stock is already in your cart.</div>
</c:if>
<c:if test="${book.inventoryQuantity <= 0}">
<div class="note-quiet">This title is sold out. It returns when the shelf is restocked.</div>
</c:if>
<c:if test="${held > 0}">
<div class="in-cart"><span>In your cart: ${held}</span><a class="link-btn" href="${pageContext.request.contextPath}/cart" data-open-cart>View cart</a></div>
</c:if>
</div>

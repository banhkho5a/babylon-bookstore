<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" description="Minus, quantity, plus for a book that is already in the cart. Minus at one copy removes the line." %>
<%@ attribute name="line" required="true" type="com.babylon.model.CartLine" %>
<%@ attribute name="panel" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<form class="stepper" method="post" action="${pageContext.request.contextPath}/cart" data-live>
<input type="hidden" name="action" value="update">
<input type="hidden" name="cartItemId" value="${line.cartItemId}">
<input type="hidden" name="back" value="<c:out value='${here}'/>">
<c:if test="${panel}"><input type="hidden" name="panel" value="cart"></c:if>
<button type="submit" class="sbtn" name="quantity" value="${line.quantity - 1}" data-focus="${panel ? 'p' : 'c'}-minus-${line.bookId}" aria-label="One fewer: <c:out value='${line.title}'/>"><t:icon name="minus" small="true"/></button>
<span class="qty" aria-live="polite">${line.quantity}</span>
<button type="submit" class="sbtn" name="quantity" value="${line.quantity + 1}" data-focus="${panel ? 'p' : 'c'}-plus-${line.bookId}" aria-label="One more: <c:out value='${line.title}'/>" ${line.quantity >= line.inventoryQuantity ? 'disabled' : ''}><t:icon name="plus" small="true"/></button>
</form>

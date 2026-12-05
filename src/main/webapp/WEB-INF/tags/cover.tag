<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" description="A book cover drawn in CSS from the title, authors, and genre. The genre picks the colours and the book id picks one of four shapes." %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="authors" required="true" %>
<%@ attribute name="genre" required="true" %>
<%@ attribute name="bookId" required="true" type="java.lang.Integer" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="cover-box" role="img" aria-label="Cover of <c:out value='${title}'/>">
<div class="cover g-${fmt.slug(genre)} v${bookId % 4}">
<div class="cover-genre"><c:out value="${genre}"/></div>
<div class="cover-title"><c:out value="${title}"/></div>
<div class="cover-art" aria-hidden="true"><i></i><i></i><i></i></div>
<div class="cover-author"><c:out value="${authors}"/></div>
</div>
</div>

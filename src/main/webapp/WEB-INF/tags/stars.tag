<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" description="Five stars with the first few filled." %>
<%@ attribute name="filled" required="true" type="java.lang.Integer" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="size" type="java.lang.Integer" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<span class="stars" role="img" aria-label="<c:out value='${label}'/>"><c:forEach var="i" begin="1" end="5"><t:star size="${empty size ? 16 : size}" on="${i <= filled}"/></c:forEach></span>

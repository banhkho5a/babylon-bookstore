<%@ tag pageEncoding="UTF-8" body-content="empty" trimDirectiveWhitespaces="true" description="One star. Colour comes from the stylesheet." %>
<%@ attribute name="size" required="true" type="java.lang.Integer" %>
<%@ attribute name="on" type="java.lang.Boolean" %>
<svg aria-hidden="true" class="star${on ? ' on' : ''}" width="${size}" height="${size}" viewBox="0 0 24 24"><path d="M12 3l2.7 5.6 6.1.8-4.5 4.3 1.1 6.1L12 16.9 6.6 19.8l1.1-6.1L3.2 9.4l6.1-.8L12 3z"></path></svg>


<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.clipart.model.ClipArt" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>

<div id="clipart-area">

<%
    List<ClipArt> clipArts =
        (List<ClipArt>) request.getAttribute("clipArts");

    if (clipArts != null) {
%>

    <div class="clipart-grid">

    <%
        for (ClipArt clipArt : clipArts) {
    %>

        <div class="clipart-item">

            <a href="<%= request.getContextPath() %>/clipart/detail?idx=<%= clipArt.getIdx() %>">

                <img src="<%= request.getContextPath() %>/clipart/image?file=<%= HtmlEscapeUtil.escape(java.net.URLEncoder.encode(clipArt.getSavedFileName(), java.nio.charset.StandardCharsets.UTF_8)) %>"
                     width="200"
                     alt="클립아트 이미지">

            </a>

            <p><%= HtmlEscapeUtil.escape(clipArt.getName()) %></p>

        </div>

    <%
        }
    %>

    </div>

    <%
        Integer currentPage =
            (Integer) request.getAttribute("currentPage");

        Integer totalPages =
            (Integer) request.getAttribute("totalPages");

        Integer selectedClassNo =
            (Integer) request.getAttribute("selectedClassNo");

        if (currentPage != null
                && totalPages != null
                && selectedClassNo != null
                && totalPages > 1) {
    %>

        <div class="pagination">

            <% for (int p = 1; p <= totalPages; p++) { %>

                <a href="<%= request.getContextPath() %>/classes?no=<%= selectedClassNo %>&amp;page=<%= p %>#clipart-section"
                   class="<%= p == currentPage ? "active" : "" %>">

                    <%= p %>

                </a>

            <% } %>

        </div>

    <% } %>

<%
    }
%>

</div>

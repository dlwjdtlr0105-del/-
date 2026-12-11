<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.clipart.model.ClipArt" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="java.nio.charset.StandardCharsets" %>

<%
    String keyword = (String) request.getAttribute("keyword");

    List<ClipArt> clipArts =
        (List<ClipArt>) request.getAttribute("clipArts");

    Integer currentPage =
        (Integer) request.getAttribute("currentPage");

    Integer totalPages =
        (Integer) request.getAttribute("totalPages");
%>

<div id="search-area">

    <% if (clipArts == null || clipArts.isEmpty()) { %>

        <p>검색 결과가 없습니다.</p>

    <% } else { %>

        <div class="clipart-grid search-grid">

            <% for (ClipArt clipArt : clipArts) { %>

                <div class="clipart-item">

                    <a href="<%= request.getContextPath() %>/clipart/detail?idx=<%= clipArt.getIdx() %>">

                        <img src="<%= request.getContextPath() %>/clipart/image?file=<%= HtmlEscapeUtil.escape(URLEncoder.encode(clipArt.getSavedFileName(), StandardCharsets.UTF_8)) %>"
                             alt="클립아트 이미지">

                    </a>

                    <p><%= HtmlEscapeUtil.escape(clipArt.getName()) %></p>

                </div>

            <% } %>

        </div>

    <% } %>

    <%
        if (currentPage != null
                && totalPages != null
                && totalPages > 1) {

            String encodedKeyword =
                URLEncoder.encode(keyword, StandardCharsets.UTF_8);
    %>

        <div class="pagination">

            <% for (int p = 1; p <= totalPages; p++) { %>

                <a href="<%= request.getContextPath() %>/clipart/search?keyword=<%= HtmlEscapeUtil.escape(encodedKeyword) %>&amp;page=<%= p %>"
                   class="<%= p == currentPage ? "active" : "" %>">

                    <%= p %>

                </a>

            <% } %>

        </div>

    <% } %>

</div>

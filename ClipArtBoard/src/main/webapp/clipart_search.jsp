<%@page import="java.nio.charset.StandardCharsets"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.clipart.model.ClipArt" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>

<%
	String keyword = (String) request.getAttribute("keyword");

	List<ClipArt> clipArts = (List<ClipArt>)request.getAttribute("clipArts");
	
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>클립아트 검색 결과</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/index.css">
</head>
<body>

<h1>클립아트 검색 결과</h1>

<p>검색어: <%= HtmlEscapeUtil.escape(keyword) %></p>

<jsp:include page="/WEB-INF/views/search_page.jsp" />

<p>
	<a href="<%= request.getContextPath() %>/classes">
		게시판으로 돌아가기
	</a>
</p>


<script>
let currentController = null;

async function loadSearchPage(url, addHistory) {
    if (currentController != null) {
        currentController.abort();
    }

    const controller = new AbortController();
    currentController = controller;

    const requestUrl = new URL(url, window.location.href);
    requestUrl.searchParams.set("ajax", "true");

    try {
        const response = await fetch(requestUrl, {
            signal: controller.signal
        });

        if (!response.ok) {
            throw new Error("검색 결과 조회 실패");
        }

        const html = await response.text();

        if (controller.signal.aborted) {
            return;
        }

        const searchArea = document.getElementById("search-area");

        if (searchArea == null) {
            window.location.href = url;
            return;
        }

        searchArea.outerHTML = html;

        if (addHistory) {
            const browserUrl = new URL(url, window.location.href);
            history.pushState(null, "", browserUrl);
        }

    } catch (error) {
        if (error.name === "AbortError" || controller.signal.aborted) {
            return;
        }

        console.error(error);
        window.location.href = url;

    } finally {
        if (currentController === controller) {
            currentController = null;
        }
    }
}

document.addEventListener("click", function(event) {
    const link = event.target.closest("#search-area .pagination a");

    if (link == null) {
        return;
    }

    event.preventDefault();
    loadSearchPage(link.href, true);
});

window.addEventListener("popstate", function() {
    const url = new URL(window.location.href);

    if (!url.searchParams.has("keyword")) {
        window.location.reload();
        return;
    }

    loadSearchPage(window.location.href, false);
});
</script>

</body>
</html>
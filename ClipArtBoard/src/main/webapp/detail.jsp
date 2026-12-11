<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.clipart.model.ClipArt" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>
<%@ page import="com.clipart.util.CsrfTokenUtil" %>

<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>클립아트 상세정보</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/detail.css">
</head>
<body>
	
	<div class="detail-container">
	
		<h1>클립아트 상세정보</h1>
	
		<%
			ClipArt clipArt = (ClipArt) request.getAttribute("clipArt"); //Object형 반환
		
			if(clipArt != null){
		%>	
		
		<div class="detail-card">
		
			<div class="detail-image">
			
				<img src="<%= request.getContextPath() %>/clipart/image?file=<%= HtmlEscapeUtil.escape(java.net.URLEncoder.encode(clipArt.getSavedFileName(), java.nio.charset.StandardCharsets.UTF_8)) %>"
			 		 width="300" alt="클립아트 이미지">
			 		
			</div>
		
			<div class="detail-info">
			 
				<p>번호: <%= clipArt.getIdx() %></p>
        		<p>이름: <%= HtmlEscapeUtil.escape(clipArt.getName()) %></p>
        		<p>분류: <%= HtmlEscapeUtil.escape(clipArt.getClassName()) %></p>
        		<p>검색어: <%= HtmlEscapeUtil.escape(clipArt.getSearch()) %></p>
        		<p>원본 파일명: <%= HtmlEscapeUtil.escape(clipArt.getOriginalFileName()) %></p>
       			<p>수정 시간: <%= clipArt.getModifiedTime() %></p>
		
			
			<div class="detail-actions">
			
				<a href="<%= request.getContextPath() %>/clipart/edit?idx=<%= clipArt.getIdx() %>"
				   class="edit-button">
					수정
				</a>
		
		
				<form action="<%= request.getContextPath() %>/clipart/delete"
			  	  	  method="post" onsubmit="return confirm('정말 삭제하시겠습니까?');">
			  		
			  		<input type="hidden"
       					   name="csrfToken"
       					   value="<%= CsrfTokenUtil.getOrCreateToken(session) %>">
       					   
			  		<input type="hidden" name="idx" value="<%= clipArt.getIdx() %>">
			  
			 		<button type="submit" class="delete-button">삭제</button>
			  
				</form>
			
			</div>
		
		</div>
		
	</div>	
	<% 
		}
	%>	
	
	<p>
		<a href="<%= request.getContextPath() %>/classes">
			목록으로 돌아가기
		</a>
	</p>
	
	</div>
</body>
</html>
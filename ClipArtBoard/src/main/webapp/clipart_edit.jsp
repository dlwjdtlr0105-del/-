<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.clipart.model.ClipArt" %>
<%@ page import="com.clipart.model.ClassInfo" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>
<%@ page import="com.clipart.util.CsrfTokenUtil" %>

<%
	ClipArt clipArt = (ClipArt) request.getAttribute("clipArt");
	List<ClassInfo> classInfos = (List<ClassInfo>) request.getAttribute("classInfos");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>클립아트 수정</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/clipart-form.css">
</head>
<body>

<h1>클립아트 수정</h1>

<div class="current-image">
	<h3>현재 이미지</h3>

	<img src="<%= request.getContextPath() %>/clipart/image?file=<%= HtmlEscapeUtil.escape(java.net.URLEncoder.encode(clipArt.getSavedFileName(), java.nio.charset.StandardCharsets.UTF_8)) %>"
	 	 width="300" alt="현재 클립아트 이미지">
</div>
	 
<form class="clipart-form" action="<%= request.getContextPath() %>/clipart/update"
	  method="post" enctype="multipart/form-data">
	  
	  <input type="hidden"
       name="csrfToken"
       value="<%= CsrfTokenUtil.getOrCreateToken(session) %>">
       
	  <input type="hidden" name="idx" value="<%= clipArt.getIdx() %>">	  
	  
	  <div class="form-group">
	  	<label for="name">이름</label>
	  	
	  	<input type="text" id="name" name="name" value="<%= HtmlEscapeUtil.escape(clipArt.getName()) %>"
	  		   maxlength="12" required>
	  </div>
	  
	  <div class="form-group">
	  	<label for="classNo">분류</label>
	  	
	  	<select id="classNo" name="classNo" required>
	  	
	  		<% for (ClassInfo info : classInfos){ %>
	  		
	  			<option value="<%= info.getNo() %>"
	  				<%= info.getName().equals(clipArt.getClassName()) 
	  						? "selected" : "" %>> <%-- 처음부터 내가 누른 이미지의 분류항목이 선택됨 --%>
	  											  
	  				<%= HtmlEscapeUtil.escape(info.getName()) %>
	  			
	  			</option>
	  		<% } %>
	  	</select>
	  </div>
	  
	  <div class="form-group">
	  	<label for="search">검색어</label>
	  	
	  	<input type="text" id="search" name="search" 
	  		   value="<%= HtmlEscapeUtil.escape(clipArt.getSearch()) %>"
	  		   maxlength="12">
	  </div> 
	  
	  <div class="form-group">
	    <label for="image">이미지 교체</label>
	  	<input type="file"
	  		   id="image"
	  		   name="image"
	  		   accept="image/*">
	  </div>
	  
	  <button type="submit" class="submit-button">수정 완료</button>
</form>
</body>
</html>
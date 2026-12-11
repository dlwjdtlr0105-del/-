<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    
<%@ page import="java.util.List" %>
<%@ page import="com.clipart.model.ClassInfo" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>
<%@ page import="com.clipart.util.CsrfTokenUtil" %>

<%
	List<ClassInfo> classInfos =
		(List<ClassInfo>) request.getAttribute("classInfos");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>클립아트 등록</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/clipart-form.css">
</head>
<body>
	<h1>클립아트 등록</h1>
	
	<form class="clipart-form"
		  action="<%= request.getContextPath() %>/clipart/add"
		  method="post"
		  enctype="multipart/form-data"> <%-- 입력 항목을 별도의 part로 나눠서 전송, 
		  									  이미지 파일과 텍스트 값을 각각 구분해서 전송--%>
		  
		  <input type="hidden"
      			 name="csrfToken"
       			 value="<%= CsrfTokenUtil.getOrCreateToken(session) %>">
       			 
		  <div class="form-group">
		  	<label for="name">클립아트 이름</label> <%--for와 id가 연결됨 --%>
		  	
		  	<input type="text" id="name" name="name"
		  		   maxlength="12" required>
		  		   
		  </div>
		  
		  <div class="form-group">
		  
		  	<label for="classNo">분류</label>
		  	
		  	<select id="classNo" name="classNo" required> <%-- 메뉴 --%>
		  	
		  		<% for (ClassInfo info : classInfos) { %>
		 
					<option value="<%= info.getNo() %>">
					    <%= HtmlEscapeUtil.escape(info.getName()) %>
					</option>

		  		<% } %>
		  		
		  	</select>
		  	
		  </div>
			
			
		  <div class="form-group">
		  
		  	<label for="search">검색어</label>
		  	
		  	<input type="text" id="search" name="search"
		  		   maxlength="12">
		  </div>
		  
		  
		  <div class="form-group">
		  	<label for="image">이미지 파일</label>
		  	
		  	<input type="file" id="image" name="image"
		  		   accept="image/*" required> <%--accept: 파일 선택 창에서 image 형식을 우선 표시 --%>
		  		   
		  </div>
		  
		  <button type="submit" class="submit-button">등록</button>
		  
	</form>
	
	<p class="back-link">
		<a href="<%= request.getContextPath() %>/classes">
			게시판으로 돌아가기
		</a>
	</p>
</body>
</html>
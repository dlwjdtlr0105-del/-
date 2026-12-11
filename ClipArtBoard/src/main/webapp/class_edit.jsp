<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    
<%@ page import="com.clipart.model.ClassInfo" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>
<%@ page import="com.clipart.util.CsrfTokenUtil" %>

<%
	ClassInfo info =
		(ClassInfo) request.getAttribute("classInfo");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>분류 수정</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/class-form.css">
</head>
<body>
	
	<h1>분류 수정</h1>
	
	<form class="class-form"
		  action="<%= request.getContextPath() %>/classes/update"
		  method="post"> <%--수정 완료 누르면 update로 POST 요청 --%>
		
		
		<input type="hidden"
		       name="csrfToken"
		       value="<%= CsrfTokenUtil.getOrCreateToken(session) %>">
		
		<input type="hidden" name="no"
			   value="<%= info.getNo() %>">
		
		<div class="form-group">
			<label for="id">ID:</label>
			
			<input type="text" id="id" name="id"
				   value="<%= HtmlEscapeUtil.escape(info.getId()) %>"
				   maxlength="8" required>
		</div>
		
		<div class="form-group">
			<label for="className">분류명:</label>
			<input type="text" id="className" name="className"
				   value="<%= HtmlEscapeUtil.escape(info.getName()) %>"
				   maxlength="12" required>
		</div>
		
		<button type="submit" class="submit-button">수정 완료</button>
		
	</form>
	
	<p class="back-link">
		<a href="<%= request.getContextPath() %>/classes/manage">
			분류 관리로 돌아가기
		</a>
	</p>
</body>
</html>
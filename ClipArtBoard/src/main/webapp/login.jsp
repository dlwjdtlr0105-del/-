<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.clipart.util.CsrfTokenUtil" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>로그인</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/login.css">
</head>
<body>

	<h1>로그인</h1>
	
	<%
		String error = request.getParameter("error");
	
		if("invalid".equals(error)){
	%>
	
		<p class="error-message">
			아이디 또는 비밀번호가 올바르지 않습니다.
		</p>
	<% 
		}
	%>
	<form class="login-form" action="<%= request.getContextPath() %>/login" method="post">
	
		<input type="hidden"
           	   name="csrfToken"
         	   value="<%= CsrfTokenUtil.getOrCreateToken(session) %>">
         	   
		<div class="form-group">
			<label for="userId">아이디</label>
			<input type="text" id="userId" name="userId" autocomplete="username" required>
		</div>
		
		<div class="form-group">
			<label for="password">비밀번호</label>
			<input type="password" id="password" name="password" autocomplete="current-password" required>
		</div>
		
		<button type="submit" class="submit-button">로그인</button>
	
	</form>
	
	<p class="signup-link">
		계정이 없나요?
		<a href="<%= request.getContextPath() %>/signup.jsp">
			회원가입
		</a>
	</p>
	
	<p class="back-link">
		<a href="<%= request.getContextPath() %>/classes">
			게시판으로 돌아가기
		</a>
	</p>
</body>
</html>
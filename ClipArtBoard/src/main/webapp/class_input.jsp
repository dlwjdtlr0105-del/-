<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="com.clipart.util.CsrfTokenUtil" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>새 분류 등록</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/class-form.css">
</head>
<body>

	<h1>새 분류 등록</h1>
	
	<form class="class-form" 
		  action="<%= request.getContextPath() %>/classes/add" <%-- 입력데이터 서버로 전송 --%>
		  method="post"> 
		  
		  <%-- 서버가 세션에 저장한 토큰 값과 브라우저가 전송한 토큰값 비교 --%>
		  <input type="hidden" name="csrfToken" value="<%= CsrfTokenUtil.getOrCreateToken(session) %>">
		  
		  <div class="form-group">
		  	<label for="id">ID:</label>
		  	<input type="text" id="id" name="id" required maxlength="8">
		  </div>
		  
		  <div class="form-group">
		  	<label for="className">분류명:</label>
		  	<input type="text" id="className" name="className" required maxlength="12">
		  </div>
		  
		  <button type="submit" class="submit-button">등록</button>
		  
	</form>
	
	<p class="back-link">
		<a href="<%= request.getContextPath() %>/classes">
			취소
		</a>
	</p>
</body>
</html>
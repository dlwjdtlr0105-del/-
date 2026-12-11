<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>회원가입</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/signup.css">
</head>
<body>
	<h1>회원가입</h1>
	
	<%
		String error = request.getParameter("error");
		
		if("id".equals(error)){
	%>
		<p class="error-message">
			아이디는 영문, 숫자, 밑줄을 사용해 4~30자로 입력하세요.
		</p>
	
	<%
		}else if("password".equals(error)){		
	%>
	
		<p class="error-message">
			비밀번호는 12~128자로 입력하세요.
		</p>
	
	<%
		}else if("mismatch".equals(error)){
	%>
	
		<p class="error-message">
			비밀번호가 일치하지 않습니다.
		</p>
	
	<%
		}else if("duplicate".equals(error)){
			
	%>
	
	 	<p>
	 		이미 사용 중인 아이디입니다.
	 	</p>
	 
	<% 
		}
	%>
	
	<form class="signup-form" action="<%= request.getContextPath() %>/signup" method="post">
		
		<div class="form-group">
			<label for="userId">아이디</label>
			<input type="text" id="userId" name="userId" maxlength="30" autocomplete="username" required>
		</div>
		
		<div class="form-group">
			<label for="password">비밀번호</label>
			<input type="password" id="password" name="password" autocomplete="new-password" required> <%-- 브라우저한테 정보 전달용 --%>
		</div>
		
		<div class="form-group">
			<label for="passwordConfirm">비밀번호 확인</label>
			<input type="password" id="passwordConfirm" name="passwordConfirm" autocomplete="new-password" required>
		</div>
		
		<button type="submit" class="submit-button">회원가입</button>
	
	</form>
	
	<p class="back-link">
		<a href="<%= request.getContextPath() %>/classes">
			게시판으로 돌아가기
		</a>
	</p>
	
</body>
</html>
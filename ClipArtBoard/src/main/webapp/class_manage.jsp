<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.clipart.model.ClassInfo" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>
<%@ page import="com.clipart.util.CsrfTokenUtil" %>

<%
	List<ClassInfo>classInfos =
		(List<ClassInfo>) request.getAttribute("classInfos");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>분류 관리</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/class-manage.css">
</head>
<body>
	
	<h1>분류 관리</h1>
	
	<%
		String error = request.getParameter("error");
	
		if("hasClipArts".equals(error)){ //error 안에 hasClipArts 있음
	%>
		<p class="error-message">
			클립아트가 등록된 분류는 삭제할 수 없습니다.
		</p>
	<%
		}
	%>
	
	<table class="class-table">
		
		<thead>
			<tr> <%--행--%>
				<th>번호</th> <%--제목 셀--%>
				<th>ID</th>
				<th>분류명</th>
				<th>클립아트 수</th>
				<th>관리</th>
			</tr>
		</thead>
		
		<tbody>
		<% for (ClassInfo info : classInfos){ %>	
			<tr>
				<td><%= info.getNo() %></td>
				<td><%= HtmlEscapeUtil.escape(info.getId()) %></td>
				<td><%= HtmlEscapeUtil.escape(info.getName()) %></td>
				<td><%= info.getCount() %></td>

				<td>
					<div class="table-actions">
					
						<a	class="edit-button" 
							href="<%= request.getContextPath() %>/classes/edit?no=<%= info.getNo() %>">
							수정
						</a>
					
						<form action="<%= request.getContextPath() %>/classes/delete"
						 	  method="post"
						  	  onsubmit="return confirm('정말 삭제하시겠습니까?');"> 
						 
						  <input type="hidden"
							     name="csrfToken"
							     value="<%= CsrfTokenUtil.getOrCreateToken(session) %>">
													  
						  <input type="hidden"
						  		 name="no"
						  		 value="<%= info.getNo() %>">
						  
						  <button type="submit" class="delete-button">
							   삭제
						  </button>
						  
						</form>
					</div>
				</td>
			</tr>	
		
		<% } %>
		
		</tbody>
		
	</table>
	
	<p class="back-link"> 
		<a href="<%= request.getContextPath() %>/classes">
			게시판으로 돌아가기
		</a>
	</p>
	
</body>
</html>
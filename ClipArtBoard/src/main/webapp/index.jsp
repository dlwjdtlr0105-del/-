<%-- 
JSP는 서버에서 웹페이지를 생성하는 기술 
서블릿은 웹 브라우저의 HTTP 요청을 받아 처리하고, 그 결과를 HTTP 응답으로 반환하는 Java 프로그램
서블릿과 JSP를 실행 및 관리하는게 톰캣
--%>


<%@page import="java.nio.charset.StandardCharsets"%>
<%@ page contentType="text/html; charset=UTF-8"
		 pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.clipart.model.ClipArt" %>
<%@ page import="com.clipart.model.ClassInfo" %>
<%@ page import="com.clipart.util.HtmlEscapeUtil" %>
<%@ page import="com.clipart.util.CsrfTokenUtil" %>

<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>클립아트 게시판</title>
	<link rel="stylesheet" href="<%= request.getContextPath() %>/css/index.css">
</head>
<body>


<header class="board-header">

    <h1>클립아트 게시판</h1>

    <%
        String loginUser =
            (String) session.getAttribute("loginUser");

        String loginRole =
            (String) session.getAttribute("loginRole");
    %>

    <div class="header-right">

        <%-- ② 사용자 권한에 따른 관리 메뉴 --%>
        <nav class="board-menu">

            <%-- 관리자에게만 표시 --%>
            <% if ("ADMIN".equals(loginRole)) { %>

                <a href="<%= request.getContextPath() %>/class_input.jsp">
                    새 분류 등록
                </a>

                <a href="<%= request.getContextPath() %>/classes/manage">
                    분류관리
                </a>

            <% } %>

            <%-- 로그인한 회원에게만 표시 --%>
            <% if (loginUser != null) { %>

                <a href="<%= request.getContextPath() %>/clipart/input">
                    새 클립아트 등록
                </a>

            <% } %>

        </nav>

        <%-- ③ 로그인·로그아웃 영역 --%>
        <div class="auth-menu">

            <% if (loginUser != null) { %>

                <span class="user-name">
                    <%= HtmlEscapeUtil.escape(loginUser) %>
                </span>

                <form action="<%= request.getContextPath() %>/logout"
                      method="post">
					
					<input type="hidden" name="csrfToken" value="<%= CsrfTokenUtil.getOrCreateToken(session) %>">
                    <button type="submit" class="logout-button">
                        로그아웃
                    </button>

                </form>

            <% } else { %>

                <a class="login-button"
                   href="<%= request.getContextPath() %>/login.jsp">
                    로그인
                </a>

                <a class="signup-button"
                   href="<%= request.getContextPath() %>/signup.jsp">
                    회원가입
                </a>

            <% } %>

        </div>

    </div>

</header>


	
	<h2>클립아트 검색</h2>
	
	<form class="search-form" action="<%= request.getContextPath() %>/clipart/search"
		  method="get">
		
		<input type="text" name="keyword" placeholder="검색어를 입력하세요"
		 	   maxlength="12" required>
		 	   
		<button type="submit">검색</button>	  
		  
	</form>
	
	<h2>분류 목록</h2>
	
	
	<%
    	List<ClassInfo> classInfos =
        	(List<ClassInfo>) request.getAttribute("classInfos");

    	if (classInfos != null) {
    %>
    	<div class="class-list">
    <% 	
        	for (ClassInfo info : classInfos) {
	%>
    
        	<a href="<%= request.getContextPath() %>/classes?no=<%= info.getNo() %>">
            	<%= HtmlEscapeUtil.escape(info.getName()) %>
        	</a>
    
    
	<%
        	}
    %>
    	</div>
    <% 
    	}
	%>
	
	<h2 id="clipart-section">클립아트 목록</h2>
	
	<jsp:include page="/WEB-INF/views/clipart_page.jsp" /> <%-- 다른 jsp 실행 결과를 현재 jsp에 포함 --%>
	
	<script>
		let currentController = null; //새로운 요청이 생길 때마다 값 변경
		async function loadClipArtPage(url, addHistory){ //async: 함수 내부에서 await 사용가능, addHistory: 브라우저 방문 기록을 추가할지 결정
														 //loadClipArtPage(/ClipArtBoard/classes?no=20&page=7, true) 처럼 호출
														 //async 함수는 promise를 반환함. 결과를 직접 반환하는 게 아니라 promise 객체에 담아 반환
														 //promise는 pending, fulfilled, rejected 의 상태를 가짐
														 //await를 통해 promise에서 결과를 꺼내올 수 있음
				
			if(currentController != null){ //새로운 페이지 요청이 왔는데 이전 요청이 진행중이면 취소함
				currentController.abort();
			}								
		
			const controller = new AbortController(); //새로운 요청마다 별도의 컨트롤러를 만듦
			currentController = controller;
			
			const requestUrl = new URL(url, window.location.href); //window.location.href: 현재 브라우저의 전체 주소, 상대 경로를 해석할때 기준 주소로 사용됨
			requestUrl.searchParams.set("ajax", "true"); //? 뒤에 있는 쿼리 파라미터를 다룸. ajax 없으면 추가
			
			try{
				const response = await fetch(requestUrl, {//fetch: 서버에 get 요청을 보냄, await 끝날때까지 아래 코드 실행x
					signal: controller.signal //fetch()가 취소 신호를 받음
				}); 
				
				if(!response.ok){
					throw new Error("페이지 조회 실패");
				}
				
				const html = await response.text(); //응답받은 본문을 텍스트로 읽음(클립아트 목록)
				
				if(controller.signal.aborted){
					return;
				}
				
				const clipartArea = document.getElementById("clipart-area"); //clipart_page.jsp가 포함되어 있음
				
				clipartArea.outerHTML = html; //outerHTML: 해당 요소 자신까지 포함하는 HTML
				
				if(addHistory){ //페이지 번호 클릭하면 방문기록 추가, 뒤로가기는 기록 추가 x
					const browseUrl = new URL(url, window.location.href);
					
					history.pushState(null, "", browseUrl); //첫 번째: 방문 기록에 저장한 상태 데이터, 두 번째: 제목, 세 번째: 주소창에 표시할 URL
				}
			}catch(error){
				if(error.name === "AbortError" || controller.signal.aborted){
					return;
				}
				console.error(error);
				window.location.href = url; //ajax 실패시 기존 전체 페이지 이동방식으로 돌아감
			}finally{
				if(currentController === controller){
					currentController = null;
				}
			}
		}
		
		document.addEventListener("click", function(event){
			
			const link = event.target.closest("#clipart-area .pagination a"); //closet: 클릭한 요소 자신부터 부모 요소 방향으로 올라가면서 선택자에 맞는 요소를 찾음
			
			if(link == null){ //다른 요소 클릭하면 ajax 작동 안함 
				return;
			}
			
			event.preventDefault(); //링크 클릭하면 해당 주소로 이동하는 기본동작을 막음
			
			loadClipArtPage(link.href, true);
		});
		
		window.addEventListener("popstate", function(){ //popstate: 브라우저 방문기록을 이동할 때 발생, 뒤로가기, 앞으로 가기
			const url = new URL(window.location.href);
		
			if(!url.searchParams.has("no")){
				window.location.reload();
				return;
			}
			
			loadClipArtPage(window.location.href, false);
		});
	</script>
</body>
</html>




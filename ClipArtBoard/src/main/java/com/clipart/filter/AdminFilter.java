package com.clipart.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = {
	    "/class_input.jsp",
	    "/class_edit.jsp",
	    "/classes/add",
	    "/classes/manage",
	    "/classes/edit",
	    "/classes/update",
	    "/classes/delete"
	})
public class AdminFilter implements Filter{
	
	@Override
	public void doFilter(
			ServletRequest request,
			ServletResponse response,
			FilterChain chain)
			throws IOException, ServletException {
		
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;
		
		HttpSession session = httpRequest.getSession(false);
		
		if(session == null || session.getAttribute("loginUser") == null) {
			httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.jsp");
			return;
		}
		
		String role = (String) session.getAttribute("loginRole");
		
		if(!"ADMIN".equals(role)) {
			httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "관리자 권한이 필요합니다.");
			return;
		}
		
		chain.doFilter(request, response);
	}
}

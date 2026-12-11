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
		"/clipart/input",  //필터를 적용한 url(get, post)
		"/clipart/add",
		"/clipart/edit",
		"/clipart/update",
		"/clipart/delete"
})
public class AuthFilter implements Filter {
	
	@Override
	public void doFilter(
			ServletRequest request,
			ServletResponse response,
			FilterChain chain)
			throws IOException, ServletException{
		
		HttpServletRequest httpRequest = (HttpServletRequest)request;
		
		HttpServletResponse httpResponse = (HttpServletResponse)response;
		
		HttpSession session = httpRequest.getSession(false);
		
		String loginUser = null;
		
		if(session != null) {
			loginUser = (String) session.getAttribute("loginUser");
		}
		
		if(loginUser == null) {
			httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.jsp");
			return;
		}
		
		chain.doFilter(request, response); //브라우저 ->(Http 요청)-> Tomcat ->(request, response 객체 준비)-> AuthFilter  
	}
	
}

package com.clipart.servlet;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

import com.clipart.dao.UserDAO;
import com.clipart.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L; // 직렬화: 객체의 상태를 바이트 형태로 변환, 직렬화, 역직렬화할 때 클래스 버전 확인 식별자
	
	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		request.setCharacterEncoding("UTF-8");
		
		String userId = request.getParameter("userId");
		String password = request.getParameter("password");
		
		String baseUrl = request.getContextPath();
		
		if(userId == null || password == null || !userId.matches("[A-Za-z0-9_]{4,30}")||
		   password.isEmpty() || password.length() > 128){
			
			response.sendRedirect(baseUrl + "/login.jsp?error=invalid");
			return;
		}
		
		try {
			UserDAO dao = new UserDAO();
			
			String storedHash = dao.getPasswordHash(userId);
			
			boolean valid = storedHash != null && PasswordUtil.verifyPassword(password, storedHash);
			
			if(valid) {
				
				String role = dao.getUserRole(userId);
				
				if(!"USER".equals(role) && !"ADMIN".equals(role)) {
					throw new ServletException("유효하지 않은 사용자 권한");
				}
				
				//기존 세션 무효화
				HttpSession oldSession = request.getSession(false); //false: 세션이 없으면 만들지 마라
				
				if(oldSession != null) {
					oldSession.invalidate();
				}
				
				HttpSession session = request.getSession(true);
				
				session.setAttribute("loginUser", userId);	
				session.setAttribute("loginRole", role);
				
				session.setMaxInactiveInterval(30 * 60);
				
				response.sendRedirect(baseUrl + "/classes");
				
			}else {
				
				response.sendRedirect(baseUrl + "/login.jsp?error=invalid");
			}
			
		}catch(SQLException e) {
			
			throw new ServletException("로그인 DB 처리 오류", e);
			
		}catch(GeneralSecurityException e) {
			
			throw new ServletException("비밀번호 검증 오류", e);
		}
	}
}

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

@WebServlet("/signup")
public class SignupServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
	
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
					throws ServletException, IOException {
		
		request.setCharacterEncoding("UTF-8");
		
		String userId = request.getParameter("userId");
		String password = request.getParameter("password");
		String passwordConfirm = request.getParameter("passwordConfirm");
		
		String baseUrl = request.getContextPath();
		
		if(userId == null || !userId.matches("[A-Za-z0-9_]{4,30}")) { //길이가 4~30자
			
			response.sendRedirect(baseUrl + "/signup.jsp?error=id");
			return;
		}
		
		if(password == null || password.length() < 12 || password.length() > 128) {
			
			response.sendRedirect(baseUrl + "/signup.jsp?error=password");
			return;
		}
		
		if(!password.equals(passwordConfirm)) {
			response.sendRedirect(baseUrl + "/signup.jsp?error=mismatch");
			return;
		}
		
		try {
			String passwordHash = PasswordUtil.hashPassword(password);
			
			UserDAO dao = new UserDAO();
			
			boolean success = dao.addUser(userId, passwordHash);
			
			if(success) {
				response.sendRedirect(baseUrl + "/classes");
			}else {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			}
			
		}catch(SQLException e) {
			
			if(e.getErrorCode() == 1062) { //기본키 위반 오류 코드, 동일한 아이디로 회원가입할 경우
				response.sendRedirect(baseUrl + "/signup.jsp?error=duplicate");
				
			}else {
				throw new ServletException("회원가입 DB 처리 오류", e);		
			}
			
		}catch(GeneralSecurityException e) {
			throw new ServletException("비밀번호 해싱 오류", e);
		}
	}
}

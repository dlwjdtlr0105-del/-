package com.clipart.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.clipart.dao.ClassDAO;
import com.clipart.util.ClassInputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/classes/add")
public class ClassAddServlet extends HttpServlet {
	
	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		request.setCharacterEncoding("UTF-8");
		
		String id = request.getParameter("id"); //URL이 아니라 HTML 입력양식에서 전송한 값 가져옴
		String className = request.getParameter("className");
		

		try {
		    id = ClassInputValidator.validateId(id);
		    className = ClassInputValidator.validateName(className);
		
		} catch (IllegalArgumentException e) {
		    response.sendError(400, e.getMessage());
		    return;
		}

		
		ClassDAO dao = new ClassDAO();
		
		try {
			dao.addClass(id, className);
			response.sendRedirect( //새 주소로 이동
					request.getContextPath() + "/classes"
			);
			
		}catch(SQLException e) {
			throw new ServletException("분류 등록 실패", e);
		}
	}
}

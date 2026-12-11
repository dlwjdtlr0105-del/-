package com.clipart.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import com.clipart.dao.ClassDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/classes/delete")
public class ClassDeleteServlet extends HttpServlet {
	
	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		String noParam = request.getParameter("no");
		
		int no;
		
		try {
			no = Integer.parseInt(noParam);
			
			if(no <= 0) {
				throw new NumberFormatException();
			}
			
		}catch(NumberFormatException e) {
			response.sendError(
					HttpServletResponse.SC_BAD_REQUEST,
					"올바르지 않은 분류 번호입니다."
			);
			return;
		}
		
		ClassDAO dao = new ClassDAO();
		
		try {
			int result = dao.deleteClass(no);
			
			if(result == 0) {
				response.sendError(
					HttpServletResponse.SC_NOT_FOUND,
					"해당 분류가 존재하지 않습니다."
				);
				return;
			}
			
			response.sendRedirect(
					request.getContextPath() + "/classes/manage"
			);
			
		}catch(SQLIntegrityConstraintViolationException e) { //무결성 제약조건 위반
			
			response.sendRedirect(
					request.getContextPath()
					+ "/classes/manage?error=hasClipArts"
			);
			
		}catch(SQLException e) {
			throw new ServletException("분류 삭제 실패", e);
		}
	}
}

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

@WebServlet("/classes/update")
public class ClassUpdateServlet extends HttpServlet {
	
	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		request.setCharacterEncoding("UTF-8"); //post 데이터 한글 처리
		
		String noParam = request.getParameter("no");
		String id = request.getParameter("id");
		String className = request.getParameter("className");
		
		int no;
		
		try {
			no = Integer.parseInt(noParam);
			
			if(no <= 0) {
				throw new NumberFormatException();
			}
			
		}catch(NumberFormatException e) {
			response.sendError(
					HttpServletResponse.SC_BAD_REQUEST,
					"올바르지 않은 분류 번호 입니다"
			);
			return;
		}
		
		try {
		    id = ClassInputValidator.validateId(id);
		    className = ClassInputValidator.validateName(className);

		} catch (IllegalArgumentException e) {
		    response.sendError(400, e.getMessage());
		    return;
		}
		
		ClassDAO dao = new ClassDAO();
		
		try {
			int result = dao.updateClass(no,id,className);
			
			if(result == 0) {
				response.sendError(
					HttpServletResponse.SC_NOT_FOUND,
					"수정할 분류가 없거나 변경된 행이 없습니다."
				);
				return;
			}
			
			response.sendRedirect(
					request.getContextPath() + "/classes/manage"
			);
			
		}catch(SQLException e) {
			throw new ServletException("분류 수정 실패", e);
		}
			
	}
}

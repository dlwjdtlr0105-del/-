package com.clipart.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.clipart.dao.ClassDAO;
import com.clipart.model.ClassInfo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/classes/edit")
public class ClassEditServlet extends HttpServlet {
	
	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		String noParam = request.getParameter("no");
		
		int no;
		
		try {
			no = Integer.parseInt(noParam);
		}catch(NumberFormatException e) {
			response.sendError(
					HttpServletResponse.SC_BAD_REQUEST,
					"올바르지 않은 분류 번호입니다."
			);
			return;
		}
		
		ClassDAO dao = new ClassDAO();
		
		try {
			ClassInfo info = dao.getClassByNo(no);
			
			if(info == null) {
				response.sendError(
					HttpServletResponse.SC_NOT_FOUND,
					"해당 분류가 존재하지 않습니다."
				);
				return;
			}
			
			request.setAttribute("classInfo", info);
			
			request.getRequestDispatcher("/class_edit.jsp")
				   .forward(request,response);
		}catch(SQLException e) {
			throw new ServletException("분류 정보 조회 실패", e);
		}
	}
	
}

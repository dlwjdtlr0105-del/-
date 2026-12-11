package com.clipart.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clipart.dao.ClassDAO;
import com.clipart.model.ClassInfo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/classes/manage")
public class ClassManageServlet extends HttpServlet {
	
	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		ClassDAO dao = new ClassDAO();
		try {
			List<ClassInfo> classInfos = dao.getClassInfos();
			
			request.setAttribute("classInfos",classInfos);
			
			request.getRequestDispatcher("/class_manage.jsp")
				   .forward(request,response);
		}catch(SQLException e) {
			throw new ServletException("분류 관리 정보 조회 실패", e);
		}
	}
}

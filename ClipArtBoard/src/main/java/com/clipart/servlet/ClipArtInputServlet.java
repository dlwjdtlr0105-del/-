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

@WebServlet("/clipart/input")
public class ClipArtInputServlet extends HttpServlet { //입력 정보를 표시하는 역할
	
	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {
		
		ClassDAO dao = new ClassDAO();
		
		try {
			List<ClassInfo> classInfos = dao.getClassInfos();
			
			request.setAttribute("classInfos", classInfos);
			
			request.getRequestDispatcher("/clipart_input.jsp")
				   .forward(request, response);
			
		}catch(SQLException e) {
			throw new ServletException("분류 목록 조회 실패", e);
		}
	}
}

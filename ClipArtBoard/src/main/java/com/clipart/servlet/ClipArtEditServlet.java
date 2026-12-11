package com.clipart.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clipart.dao.ClassDAO;
import com.clipart.dao.ClipArtDAO;
import com.clipart.model.ClassInfo;
import com.clipart.model.ClipArt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/clipart/edit")
public class ClipArtEditServlet extends HttpServlet{
	
	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		
		String idxParam = request.getParameter("idx");
		
		int idx;
		
		try {
			idx = Integer.parseInt(idxParam);
			
			if(idx <= 0) {
				response.sendError(400, "올바르지 않은 번호입니다.");
				return;
			}
			
		}catch(NumberFormatException e) {
			response.sendError(400, "올바르지 않은 번호입니다.");
			return;
		}
		
		try {
			
			ClipArtDAO clipArtDAO = new ClipArtDAO();
			ClipArt clipArt = clipArtDAO.getClipArtByIdx(idx);
			
			if(clipArt == null) {
				response.sendError(404, "클립아트를 찾을 수 없습니다.");
				return;
			}
			
			ClassDAO classDAO = new ClassDAO();
			List<ClassInfo> classInfos = classDAO.getClassInfos();
			
			request.setAttribute("clipArt", clipArt);
			request.setAttribute("classInfos", classInfos);
			
			request.getRequestDispatcher("/clipart_edit.jsp")
				   .forward(request, response);
			
		}catch(SQLException e) {
			throw new ServletException("수정 화면 조회 실패", e);
		}
	}
}

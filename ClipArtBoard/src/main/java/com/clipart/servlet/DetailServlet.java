package com.clipart.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.clipart.dao.ClipArtDAO;
import com.clipart.model.ClipArt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/clipart/detail")
public class DetailServlet extends HttpServlet{
	
	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		String idxParam = request.getParameter("idx"); //getParameter 는 항상 String 반환
		
		int idx;
		
		try {
			idx = Integer.parseInt(idxParam);
		}catch(NumberFormatException e) {
			response.sendError(
					HttpServletResponse.SC_BAD_REQUEST,
					"올바르지 않은 클립아트 번호입니다.");
			return;
		}
		
		ClipArtDAO dao = new ClipArtDAO();
		
		try {
			ClipArt clipArt = dao.getClipArtByIdx(idx);
			
			if(clipArt == null) {
				response.sendError(
					HttpServletResponse.SC_NOT_FOUND,
					"클립아트를 찾을 수 없습니다.");
				return;
			}
			
			request.setAttribute("clipArt", clipArt); //키,값
			request.getRequestDispatcher("/detail.jsp")
				.forward(request, response);
		}catch(SQLException e) {
			throw new ServletException("클립아트 상세정보 조회 실패", e);
		}
	}
}

package com.clipart.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clipart.dao.ClipArtDAO;
import com.clipart.model.ClipArt;
import com.clipart.util.PaginationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/clipart/search")
public class ClipArtSearchServlet extends HttpServlet{
	
	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		String keyword = request.getParameter("keyword");
		
		if(keyword == null || keyword.isBlank()) {
			response.sendError(400, "검색어를 입력하세요.");
			return;
		}
		
		keyword = keyword.trim();
		
		if(keyword.length() > 12) {
			response.sendError(400, "검색어가 너무 깁니다.");
			return;
		}
		
		int page = PaginationUtil.parsePage(
			    request.getParameter("page")
			);

		int pageSize = PaginationUtil.PAGE_SIZE;
		
		try {
			
			ClipArtDAO dao = new ClipArtDAO();
			
			int totalCount = dao.countSearchResults(keyword);
			int totalPages = PaginationUtil.calculateTotalPages(totalCount);
			
			page = PaginationUtil.adjustPage(page, totalPages);
			
			List<ClipArt> clipArts = dao.searchClipArtPage(keyword, page, pageSize);
			
			request.setAttribute("keyword", keyword);
			request.setAttribute("clipArts", clipArts);
			request.setAttribute("currentPage", page);
			request.setAttribute("totalPages", totalPages);
			
			
			if("true".equals(request.getParameter("ajax"))) {
				response.setContentType("text/html; charset=UTF-8");
				
				request.getRequestDispatcher("/WEB-INF/views/search_page.jsp").forward(request, response);
				return;
			}
			
			request.getRequestDispatcher("/clipart_search.jsp").forward(request, response);
			
		}catch(SQLException e) {
			throw new ServletException("클립아트 검색 실패", e);
		}
		
	}
}

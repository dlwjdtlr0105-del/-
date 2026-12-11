package com.clipart.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.clipart.dao.ClassDAO;
import com.clipart.dao.ClipArtDAO;
import com.clipart.model.ClassInfo;
import com.clipart.model.ClipArt;
import com.clipart.util.PaginationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/classes")
public class ClassServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String noParam = request.getParameter("no");

        ClassDAO classDAO = new ClassDAO();
        ClipArtDAO clipArtDAO = new ClipArtDAO();

        try {
            // 1. 전체 분류 정보 조회
            List<ClassInfo> classInfos =
                classDAO.getClassInfos();

            request.setAttribute("classInfos", classInfos);

            // 2. 분류 번호가 전달된 경우
            if (noParam != null) {

                int classNo;

                try {
                    classNo = Integer.parseInt(noParam);

                    if (classNo <= 0) {
                        throw new NumberFormatException();
                    }

                } catch (NumberFormatException e) {
                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "올바르지 않은 분류 번호입니다."
                    );
                    return;
                }


				int page = PaginationUtil.parsePage(
				    request.getParameter("page")
				);
				
				int pageSize = PaginationUtil.PAGE_SIZE;
				
				int totalCount = clipArtDAO.countClipArts(classNo);
				
				int totalPages =
				    PaginationUtil.calculateTotalPages(totalCount);
				
				page = PaginationUtil.adjustPage(page, totalPages);

                
                // 3. 분류 번호에 해당하는 클립아트 조회
                List<ClipArt> clipArts =
                    clipArtDAO.getClipArtPage(classNo, page, pageSize);

                request.setAttribute("clipArts", clipArts);
                request.setAttribute("currentPage", page);
                request.setAttribute("totalPages", totalPages);
                request.setAttribute("selectedClassNo", classNo);
                
                if("true".equals(request.getParameter("ajax"))) {
                	response.setContentType("text/html; charset=UTF-8");
                	
                	request.getRequestDispatcher("/WEB-INF/views/clipart_page.jsp")
                		   .forward(request, response);
                	return;
                }
            }

            // 4. JSP로 전달
            request.getRequestDispatcher("/index.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("분류 조회 실패", e);
        }
    }
}

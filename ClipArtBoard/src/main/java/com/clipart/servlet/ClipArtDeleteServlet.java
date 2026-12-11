package com.clipart.servlet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import com.clipart.dao.ClipArtDAO;
import com.clipart.model.ClipArt;
import com.clipart.util.ImageStorageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/clipart/delete")
public class ClipArtDeleteServlet extends HttpServlet{
	
	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		String idxParam = request.getParameter("idx");
		
		int idx;
		
		try {
			idx = Integer.parseInt(idxParam);
			
			if(idx <= 0) {
				response.sendError(400, "잘못된 번호입니다.");
				return;
			}
			
		}catch(NumberFormatException e) {
			response.sendError(400, "잘못된 번호입니다.");
			return;
		}
		
		ClipArtDAO dao = new ClipArtDAO();
		
		try {
			ClipArt clipArt = dao.getClipArtByIdx(idx);
			
			if(clipArt == null) {
				response.sendError(404, "클립아트를 찾을 수 없습니다.");
				return;
			}
			
			String savedFileName = clipArt.getSavedFileName();
			
			int result = dao.deleteClipArt(idx);
			
			if(result != 1) {
				throw new ServletException("DB 삭제 실패");
			}
			
			if(savedFileName != null && !savedFileName.isBlank()) {
				
				int count = dao.countBySavedFileName(savedFileName); //DB에서 삭제
				
				if(count == 0) {
					
					try {
					    Path imagePath =
					        ImageStorageUtil.resolveStoredFile(savedFileName);

					    Files.deleteIfExists(imagePath);

					} catch (IllegalArgumentException | IOException e) {
					    getServletContext().log(
					        "이미지 파일 삭제 실패: " + savedFileName, e
					    );
					}
				}
			}
		}catch(SQLException e) {
			throw new ServletException("클립아트 삭제 처리 실패", e);
		}
		
		response.sendRedirect(request.getContextPath() + "/classes");
		
	}
}

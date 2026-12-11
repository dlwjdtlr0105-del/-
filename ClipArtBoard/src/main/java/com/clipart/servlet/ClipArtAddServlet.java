package com.clipart.servlet;

import java.io.IOException;
import java.nio.file.Files; //파일과 디렉터리를 실제로 조작
import java.nio.file.Path;
import java.sql.SQLException;

import com.clipart.dao.ClipArtDAO;
import com.clipart.util.ImageValidator;
import com.clipart.util.ClipArtInputValidator;
import com.clipart.util.ImageStorageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/clipart/add")
@MultipartConfig(
		maxFileSize = 5 * 1024 * 1024, //5MB
		maxRequestSize = 6 * 1024 * 1024 //파일 + 다른 입력값 = 6MB
)

public class ClipArtAddServlet extends HttpServlet{
	
	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		request.setCharacterEncoding("UTF-8");
		
		String name = request.getParameter("name");
		String classNoParam = request.getParameter("classNo");
		String search = request.getParameter("search");
		

		try {
			name = ClipArtInputValidator.validateName(name);
	    search = ClipArtInputValidator.validateSearch(search);
	
		} catch (IllegalArgumentException e) {
			response.sendError(400, e.getMessage());
			return;
		}

		
		int classNo;
		try {
			classNo = Integer.parseInt(classNoParam);
			
			if(classNo <= 0) {
				throw new NumberFormatException();
			}
		}catch(NumberFormatException e) {
			response.sendError(400, "올바르지 않은 분류 번호입니다.");
			return;
		}
		
		Part imagePart;
		
		try {
			imagePart = request.getPart("image");
			
		}catch(IllegalStateException e) {
			
			getServletContext().log("업로드 요청 제한 초과 또는 multipart 처리 오류", e);
			
			response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE, 
					"업로드 요청 크기 제한을 확인하세요.");
			return;
		}
		
		if(imagePart == null || imagePart.getSize() == 0) {
			response.sendError(400, "이미지 파일을 선택하세요.");
			return;
		}
		

		String originalFileName;
		
		try {
		    originalFileName = ImageStorageUtil.getOriginalFileName(
		        imagePart.getSubmittedFileName());
		    
		} catch (IllegalArgumentException e) {
		    response.sendError(400, e.getMessage());
		    return;
		}

		String extension;

		try {
		    extension = ImageValidator.validateAndGetExtension(imagePart);

		} catch (IllegalArgumentException e) {
		    response.sendError(400, e.getMessage());
		    return;
		}
		
		String savedFileName = ImageStorageUtil.createSavedFileName(extension);
		
		Path uploadPath = ImageStorageUtil.getUploadPath();
		
		Files.createDirectories(uploadPath);
		
		Path savedPath = uploadPath.resolve(savedFileName); //폴더 경로와 파일명 결합
		
		try {
			try(var input = imagePart.getInputStream()){ //input을 자동으로 닫기위한 try문
				Files.copy(input, savedPath);
			}
			
			ClipArtDAO dao = new ClipArtDAO();
			
			int result = dao.addClipArt(name, classNo, search, originalFileName, savedFileName);
			
			if(result != 1) {
				throw new ServletException("클립아트 등록에 실패했습니다.");
			}
			
		}catch(SQLException | IOException | ServletException e) {
			
			try {
				Files.deleteIfExists(savedPath); //오류 발생시 파일 있으면 삭제 
			}catch(IOException cleanupError) { //삭제하다 오류 발생
				e.addSuppressed(cleanupError); //기존 예외 객체에 추가로 발생한 예외를 기록
			}
			
			throw new ServletException("클립아트 등록 실패", e);
		}
		
		
		response.sendRedirect(
				request.getContextPath() + "/classes?no=" + classNo
		);
	}
}

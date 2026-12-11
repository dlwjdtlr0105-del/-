package com.clipart.servlet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import com.clipart.dao.ClipArtDAO;
import com.clipart.model.ClipArt;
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

@WebServlet("/clipart/update")
@MultipartConfig(
		maxFileSize = 5 * 1024 * 1024,
		maxRequestSize = 6 * 1024 * 1024
)
	
public class ClipArtUpdateServlet extends HttpServlet {
	
	@Override
	protected void doPost(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		request.setCharacterEncoding("UTF-8");
		
		String idxParam = request.getParameter("idx");
		String name = request.getParameter("name");
		String classNoParam = request.getParameter("classNo");
		String search = request.getParameter("search");
		
		int idx;
		int classNo;
		
		try {
			idx = Integer.parseInt(idxParam);
			classNo = Integer.parseInt(classNoParam);
			
			if(idx <=0 || classNo <= 0) {
				response.sendError(400, "잘못된 번호입니다.");
				return;
			}
			
		}catch(NumberFormatException e) {
			response.sendError(400, "잘못된 번호입니다.");
			return;
		}
		

		try {
		    name = ClipArtInputValidator.validateName(name);
		    search = ClipArtInputValidator.validateSearch(search);
		
		} catch (IllegalArgumentException e) {
		    response.sendError(400, e.getMessage());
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
		
		String originalFileName = null;
		String savedFileName = null;
		Path savedPath = null;
		
		ClipArtDAO dao = new ClipArtDAO();
		
		try {
			ClipArt existing = dao.getClipArtByIdx(idx); //수정 대상이 실제로 존재하는지 확인
			
			if(existing == null) {
				response.sendError(404, "클립아트를 찾을 수 없습니다.");
				return;
			}
			
			if(imagePart != null && imagePart.getSize() > 0) { //이미지를 변경했다면
				

				try {
				    originalFileName = ImageStorageUtil.getOriginalFileName(
				        imagePart.getSubmittedFileName()
				    );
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
			     
				savedFileName = ImageStorageUtil.createSavedFileName(extension);
			     
			     Path uploadPath = ImageStorageUtil.getUploadPath();
			     
			     Files.createDirectories(uploadPath);
			     
			     savedPath = uploadPath.resolve(savedFileName);
			     
			     try(var input = imagePart.getInputStream()){ //기존 input은 try문이 끝나면서 닫힘 
			    	 Files.copy(input, savedPath);
			     }
			}
			
			int result = dao.updateClipArt(idx, name, classNo, search, originalFileName, savedFileName);
			
			if(result != 1) {
				throw new ServletException("수정할 데이터가 없습니다.");
			}
			
			if(savedFileName != null) {
				
				String oldFileName = existing.getSavedFileName();
				
				if(oldFileName != null && !oldFileName.equals(savedFileName)) {
					
					Path oldPath;

					try {
					    oldPath = ImageStorageUtil.resolveStoredFile(oldFileName);

					} catch (IllegalArgumentException e) {
					    getServletContext().log(
					        "허용되지 않은 이미지 경로: " + oldFileName, e
					    );
					    oldPath = null;
					}
					
					if(oldPath != null) {
						 try{
							 
							 int count = dao.countBySavedFileName(oldFileName);

						     if (count == 0) {
						    	 Files.deleteIfExists(oldPath);
						     }
						}catch(SQLException | IOException cleanupError) {
							getServletContext().log("기존 이미지 파일 정리 실패: " + oldFileName, cleanupError);
						}
					}				
				}
			}
			
		}catch(SQLException | IOException | ServletException e) {
			
			if(savedPath != null) {
				try {
					Files.deleteIfExists(savedPath);
				}catch(IOException cleanupError) {
					e.addSuppressed(cleanupError);
				}
			}
			
			throw new ServletException("클립아트 수정 실패", e);
		}
		
		response.sendRedirect(request.getContextPath()
				+ "/clipart/detail?idx=" + idx);
	}
}

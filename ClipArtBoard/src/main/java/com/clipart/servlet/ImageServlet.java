package com.clipart.servlet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import com.clipart.util.ImageStorageUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/clipart/image")
public class ImageServlet extends HttpServlet{
	
	@Override
	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException{
		
		String fileName = request.getParameter("file");
		
		if(fileName == null || !fileName.matches("[a-zA-Z0-9가-힣_.-]+")||
		   fileName.equals(".") || fileName.equals("..")) {
			
			response.sendError(400, "올바르지 않은 파일명입니다.");
			return;
		}
		


		Path imagePath;
		
		try {
		    imagePath = ImageStorageUtil.resolveStoredFile(fileName);
		
		} catch (IllegalArgumentException e) {
		    response.sendError(400, "올바르지 않은 이미지 경로입니다.");
		    return;
		}
		
		if (!Files.isRegularFile(
		        imagePath, LinkOption.NOFOLLOW_LINKS)) { //심볼릭 링크 제외(바로가기)
		
		    response.sendError(404, "이미지 파일을 찾을 수 없습니다.");
		    return;
		}

		String lowerName = fileName.toLowerCase();
		
		if(lowerName.endsWith(".jpg")||
				lowerName.endsWith(".jpeg")) {
			
			response.setContentType("image/jpeg"); //브라우저에 전달한 데이터 타입
			
		}else if(lowerName.endsWith(".png")) {
			response.setContentType("image/png");
		}else if(lowerName.endsWith(".gif")) {
			response.setContentType("image/gif");
		}else {
			response.sendError(400, "지원히지 않는 이미지 형식입니다.");
			return;
		}
		
		Files.copy(imagePath, response.getOutputStream()); //imagePath에 있는 파일 데이터 읽어서 브라우저로 전송
		
	}
}

package com.clipart.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = {
	    "/classes/add",
	    "/classes/update",
	    "/classes/delete",
	    "/clipart/add",
	    "/clipart/update",
	    "/clipart/delete",
	    "/logout",
	    "/login"
	})

public class CsrfFilter implements Filter{
	
	@Override
	public void doFilter(
			ServletRequest request,
			ServletResponse response,
			FilterChain chain)
			throws IOException, ServletException {
		
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;
		
		if(!"POST".equalsIgnoreCase(httpRequest.getMethod())) {
			chain.doFilter(request, response);
			return;
		}
		
		HttpSession session = httpRequest.getSession(false);
		
		String sessionToken = null;
		
		if(session != null) {
			sessionToken = (String) session.getAttribute("csrfToken");
		}
		

		long maxRequestSize = 6L * 1024 * 1024;
		
		long contentLength = httpRequest.getContentLengthLong();
		
		if (httpRequest.getContentType() != null
		        && httpRequest.getContentType().toLowerCase(
		            java.util.Locale.ROOT
		        ).startsWith("multipart/form-data")
		        && contentLength > maxRequestSize) {
		
		    httpResponse.sendError(
		        HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
		        "업로드 요청 크기가 6MiB를 초과했습니다."
		    );
		    return;
		}


			String contentType = httpRequest.getContentType();
			
			if (contentType != null &&
			        contentType.toLowerCase(java.util.Locale.ROOT)
			                   .startsWith("multipart/form-data")) {
			
			    try {
			        httpRequest.getParts(); //톰캣이 multipart 데이터를 파싱, MultipartConfig 제한 적용
			
			    } catch (IllegalStateException e) {
			
			        httpRequest.getServletContext().log(
			            "multipart 처리 중 오류 발생", e
			        );
			        
			        Throwable cause = e.getCause();
			        
			        boolean sizeExceeded = false;
			        
			        while(cause != null) {
			        	
			        	String causeName = cause.getClass().getName();
			        	
			        	if(causeName.equals(
			        			"org.apache.tomcat.util.http.fileupload.impl.SizeException")
			        		|| causeName.equals("org.apache.tomcat.util.http.fileupload.impl.FileSizeLimitExceededException")
			        		|| causeName.equals("org.apache.tomcat.util.http.fileupload.impl.SizeLimitExceededException")) {
			        		
			        		sizeExceeded = true;
			        		break;
			        	}
			        	
			        	cause = cause.getCause();
			        }
			        
			        if(sizeExceeded) {
			        	httpResponse.sendError(413, "업로드 크기 제한을 초과했습니다.");
			        }else {
			        	httpResponse.sendError(500, "multipart 요청을 처리하지 못했습니다.");
			        }
			        
			        return;
			    }
			}

		String requestToken = httpRequest.getParameter("csrfToken");
			
		if(sessionToken == null || requestToken == null || 
		   !MessageDigest.isEqual(sessionToken.getBytes(StandardCharsets.UTF_8), //MessageDigest: 바이트 배열 일치 여부 비교
		   requestToken.getBytes(StandardCharsets.UTF_8))) {
			
			httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "유효하지 않은 CSRF 토큰입니다.");
			return;
		}
		
		chain.doFilter(request, response);

	}
}

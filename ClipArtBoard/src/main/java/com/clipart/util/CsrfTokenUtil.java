package com.clipart.util;

import java.security.SecureRandom; 
import java.util.Base64;

import jakarta.servlet.http.HttpSession;

public class CsrfTokenUtil {
	
	private static final SecureRandom RANDOM = new SecureRandom();
	
	public static String getOrCreateToken(HttpSession session) {
		
		synchronized(session) { //병행 제어
			
			String token = (String) session.getAttribute("csrfToken");
			
			if(token == null) {
				byte[] bytes = new byte[32];
				
				RANDOM.nextBytes(bytes); //무작위 바이트 32개 생성
				
				token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
				
				session.setAttribute("csrfToken", token);
			}
			
			return token;
		}
	}
}

package com.clipart.util;

public class HtmlEscapeUtil {
	
	public static String escape(String text) {
		
		if(text == null) {
			return "";
		}
		
		return text.replace("&", "&amp;")
				   .replace("<", "&lt;")
				   .replace(">", "&gt;")
				   .replace("\"", "&quot;") //큰따옴표
				   .replace("'", "&#39;");
	}
}

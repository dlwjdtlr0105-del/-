package com.clipart.util;

public class ClipArtInputValidator {
	
	public static String validateName(String name) {
		
		if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "클립아트 이름을 입력하세요.");
        }

        name = name.trim();

        if (name.length() > 12) {
            throw new IllegalArgumentException(
                "클립아트 이름은 12자 이내여야 합니다.");
        }

        return name;
	}
	
	public static String validateSearch(String search) {

        if (search == null) {
            return "";
        }

        search = search.trim();

        if (search.length() > 12) {
            throw new IllegalArgumentException(
                "검색어는 12자 이내여야 합니다.");
        }

        return search;
	}
}

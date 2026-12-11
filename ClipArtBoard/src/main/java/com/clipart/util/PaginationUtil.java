package com.clipart.util;

public class PaginationUtil {
	
	public static final int PAGE_SIZE = 8;

    public static int parsePage(String pageParam) {

        if (pageParam == null) {
            return 1;
        }

        try {
            int page = Integer.parseInt(pageParam);

            return page < 1 ? 1 : page;

        } catch (NumberFormatException e) {
            return 1;
        }
    }

    public static int calculateTotalPages(int totalCount) {

        return totalCount / PAGE_SIZE
                + (totalCount % PAGE_SIZE == 0 ? 0 : 1); //나머지있으면 페이지 추가
    }

    public static int adjustPage(int page, int totalPages) {

        if (totalPages == 0) {
            return 1;
        }

        return Math.min(page, totalPages);
    }

}

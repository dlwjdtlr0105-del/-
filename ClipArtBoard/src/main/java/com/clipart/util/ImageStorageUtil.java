
package com.clipart.util;

import java.nio.file.Path;
import java.util.UUID;

public class ImageStorageUtil {

    private static final Path UPLOAD_PATH =
            Path.of("C:\\ClipArtBoardUploads")
                .toAbsolutePath()
                .normalize();

    public static Path getUploadPath() {
        return UPLOAD_PATH;
    }

    // 원본 파일명에서 경로 제거
    public static String getOriginalFileName(String submittedName) {

        if (submittedName == null || submittedName.isBlank()) {
            throw new IllegalArgumentException(
                "파일명이 올바르지 않습니다.");
        }

        String fileName = submittedName.replace("\\", "/");

        fileName = fileName.substring(
            fileName.lastIndexOf("/") + 1
        );

        if (fileName.isBlank()) {
            throw new IllegalArgumentException(
                "파일명이 올바르지 않습니다.");
        }

        return fileName;
    }

    // UUID 기반 저장 파일명 생성
    public static String createSavedFileName(String extension) {

        return UUID.randomUUID().toString() + extension;
    }
    

	public static Path resolveStoredFile(String savedFileName) {
	
	    if (savedFileName == null || savedFileName.isBlank()) {
	        throw new IllegalArgumentException(
	            "저장된 파일명이 올바르지 않습니다.");
	    }
	
	    Path filePath = UPLOAD_PATH
	            .resolve(savedFileName)
	            .normalize();
	
	    if (!filePath.startsWith(UPLOAD_PATH)
	            || filePath.equals(UPLOAD_PATH)) {
	
	        throw new IllegalArgumentException(
	            "허용되지 않은 이미지 경로입니다.");
	    }
	
	    return filePath;
	}

}

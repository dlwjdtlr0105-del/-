package com.clipart.util;

import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import jakarta.servlet.http.Part;

public class ImageValidator {
	public static String validateAndGetExtension(Part imagePart)
		throws IOException{
		
		//MIME 타입 확인
		String contentType = imagePart.getContentType();
		
		String expectedFormat;
		
		if("image/jpeg".equals(contentType)) {
			expectedFormat = "JPEG";
		}else if("image/png".equals(contentType)) {
			expectedFormat = "PNG";
		}else if("image/gif".equals(contentType)) {
			expectedFormat = "GIF";
		}else {
			throw new IllegalArgumentException("JPG, PNG, GIF 파일만 등록할 수 있습니다.");
		}
		
		//실제 이미지 형식 확인
		try(var input = imagePart.getInputStream(); //업로드한 파일의 바이트 스트림
			ImageInputStream imageInput = ImageIO.createImageInputStream(input)){ //이미지 처리용으로 감쌈
			
			if(imageInput == null) {
				throw new IllegalArgumentException("이미지를 읽을 수 없습니다.");
			}
			
			Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput); //업로드한 파일의 데이터에 맞는 리더를 찾음
			
			if(!readers.hasNext()) {
				throw new IllegalArgumentException("올바른 이미지 파일이 아닙니다.");
			}
			
			ImageReader reader = readers.next();
			
			try {
				reader.setInput(imageInput); //리더에게 어떤 이미지를 읽어야 하는지 지정
				
				String actualFormat = reader.getFormatName().toUpperCase(Locale.ROOT); //png or PNG -> PNG
																					   //Locale.Root: 언어 중립 로케일(국가나 언어데 따라 달라지는 표기, 처리 규칙을 나타내는 설정)
				
				//MIME 타입과 실제 형식 비교
				if(!expectedFormat.equals(actualFormat)) {
					throw new IllegalArgumentException("이미지 형식이 일치하지 않습니다.");
				}
				
				int width = reader.getWidth(0);
				int height = reader.getHeight(0);
				
				if(width <= 0 || height <= 0 ||
				   width > 4096 || height > 4096 || (long) width * height > 16_000_000L) {
				
					throw new IllegalArgumentException("이미지 해상도가 허용 범위를 초과했습니다.");
				}
				
				if(reader.read(0) == null) { //첫 번째 이미지 프레임을 디코딩
					throw new IllegalArgumentException("올바른 이미지 파일이 아닙니다.");
				}
				
			}catch(IOException e) {
				throw new IllegalArgumentException("이미지 팡리을 해석할 수 없습니다.",e);
			}finally {
				reader.dispose(); //이미지 리더가 사용한 내부자원 해제
			}	
		}
		
		//검증된 형식에 따라 확장자 변환
		return switch(expectedFormat) {
			case "JPEG" -> ".jpg";
			case "PNG" -> ".png";
			case "GIF" -> ".gif";
			default -> throw new IllegalArgumentException("지원하지 않는 이미지 형식입니다.");
		};
	}
}

package com.clipart.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest; //해시값 비교(저장된 해시값 vs 입력 해시값)
import java.security.SecureRandom;
import java.util.Base64; //바이트 배열을 Base64 문자열로 or Base64 문자열을 바이트 배열로

import javax.crypto.SecretKeyFactory; // 지정한 알고리즘으로 실제 키 연산을 수행 
import javax.crypto.spec.PBEKeySpec; // 비밀번호, Salt, 반복 횟수, 출력 길이 등의 조건을 전달

public class PasswordUtil {
	
	private static final int ITERATIONS = 600_000; //final: 한 번 초기화 뒤 변경 못함, static: 객체 생성하지 않고 클래스에 속하는 값
												   //PBKDF2를 60만회 반복
	private static final int SALT_LENGTH = 16; //Salt: 비밀번호마다 무작위로 생성하는 값, 같은 비번도 다른 결과, 바이트
	private static final int KEY_LENGTH = 256; //비트. PBEKeySpec 생성자는 키 길이를 비트 단위로 받음
	
	public static String hashPassword(String password) //회원가입
			throws GeneralSecurityException{
		
		byte[] salt = new byte[SALT_LENGTH];
		
		SecureRandom random = new SecureRandom();
		random.nextBytes(salt); //salt 배열의 16바이트를 무작위 값으로 채움
		
		byte[] hash = deriveKey(password, salt, ITERATIONS);
		
		return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
		//600000: Salt문자열: 해시문자열
		
	}
	
	public static boolean verifyPassword(String password, String storedHash) //로그인
			throws GeneralSecurityException{
		
		if(password == null || storedHash == null) {
			return false;
		}
		
		String[] parts = storedHash.split(":");
		
		if(parts.length != 3) {
			return false;
		}
		
		try {
			int iterations = Integer.parseInt(parts[0]);
			
			if(iterations != ITERATIONS) {
				return false;
			}
			
			byte[] salt = Base64.getDecoder().decode(parts[1]);
			byte[] originalHash = Base64.getDecoder().decode(parts[2]);
			
			if(salt.length != SALT_LENGTH || originalHash.length != KEY_LENGTH / 8) {
				return false;
			}
			
			byte[] inputHash = deriveKey(password, salt, iterations); //DB에서 가져온 기존 Salt 이용
			
			return MessageDigest.isEqual(originalHash, inputHash);
			
		}catch(IllegalArgumentException e) {
			return false;
		}
		
	}
	
	private static byte[] deriveKey(String password, byte[] salt, int iterations) //실제 PBKDF2 해싱 연산
			 throws GeneralSecurityException{
		
		PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH);
		
		try {
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256"); //사용할 알고리즘. PBKDF2는 키 유도 함수
			
			return factory.generateSecret(spec).getEncoded(); //PBKDF2 연산 실행후 바이트 배열로 가져옴
			
		}finally {
			spec.clearPassword();
		}
	}
	
}

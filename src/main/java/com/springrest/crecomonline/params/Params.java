package com.springrest.crecomonline.params;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

import javax.crypto.spec.SecretKeySpec;

public class Params {
	
	public static final String USERS_COLLECTION_NAME = "users";
	public static final String ADMINS_COLLECTION_NAME = "admins";
	public static final String TESTS_COLLECTION_NAME = "tests";
	public static final String PRACTICE_PAPERS_COLLECTION_NAME = "practice_papers";
	public static final String PARAMS_COLLECTION_NAME = "params";
	
	public static final String PASSWORD_ENCRYPTION_SECRET_KEY = "CrecomOnline2023";
	public static SecretKeySpec SECRET_KEY_SPEC = getSecretKey(PASSWORD_ENCRYPTION_SECRET_KEY);
	
	static SecretKeySpec getSecretKey(String key) {
	
		try {
	           byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
	           MessageDigest sha = MessageDigest.getInstance("SHA-1");
	           keyBytes = sha.digest(keyBytes);
	           keyBytes = Arrays.copyOf(keyBytes, 16);
	            
	           return new SecretKeySpec(keyBytes, "AES");
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
		
		return null;
		
	}
	

}

package com.springrest.crecomonline.services;

import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class GlobalServices {

	public void log(String msg) {

		System.out.println(msg);

	}

	public String encryptString(String valueToEncrypt, SecretKeySpec secretKey) throws Exception {

		Cipher cipher = Cipher.getInstance("AES");
		cipher.init(Cipher.ENCRYPT_MODE, secretKey);

		return Base64.getEncoder().encodeToString(cipher.doFinal(valueToEncrypt.getBytes("UTF-8")));

	}

	public String decryptString(String valueToDecrypt, SecretKeySpec secretKey) throws Exception {

		Cipher cipher = Cipher.getInstance("AES");
		cipher.init(Cipher.DECRYPT_MODE, secretKey);
		return new String(cipher.doFinal(Base64.getDecoder().decode(valueToDecrypt)));

	}

}

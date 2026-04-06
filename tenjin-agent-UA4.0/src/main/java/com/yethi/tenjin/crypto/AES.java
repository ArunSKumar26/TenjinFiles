package com.yethi.tenjin.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AES implements CipherInterface {

	private SecretKeySpec secretKey;

	@Override
	public String encryptData(final String strToEncrypt) {

		try {
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

			cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(new byte[16]));

			return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));

		} catch (Exception e) {
			log.error("Error while encrypting data ==> {}", e.getMessage());
		}

		return strToEncrypt;
	}

	@Override
	public String decryptData(final String strToDecrypt) {
		try {
			log.debug("Performing the Decryption of the Data: {}", strToDecrypt);
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

			cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(new byte[16]));

			return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)));

		} catch (Exception e) {
			log.error("Error while decrypting data ==> {}", e.getMessage());
		}

		return strToDecrypt;
	}

	public void setKey(String aesKey) {

		try {
			byte[] key = aesKey.getBytes(StandardCharsets.UTF_8);
			key = MessageDigest.getInstance("SHA-1").digest(key);
			key = Arrays.copyOf(key, 16);

			secretKey = new SecretKeySpec(key, "AES");

		} catch (NoSuchAlgorithmException e) {
			log.error("Error while processing key. " + e.getMessage());
			e.printStackTrace();
		}
	}

	private SecretKeySpec generateKey(String keyString) {

		SecretKeySpec secKey = null;

		try {
			byte[] key = keyString.getBytes(StandardCharsets.UTF_8);
			key = MessageDigest.getInstance("SHA-1").digest(key);
			key = Arrays.copyOf(key, 16);

			secKey = new SecretKeySpec(key, "AES");

		} catch (NoSuchAlgorithmException e) {
			log.error("Error occured while processing generate key. " + e.getMessage());
			e.printStackTrace();
		}

		return secKey;
	}

}

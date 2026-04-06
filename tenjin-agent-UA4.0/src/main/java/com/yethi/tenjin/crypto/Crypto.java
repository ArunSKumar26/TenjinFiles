package com.yethi.tenjin.crypto;

public class Crypto {

	private String getDecryptedAESkey(String encryptedAESKey) {

		return new RSA().decryptData(encryptedAESKey);
	}

	public String getDecryptedData(String aesKey, String data) {

		AES aes = new AES();
		aes.setKey(getDecryptedAESkey(aesKey));

		return aes.decryptData(data);
	}

	public String getEncryptedData(String aesKey, String data) {

		AES aes = new AES();
		aes.setKey(getDecryptedAESkey(aesKey));

		return aes.encryptData(data);

	}

}

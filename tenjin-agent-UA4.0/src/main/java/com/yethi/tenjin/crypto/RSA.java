package com.yethi.tenjin.crypto;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.crypto.Cipher;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RSA implements CipherInterface {

	@Override
	public String encryptData(String data) {

		String encodedEncryptedMessage = null;
		try {
			Cipher encryptCipher = Cipher.getInstance("RSA");

			encryptCipher.init(Cipher.ENCRYPT_MODE, getPublicKey(CryptoKey.RSA_PUBLIC_KEY.keyValue));

			byte[] secretMessageBytes = data.getBytes(StandardCharsets.UTF_8);
			byte[] encryptedMessageBytes = encryptCipher.doFinal(secretMessageBytes);

			encodedEncryptedMessage = Base64.getEncoder().encodeToString(encryptedMessageBytes);

		} catch (Exception e) {
			log.error("Error while Encrypting data, Error message ==> {}", e.getMessage());

		}

		return encodedEncryptedMessage;
	}

	@Override
	public String decryptData(String encodedEncryptedMessage) {

		log.debug("Decrypting the AES key.....");

		byte[] decryptedMessageBytes = null;

		try {
			byte[] encryptedMessageBytes = Base64.getDecoder().decode(encodedEncryptedMessage);

			Cipher decryptCipher = Cipher.getInstance("RSA");

			decryptCipher.init(Cipher.DECRYPT_MODE, getPrivateKey(CryptoKey.RSA_PRIVATE_KEY.keyValue));
			decryptedMessageBytes = decryptCipher.doFinal(encryptedMessageBytes);

		} catch (Exception e) {
			log.error("Error while Decrypting data, Error message ==> {}", e.getMessage());
			// throw new ServerException("Error while decrypting data");
		}

		String decryptedkey = new String(decryptedMessageBytes, StandardCharsets.UTF_8);

		return decryptedkey;
	}

	private PublicKey getPublicKey(String publicKey) throws InvalidKeySpecException, NoSuchAlgorithmException {

		X509EncodedKeySpec publicKeySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(publicKey));
		return KeyFactory.getInstance("RSA").generatePublic(publicKeySpec);
	}

	private PrivateKey getPrivateKey(String privateKey) throws InvalidKeySpecException, NoSuchAlgorithmException {

		PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKey));
		return KeyFactory.getInstance("RSA").generatePrivate(privateKeySpec);
	}
}

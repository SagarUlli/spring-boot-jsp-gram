package org.jsp.jsp_gram.helper;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Razorpay checkout signature: HMAC-SHA256 of "orderId|paymentId", hex encoded. */
public final class RazorpaySignature {

	private RazorpaySignature() {
	}

	public static boolean isValid(String orderId, String paymentId, String signature, String secret) {

		if (orderId == null || paymentId == null || signature == null) {
			return false;
		}

		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
			byte[] digest = mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8));

			// Constant-time comparison
			return MessageDigest.isEqual(HexFormat.of().formatHex(digest).getBytes(StandardCharsets.UTF_8),
					signature.getBytes(StandardCharsets.UTF_8));

		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("HmacSHA256 unavailable", e);
		}
	}
}

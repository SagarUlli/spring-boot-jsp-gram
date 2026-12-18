package org.jsp.jsp_gram.helper;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RazorpaySignatureTest {

	// HMAC-SHA256("order_123|pay_456", "test_secret"), generated independently
	private static final String VALID = "6c343620f1910da483982cf25b9dc33d709afdd25930f08964ef60b65aefa831";

	@Test
	void acceptsGenuineSignature() {
		assertTrue(RazorpaySignature.isValid("order_123", "pay_456", VALID, "test_secret"));
	}

	@Test
	void rejectsTamperedPaymentId() {
		assertFalse(RazorpaySignature.isValid("order_123", "pay_999", VALID, "test_secret"));
	}

	@Test
	void rejectsWrongSecret() {
		assertFalse(RazorpaySignature.isValid("order_123", "pay_456", VALID, "other_secret"));
	}

	@Test
	void rejectsMissingFields() {
		assertFalse(RazorpaySignature.isValid(null, "pay_456", VALID, "test_secret"));
		assertFalse(RazorpaySignature.isValid("order_123", "pay_456", null, "test_secret"));
	}
}

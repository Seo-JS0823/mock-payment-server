package com.mock_pg.payment.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record Payment(
		String paymentKey,
		String orderId,
		Long amount,
		PaymentStatus status,
		String failureCode,
		LocalDateTime processedAt
) {
	public static Payment approve(String orderId, Long amount, LocalDateTime now) {
		return new Payment(
				UUID.randomUUID().toString(),
				orderId,
				amount,
				PaymentStatus.APPROVED,
				null,
				now
		);
	}
	
	public static Payment decline(String orderId, Long amount, LocalDateTime now) {
		return new Payment(
				UUID.randomUUID().toString(),
				orderId,
				amount,
				PaymentStatus.DECLINED,
				"CARD_DECLINED",
				now
		);
	}
}

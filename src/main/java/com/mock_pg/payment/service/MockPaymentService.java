package com.mock_pg.payment.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.mock_pg.payment.model.MockScenario;
import com.mock_pg.payment.model.Payment;
import com.mock_pg.payment.model.PaymentException;
import com.mock_pg.payment.model.Requests.ConfirmRequest;

@Service
public class MockPaymentService {

	private final ConcurrentHashMap<String, Payment> payments = new ConcurrentHashMap<>();
	
	private final long latencyMinMs;
	
	private final long latencyMaxMs;
	
	private final long delayMs;
	
	private final long hangMs;
	
	public MockPaymentService(
			@Value("${mock-pg.latency-min-ms}") long latencyMinMs,
			@Value("${mock-pg.latency-max-ms}") long latencyMaxMs,
			@Value("${mock-pg.delay-ms}") long delayMs,
			@Value("${mock-pg.hang-ms}") long hangMs
	) {
		if (latencyMinMs < 0 || latencyMaxMs < latencyMinMs) {
			throw new IllegalStateException(
					"mock-pg.latency-min-ms 는 0 이상, latency-max-ms 는 min 이상이어야 합니다."
			);
		}
		
		this.latencyMinMs = latencyMinMs;
		this.latencyMaxMs = latencyMaxMs;
		this.delayMs = delayMs;
		this.hangMs = hangMs;
	}
	
	public Payment confirm(ConfirmRequest request, MockScenario scenario) {
		validate(request);
		
		// 실제 PG 처리 시간 흉내
		sleep(randomLatency());
		
		// 1. 처리 전 실패
		if (scenario == MockScenario.ERROR) {
			throw new PaymentException(HttpStatus.INTERNAL_SERVER_ERROR, "PG_INTERNAL_ERROR");
		}
		
		// 처리 전 지연
		if (scenario == MockScenario.DELAY) {
			sleep(delayMs);
		}
		
		// 멱등 처리
		// computeIfAbsent는 같은 키에 대해 원자적으로 동작 → 동시 요청에도 결과는 하나
		Payment payment = payments.computeIfAbsent(request.orderId(), id -> scenario == MockScenario.DECLINE
				? Payment.decline(id, request.amount(), LocalDateTime.now())
				: Payment.approve(id, request.amount(), LocalDateTime.now())
		);
		
		// 같은 주문번호인데 금액이 다르면 위조나 버그 → 거부
		if (!payment.amount().equals(request.amount())) {
			throw new PaymentException(HttpStatus.CONFLICT, "AMOUNT_MISMATCH");
		}
		
		// 승인은 저장했지만 응답은 늦게
		if (scenario == MockScenario.APPROVE_THEN_HANG) {
			sleep(hangMs);
		}
		
		return payment;
	}
	
	public Optional<Payment> findByOrderId(String orderId) {
		return Optional.ofNullable(payments.get(orderId));
	}
	
	private long randomLatency() {
		if (latencyMaxMs <= 0) {
			return 0;
		}
		
		return ThreadLocalRandom.current().nextLong(latencyMinMs, latencyMaxMs + 1);
	}
	
	private void validate(ConfirmRequest request) {
		boolean usable =
				request.orderId() == null
		||  request.orderId().isBlank()
		||  request.amount() == null
		||  request.amount() <= 0;
		
		if (usable) {
			throw new PaymentException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
		}
	}
	
	private void sleep(long ms) {
		if (ms <= 0) {
			return;
		}
		
		try {
			Thread.sleep(ms);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}

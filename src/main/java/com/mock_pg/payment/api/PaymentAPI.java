package com.mock_pg.payment.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mock_pg.payment.model.MockScenario;
import com.mock_pg.payment.model.Payment;
import com.mock_pg.payment.model.Requests.ConfirmRequest;
import com.mock_pg.payment.service.MockPaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/payments")
public class PaymentAPI {

	private final MockPaymentService service;
	
	// 결제 승인
	@PostMapping("/confirm")
	public Payment confirm(
			@RequestHeader(value = "X-Mock-Scenario", defaultValue = "SUCCESS") MockScenario scenario,
			@RequestBody ConfirmRequest request
	) {
		return service.confirm(request, scenario);
	}
	
	@GetMapping("/orders/{orderId}")
	public ResponseEntity<Payment> find(
			@PathVariable("orderId") String orderId
	) {
		return service.findByOrderId(orderId)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}
}

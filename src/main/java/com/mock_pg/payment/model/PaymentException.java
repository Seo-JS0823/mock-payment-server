package com.mock_pg.payment.model;

import org.springframework.http.HttpStatus;

public class PaymentException extends RuntimeException {

	private final HttpStatus status;
	
	private final String code;
	
	public PaymentException(HttpStatus status, String code) {
		super(code);
		this.status = status;
		this.code = code;
	}
	
	public HttpStatus getStatus() { return status; }
	public String getCode() { return code; }
}

package com.mock_pg.payment.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class Requests {
	public record ConfirmRequest(
			@NotBlank String orderId,
			@NotNull @Positive Long amount
	) {}
}

package com.alumni.system.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonationCreateRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.0", message = "Donation amount must be at least 1")
    private BigDecimal amount;

    @Size(max = 10)
    private String currency;

    @Size(max = 255)
    private String purpose;

    @NotBlank(message = "Payment method is required")
    private String paymentMethod;

    @NotBlank(message = "Transaction reference is required")
    private String transactionRef;

    @JsonProperty("isAnonymous")
    private boolean isAnonymous;
}

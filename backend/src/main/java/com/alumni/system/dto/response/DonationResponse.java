package com.alumni.system.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonationResponse {

    private Long donationId;
    private Long donorUserId;
    private String donorName; // null if isAnonymous is true
    private BigDecimal amount;
    private String currency;
    private String purpose;
    private String paymentMethod;
    private String transactionRef;
    private String paymentStatus;

    @JsonProperty("isAnonymous")
    private boolean isAnonymous;

    private LocalDateTime donatedAt;
}

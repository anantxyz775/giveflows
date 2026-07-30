package com.giveflow.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Payload for POST /api/donate.
 * Note: the donor's identity for authorization purposes always comes from the
 * validated JWT (SecurityContext), never from client input. donorName/donorEmail
 * here are just the display values to print on the receipt (defaulted from the
 * account if omitted) — this lets someone donate "on behalf of" another name.
 * panNumber is intentionally unvalidated by annotation (blank is valid — it just
 * means "no 80G deduction claimed"); format is checked in the service layer only
 * when non-blank.
 */
public record DonateRequest(

        @NotNull(message = "ngoId is required")
        Long ngoId,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "1", message = "amount must be greater than 0")
        BigDecimal amount,

        String donorName,

        String donorEmail,

        String paymentMethod,

        String panNumber
) {
}

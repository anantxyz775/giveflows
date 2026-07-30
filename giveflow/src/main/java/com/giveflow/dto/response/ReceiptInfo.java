package com.giveflow.dto.response;

import lombok.Builder;

/** Nested under DonateResponse.receipt — matches json.receipt.receiptNo / receiptUrl in the frontend. */
@Builder
public record ReceiptInfo(
        String receiptNo,
        String receiptUrl
) {
}

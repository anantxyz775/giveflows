package com.giveflow.dto.response;

/**
 * Response for POST /api/donate: {"success": true, "receipt": {"receiptNo": ..., "receiptUrl": ...}}
 */
public record DonateResponse(boolean success, ReceiptInfo receipt) {
    public static DonateResponse of(ReceiptInfo receipt) {
        return new DonateResponse(true, receipt);
    }
}

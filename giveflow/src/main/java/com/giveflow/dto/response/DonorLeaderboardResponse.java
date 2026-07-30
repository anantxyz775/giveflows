package com.giveflow.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.giveflow.repository.DonationRepository.DonorLeaderboardRow;
import lombok.Builder;

import java.math.BigDecimal;

/**
 * One row of the donor leaderboard. Field names are snake_case on the wire
 * (donation_count, total_amount) to match the existing frontend's
 * `d.donation_count` / `d.total_amount` accessors without any JS changes.
 */
@Builder
public record DonorLeaderboardResponse(

        String name,

        @JsonProperty("donation_count")
        long donationCount,

        @JsonProperty("total_amount")
        BigDecimal totalAmount
) {
    public static DonorLeaderboardResponse fromRow(DonorLeaderboardRow row) {
        return DonorLeaderboardResponse.builder()
                .name(row.getName())
                .donationCount(row.getDonationCount())
                .totalAmount(row.getTotalAmount())
                .build();
    }
}

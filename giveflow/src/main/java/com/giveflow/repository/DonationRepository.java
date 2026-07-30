package com.giveflow.repository;

import com.giveflow.entity.Donation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DonationRepository extends JpaRepository<Donation, UUID> {

    Optional<Donation> findByReceiptNo(String receiptNo);

    Page<Donation> findByNgoId(Long ngoId, Pageable pageable);

    Page<Donation> findByDonorId(UUID donorId, Pageable pageable);

    /**
     * Aggregates total given and donation count per donor, ranked highest-first.
     * Backs the public /api/leaderboard/donors endpoint.
     */
    @Query("""
           SELECT d.donor.fullName AS name,
                  COUNT(d) AS donationCount,
                  SUM(d.amount) AS totalAmount
           FROM Donation d
           GROUP BY d.donor.id, d.donor.fullName
           ORDER BY SUM(d.amount) DESC
           """)
    List<DonorLeaderboardRow> findDonorLeaderboard();

    /** Projection interface for the leaderboard aggregation query above. */
    interface DonorLeaderboardRow {
        String getName();
        Long getDonationCount();
        BigDecimal getTotalAmount();
    }
}

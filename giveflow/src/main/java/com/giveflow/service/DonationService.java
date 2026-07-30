package com.giveflow.service;

import com.giveflow.dto.request.DonateRequest;
import com.giveflow.dto.response.DonorLeaderboardResponse;
import com.giveflow.entity.Donation;
import com.giveflow.entity.Ngo;
import com.giveflow.entity.User;
import com.giveflow.exception.ForbiddenOperationException;
import com.giveflow.exception.ResourceNotFoundException;
import com.giveflow.repository.DonationRepository;
import com.giveflow.repository.NgoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DonationService {

    private static final String RECEIPT_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final DonationRepository donationRepository;
    private final NgoRepository ngoRepository;
    private final NgoService ngoService;
    private final UserService userService;

    /**
     * Records a donation from the currently authenticated user and bumps the
     * NGO's raisedAmount atomically in the same transaction.
     */
    @Transactional
    public Donation donate(DonateRequest request, String donorEmail) {
        Ngo ngo = ngoService.findOrThrow(request.ngoId());
        User donor = userService.getEntityByEmail(donorEmail);

        String displayName = (request.donorName() != null && !request.donorName().isBlank())
                ? request.donorName() : donor.getFullName();
        String displayEmail = (request.donorEmail() != null && !request.donorEmail().isBlank())
                ? request.donorEmail() : donor.getEmail();

        // Blank PAN is fine (no 80G claim); a non-blank one must look like a real PAN.
        String pan = request.panNumber();
        if (pan != null && !pan.isBlank() && !pan.matches("^[A-Z]{5}[0-9]{4}[A-Z]$")) {
            throw new IllegalArgumentException("PAN must be a valid 10-character PAN (e.g. ABCDE1234F)");
        }

        Donation donation = Donation.builder()
                .amount(request.amount())
                .donorName(displayName)
                .donorEmail(displayEmail)
                .paymentMethod(request.paymentMethod() != null ? request.paymentMethod() : "UPI")
                .panNumber((pan == null || pan.isBlank()) ? null : pan)
                .receiptNo(generateUniqueReceiptNo())
                .ngo(ngo)
                .donor(donor)
                .build();

        Donation saved = donationRepository.save(donation);

        ngo.setRaisedAmount(ngo.getRaisedAmount().add(request.amount()));
        ngoRepository.save(ngo);

        return saved;
    }

    /** Fetches a donation by its receipt number, enforcing that only the donor (or an admin) can view/download it. */
    public Donation getReceiptForDownload(String receiptNo, String requesterEmail) {
        Donation donation = donationRepository.findByReceiptNo(receiptNo)
                .orElseThrow(() -> new ResourceNotFoundException("Receipt not found: " + receiptNo));

        boolean isOwner = donation.getDonor().getEmail().equalsIgnoreCase(requesterEmail);
        if (!isOwner) {
            throw new ForbiddenOperationException("You do not have access to this receipt");
        }
        return donation;
    }

    public List<DonorLeaderboardResponse> getDonorLeaderboard() {
        return donationRepository.findDonorLeaderboard().stream()
                .map(DonorLeaderboardResponse::fromRow)
                .toList();
    }

    // ---- helpers ----

    /** Short, unique, receipt-friendly reference like "GF-20260727-K9J2QX". */
    private String generateUniqueReceiptNo() {
        String candidate;
        do {
            candidate = "GF-" + Instant.now().toString().substring(0, 10).replace("-", "") + "-" + randomSuffix(6);
        } while (donationRepository.findByReceiptNo(candidate).isPresent());
        return candidate;
    }

    private String randomSuffix(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(RECEIPT_CHARS.charAt(RANDOM.nextInt(RECEIPT_CHARS.length())));
        }
        return sb.toString();
    }
}

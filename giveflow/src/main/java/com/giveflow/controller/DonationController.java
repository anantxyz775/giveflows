package com.giveflow.controller;

import com.giveflow.dto.request.DonateRequest;
import com.giveflow.dto.response.DonateResponse;
import com.giveflow.dto.response.ReceiptInfo;
import com.giveflow.entity.Donation;
import com.giveflow.service.DonationService;
import com.giveflow.service.ReceiptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles making a donation and downloading its 80G receipt.
 * Both endpoints require authentication — donating is no longer a guest
 * checkout, and only the donor who made a donation can fetch its receipt.
 */
@RestController
@RequiredArgsConstructor
public class DonationController {

    private final DonationService donationService;
    private final ReceiptService receiptService;

    @PostMapping("/api/donate")
    public ResponseEntity<DonateResponse> donate(
            @Valid @RequestBody DonateRequest request,
            @AuthenticationPrincipal UserDetails principal) {

        Donation donation = donationService.donate(request, principal.getUsername());

        ReceiptInfo receipt = ReceiptInfo.builder()
                .receiptNo(donation.getReceiptNo())
                .receiptUrl("/api/receipts/" + donation.getReceiptNo() + "/download")
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(DonateResponse.of(receipt));
    }

    /**
     * Streams the receipt PDF. Requires a valid bearer token — since a plain
     * window.open() can't attach an Authorization header, the frontend fetches
     * this endpoint with fetch()+Authorization and opens the returned blob instead.
     */
    @GetMapping("/api/receipts/{receiptNo}/download")
    public ResponseEntity<byte[]> downloadReceipt(
            @PathVariable String receiptNo,
            @AuthenticationPrincipal UserDetails principal) {

        Donation donation = donationService.getReceiptForDownload(receiptNo, principal.getUsername());
        byte[] pdf = receiptService.generateReceiptPdf(donation);

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(receiptNo + ".pdf")
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(disposition);

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}

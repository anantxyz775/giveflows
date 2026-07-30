package com.giveflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * A single donation made by an authenticated donor (User) to an Ngo.
 * Every donation gets a unique receiptNo used to generate its 80G PDF receipt.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "donations")
public class Donation extends BaseEntity {

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    // Snapshot fields: the receipt shows what the donor typed at checkout time
    // (may differ from their account name/email, e.g. donating on someone else's behalf).
    @Column(name = "donor_name", nullable = false, length = 150)
    private String donorName;

    @Column(name = "donor_email", length = 150)
    private String donorEmail;

    @Column(name = "payment_method", length = 30)
    private String paymentMethod;

    /**
     * PAN provided for this specific donation's 80G receipt.
     * Optional — donors can give without a PAN, just without claiming the tax benefit.
     */
    @Column(name = "pan_number", length = 20)
    private String panNumber;

    /** Unique, unguessable reference used both as the display receipt number
     *  and as the public lookup key for the PDF download endpoint. */
    @Column(name = "receipt_no", nullable = false, unique = true, length = 40)
    private String receiptNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ngo_id", nullable = false)
    private Ngo ngo;

    // The authenticated account that made the donation (login is required to donate).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donor_id", nullable = false)
    private User donor;
}

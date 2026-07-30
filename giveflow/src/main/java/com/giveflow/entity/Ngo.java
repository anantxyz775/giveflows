package com.giveflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A verified NGO that donors can give to. This is a fixed, admin-managed
 * catalog — NGOs are seeded/managed by the platform, not created by end users.
 *
 * Uses a numeric (Long/IDENTITY) primary key rather than the UUID scheme used
 * elsewhere: the existing frontend embeds ngo.id directly, unquoted, inside
 * inline JS like onclick="openModal(${ngo.id}, ...)" — a UUID there would
 * break the generated JavaScript syntax.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(of = "id")
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "ngos")
public class Ngo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 80)
    private String category;

    @Column(length = 150)
    private String cause;

    @Column(length = 2000)
    private String description;

    @Column(length = 100)
    private String tagline;

    @Column(length = 100)
    private String city;

    @Column(length = 10)
    private String emoji;

    @Column(length = 20)
    private String color;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal goalAmount;

    @Column(nullable = false, precision = 14, scale = 2)
    @Builder.Default
    private BigDecimal raisedAmount = BigDecimal.ZERO;

    /** The NGO's registered 80G tax-exemption certificate code, printed on receipts. */
    @Column(name = "sec80g_code", length = 60)
    private String sec80gCode;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;
}

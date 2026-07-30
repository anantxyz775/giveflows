package com.giveflow.config;

import com.giveflow.entity.Ngo;
import com.giveflow.repository.NgoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Populates the NGO catalog on startup, matching the four organizations the
 * old frontend used as its hardcoded FALLBACK_NGOS. Runs after schema
 * creation (ddl-auto/Flyway) on both profiles, and is a no-op if NGOs
 * already exist — safe to run on every restart.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final NgoRepository ngoRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (ngoRepository.count() > 0) {
            return;
        }

        ngoRepository.saveAll(java.util.List.of(
                Ngo.builder()
                        .name("Akshaya Patra Foundation")
                        .category("Education & Nutrition")
                        .cause("School Mid-Day Meals")
                        .description("Eliminating classroom hunger by serving nutritious mid-day meals to government school children across India.")
                        .tagline("Feeding a child, educating a nation")
                        .city("Bengaluru")
                        .emoji("🍱")
                        .color("#ffaa00")
                        .goalAmount(new BigDecimal("500000"))
                        .raisedAmount(new BigDecimal("345000"))
                        .sec80gCode("80G-AKSHAYA-2026")
                        .active(true)
                        .build(),
                Ngo.builder()
                        .name("CRY – Child Rights and You")
                        .category("Child Welfare")
                        .cause("Child Rights & Education")
                        .description("Working to ensure happier, healthier, and safer childhoods for underprivileged children in rural and urban slums.")
                        .tagline("Every right, for every child")
                        .city("Mumbai")
                        .emoji("👧")
                        .color("#ff2d7a")
                        .goalAmount(new BigDecimal("300000"))
                        .raisedAmount(new BigDecimal("210000"))
                        .sec80gCode("80G-CRY-2026")
                        .active(true)
                        .build(),
                Ngo.builder()
                        .name("Goonj")
                        .category("Disaster Relief")
                        .cause("Rural Development & Clothing")
                        .description("Using under-utilized urban material as a tool to trigger development work and dignity in deep rural pockets.")
                        .tagline("Not just charity, dignity")
                        .city("New Delhi")
                        .emoji("👕")
                        .color("#00e5a0")
                        .goalAmount(new BigDecimal("400000"))
                        .raisedAmount(new BigDecimal("285000"))
                        .sec80gCode("80G-GOONJ-2026")
                        .active(true)
                        .build(),
                Ngo.builder()
                        .name("HelpAge India")
                        .category("Healthcare")
                        .cause("Elderly Care & Health")
                        .description("Providing free healthcare, cataract surgeries, and monthly rations to destitute and abandoned senior citizens.")
                        .tagline("Care that doesn't age")
                        .city("New Delhi")
                        .emoji("🩺")
                        .color("#00d4ff")
                        .goalAmount(new BigDecimal("250000"))
                        .raisedAmount(new BigDecimal("190000"))
                        .sec80gCode("80G-HELPAGE-2026")
                        .active(true)
                        .build()
        ));
    }
}

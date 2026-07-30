package com.giveflow.config;

import com.giveflow.entity.Ngo;
import com.giveflow.repository.NgoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final NgoRepository ngoRepository;

    @Override
    public void run(String... args) throws Exception {
        if (ngoRepository.count() == 0) {
            Ngo ngo1 = Ngo.builder()
                    .name("Hope Foundation")
                    .description("Providing education and healthcare to underprivileged children.")
                    .city("Delhi")
                    .verified(true)
                    .targetAmount(500000.0)
                    .raisedAmount(150000.0)
                    .build();

            Ngo ngo2 = Ngo.builder()
                    .name("Green Earth Alliance")
                    .description("Focusing on reforestation and environmental protection across India.")
                    .city("Mumbai")
                    .verified(true)
                    .targetAmount(1000000.0)
                    .raisedAmount(450000.0)
                    .build();

            ngoRepository.save(ngo1);
            ngoRepository.save(ngo2);
        }
    }
}
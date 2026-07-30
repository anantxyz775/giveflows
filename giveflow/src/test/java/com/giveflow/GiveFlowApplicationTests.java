package com.giveflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class GiveFlowApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the full Spring context (security, JPA, controllers) wires up correctly.
    }
}

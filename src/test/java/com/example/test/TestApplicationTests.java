package com.example.test;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Simple smoke test to verify that the Spring application context starts
 * with the current configuration and beans.
 */
@SpringBootTest
class TestApplicationTests {

    /** Loads the context; any startup failures will fail this test. */
    @Test
    void contextLoads() {
        // No assertions needed: if the context fails to start, the test fails.
    }

}

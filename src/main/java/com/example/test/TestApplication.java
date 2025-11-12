package com.example.test;

/**
 * Application entry point for the Spring Boot sample app.
 * <p>
 * Notes:
 * - SessionAutoConfiguration is excluded to avoid creating HTTP session infrastructure
 *   for this simple stateless demo application.
 * - Scheduling is enabled to allow {@link com.example.test.jobs.ProductIngestJob}
 *   to run on a fixed delay and ingest data periodically.
 */

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.session.SessionAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = { SessionAutoConfiguration.class })
@EnableScheduling
public class TestApplication {

    /**
     * Boots the Spring context and starts the embedded web server.
     *
     * @param args command line arguments (unused)
     */
    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);
    }

}

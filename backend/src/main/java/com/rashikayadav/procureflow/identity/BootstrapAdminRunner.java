package com.rashikayadav.procureflow.identity;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class BootstrapAdminRunner {
    @Bean
    ApplicationRunner createBootstrapAdmin(Environment environment, UserDirectoryService users) {
        return args -> {
            String email = environment.getProperty("APP_BOOTSTRAP_ADMIN_EMAIL", "").trim();
            String password = environment.getProperty("APP_BOOTSTRAP_ADMIN_PASSWORD", "");
            if (email.isEmpty() && password.isEmpty()) return;
            if (email.isEmpty() || password.isEmpty()) {
                throw new IllegalStateException("Both APP_BOOTSTRAP_ADMIN_EMAIL and APP_BOOTSTRAP_ADMIN_PASSWORD must be set together.");
            }
            users.createBootstrapAdmin(email, password);
        };
    }
}

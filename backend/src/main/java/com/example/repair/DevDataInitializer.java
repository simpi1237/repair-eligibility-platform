
package com.example.repair;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("dev")
public class DevDataInitializer {

    @Bean
    CommandLineRunner createTestUser(
            JdbcTemplate jdbc,
            PasswordEncoder encoder) {

        return args -> {

            jdbc.update("""
                INSERT INTO organisation
                    (organisation_name, organisation_code)
                VALUES (?, ?)
                ON CONFLICT (organisation_code) DO NOTHING
                """, "Demo Company", "DEMO");

            Long companyId = jdbc.queryForObject(
                    "SELECT company_id FROM organisation WHERE organisation_code = ?",
                    Long.class, "DEMO"
            );

            jdbc.update("""
                INSERT INTO app_role (company_id, role_name, description)
                VALUES (?, ?, ?)
                ON CONFLICT (company_id, role_name) DO NOTHING
                """, companyId, "ADMINISTRATOR", "Development administrator");

            Long roleId = jdbc.queryForObject(
                    "SELECT role_id FROM app_role WHERE company_id = ? AND role_name = ?",
                    Long.class, companyId, "ADMINISTRATOR"
            );

            jdbc.update("""
                INSERT INTO app_user
                    (company_id, role_id, full_name, email, password_hash)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (company_id, email) DO NOTHING
                """,
                    companyId,
                    roleId,
                    "Demo Admin",
                    "admin@demo.com",
                    encoder.encode("Demo@12345")
            );

            System.out.println("Development test user is ready.");
        };
    }
}

package com.example.repair;

import java.time.LocalDate;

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

            // 1. Create Demo Company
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

            // 2. Create Administrator Role
            jdbc.update("""
                INSERT INTO app_role
                    (company_id, role_name, description)
                VALUES (?, ?, ?)
                ON CONFLICT (company_id, role_name) DO NOTHING
                """,
                    companyId,
                    "ADMINISTRATOR",
                    "Development administrator"
            );

            Long roleId = jdbc.queryForObject(
                    "SELECT role_id FROM app_role WHERE company_id = ? AND role_name = ?",
                    Long.class, companyId, "ADMINISTRATOR"
            );

            // 3. Create Demo Admin User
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

            Long userId = jdbc.queryForObject(
                    "SELECT user_id FROM app_user WHERE company_id = ? AND LOWER(email) = LOWER(?)",
                    Long.class, companyId, "admin@demo.com"
            );

            // 4. Create Demo Branch
            jdbc.update("""
                INSERT INTO branch
                    (company_id, branch_code, branch_name)
                VALUES (?, ?, ?)
                ON CONFLICT (company_id, branch_code) DO NOTHING
                """,
                    companyId,
                    "BR001",
                    "Demo Main Branch"
            );

            Long branchId = jdbc.queryForObject(
                    "SELECT branch_id FROM branch WHERE company_id = ? AND branch_code = ?",
                    Long.class, companyId, "BR001"
            );

            // 5. Create Demo Extended Warranty Plan
            jdbc.update("""
                INSERT INTO service_plan
                    (company_id, plan_number, cover_start_date,
                     cover_end_date, is_active, plan_type)
                VALUES (?, ?, ?, ?, TRUE, ?)
                ON CONFLICT (company_id, plan_number) DO NOTHING
                """,
                    companyId,
                    "PLAN-EW-001",
                    LocalDate.now().minusYears(1),
                    LocalDate.now().plusYears(2),
                    "EW"
            );

            Long planId = jdbc.queryForObject(
                    "SELECT plan_id FROM service_plan WHERE company_id = ? AND plan_number = ?",
                    Long.class, companyId, "PLAN-EW-001"
            );

            // 6. Map Demo User to Demo Branch
            jdbc.update("""
                INSERT INTO user_branch
                    (company_id, user_id, branch_id)
                VALUES (?, ?, ?)
                ON CONFLICT (company_id, user_id, branch_id) DO NOTHING
                """,
                    companyId,
                    userId,
                    branchId
            );

            System.out.println("Development test user is ready.");
            System.out.println("Demo Branch ID: " + branchId);
            System.out.println("Demo Plan ID: " + planId);
        };
    }
}
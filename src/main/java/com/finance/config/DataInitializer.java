package com.finance.config;

import com.finance.entity.FinancialRecord;
import com.finance.entity.User;
import com.finance.enums.RecordType;
import com.finance.enums.Role;
import com.finance.enums.UserStatus;
import com.finance.repository.FinancialRecordRepository;
import com.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        log.info("Seeding initial data...");

        User admin = new User();
        admin.setName("Finance Admin");
        admin.setEmail("admin@finance.com");
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        userRepository.save(admin);

        User analyst = new User();
        analyst.setName("Sarah Analyst");
        analyst.setEmail("analyst@finance.com");
        analyst.setPassword(passwordEncoder.encode("Analyst@123"));
        analyst.setRole(Role.ANALYST);
        analyst.setStatus(UserStatus.ACTIVE);
        userRepository.save(analyst);

        User viewer = new User();
        viewer.setName("Bob Viewer");
        viewer.setEmail("viewer@finance.com");
        viewer.setPassword(passwordEncoder.encode("Viewer@123"));
        viewer.setRole(Role.VIEWER);
        viewer.setStatus(UserStatus.ACTIVE);
        userRepository.save(viewer);

        List<FinancialRecord> records = List.of(
            makeRecord(new BigDecimal("85000.00"), RecordType.INCOME,  "Salary",    LocalDate.now().minusDays(2),  "Monthly salary",    admin),
            makeRecord(new BigDecimal("12000.00"), RecordType.INCOME,  "Freelance", LocalDate.now().minusDays(5),  "Web design project",analyst),
            makeRecord(new BigDecimal("3500.00"),  RecordType.EXPENSE, "Rent",      LocalDate.now().minusDays(1),  "Office rent",       admin),
            makeRecord(new BigDecimal("1200.00"),  RecordType.EXPENSE, "Utilities", LocalDate.now().minusDays(3),  "Electricity bill",  admin),
            makeRecord(new BigDecimal("5400.00"),  RecordType.EXPENSE, "Software",  LocalDate.now().minusDays(7),  "Subscriptions",     analyst),
            makeRecord(new BigDecimal("25000.00"), RecordType.INCOME,  "Consulting",LocalDate.now().minusMonths(1),"Q4 consulting fee", admin),
            makeRecord(new BigDecimal("2300.00"),  RecordType.EXPENSE, "Marketing", LocalDate.now().minusMonths(1).plusDays(5), "Ads", analyst),
            makeRecord(new BigDecimal("72000.00"), RecordType.INCOME,  "Salary",    LocalDate.now().minusMonths(1).plusDays(2), "Monthly salary", admin),
            makeRecord(new BigDecimal("15000.00"), RecordType.INCOME,  "Investment",LocalDate.now().minusMonths(2).plusDays(8), "Dividend",       analyst),
            makeRecord(new BigDecimal("8000.00"),  RecordType.EXPENSE, "Travel",    LocalDate.now().minusMonths(2),"Business trip",     admin)
        );
        recordRepository.saveAll(records);

        log.info("Done. Login: admin@finance.com / Admin@123");
    }

    private FinancialRecord makeRecord(BigDecimal amount, RecordType type, String category,
                                       LocalDate date, String notes, User createdBy) {
        FinancialRecord r = new FinancialRecord();
        r.setAmount(amount);
        r.setType(type);
        r.setCategory(category);
        r.setDate(date);
        r.setNotes(notes);
        r.setCreatedBy(createdBy);
        r.setCreatedByName(createdBy.getName());
        r.setDeleted(false);
        return r;
    }
}

package kz.iitu.springlab.lab13;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@Profile("dev")
@Order(2)
public class DevLoanSeeder implements CommandLineRunner {
    private final LoanRepository loans;

    public DevLoanSeeder(LoanRepository loans) {
        this.loans = loans;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (loans.count() == 0) {
            loans.save(new Loan(LocalDate.now().minusDays(3), false));
            loans.save(new Loan(LocalDate.now().plusDays(7), false));
        }
    }
}

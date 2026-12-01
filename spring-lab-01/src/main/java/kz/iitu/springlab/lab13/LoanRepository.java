package kz.iitu.springlab.lab13;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByDueDateBeforeAndReturnedFalse(LocalDate date);
}

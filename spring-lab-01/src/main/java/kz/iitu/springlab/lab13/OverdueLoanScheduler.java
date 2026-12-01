package kz.iitu.springlab.lab13;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

@Component
public class OverdueLoanScheduler {
    private static final Logger log = LoggerFactory.getLogger(OverdueLoanScheduler.class);

    private final LoanRepository loans;

    public OverdueLoanScheduler(LoanRepository loans) {
        this.loans = loans;
    }

    @Scheduled(fixedDelay = 30, timeUnit = TimeUnit.SECONDS)
    public void reportOverdueLoans() {
        long count = loans.countByDueDateBeforeAndReturnedFalse(LocalDate.now());
        log.info("{} overdue loans (thread {})", count, Thread.currentThread().getName());
    }
}

package kz.iitu.springlab.lab13;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Async
    public CompletableFuture<Void> loanConfirmed(long loanId) {
        log.info("sending confirmation for loan {} on {}", loanId,
                Thread.currentThread().getName());
        try {
            Thread.sleep(2_000);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(ex);
        }
        return CompletableFuture.completedFuture(null);
    }

    public void loanConfirmedBySelfInvocation(long loanId) {
        log.info("calling async method from same class for loan {} on {}", loanId,
                Thread.currentThread().getName());
        loanConfirmed(loanId); // Self-invocation bypasses Spring's async proxy.
    }
}

package kz.iitu.springlab.lab13;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class Lab13TaskController {
    private static final Logger log = LoggerFactory.getLogger(Lab13TaskController.class);

    private final NotificationService notifications;

    public Lab13TaskController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping("/api/lab13/loans/{loanId}/confirm")
    public Map<String, Object> confirmLoan(@PathVariable long loanId) {
        String callerThread = Thread.currentThread().getName();
        log.info("loan confirmation requested for {} on {}", loanId, callerThread);
        notifications.loanConfirmed(loanId);
        return Map.of("accepted", true, "loanId", loanId, "thread", callerThread);
    }

    @GetMapping("/api/lab13/loans/{loanId}/confirm-self")
    public Map<String, Object> confirmLoanBySelfInvocation(@PathVariable long loanId) {
        String callerThread = Thread.currentThread().getName();
        log.info("self-invocation requested for {} on {}", loanId, callerThread);
        notifications.loanConfirmedBySelfInvocation(loanId);
        return Map.of("accepted", true, "loanId", loanId, "thread", callerThread);
    }
}

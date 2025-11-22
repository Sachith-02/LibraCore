package com.acme.lmp.circulation;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OverdueScheduler {

    private final LoanService loanService;

    @Scheduled(cron = "0 0 * * * *")
    public void markOverdueAndComputeFines() {
        loanService.markOverdueAndComputeFines();
    }
}

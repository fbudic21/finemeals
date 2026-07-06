package edu.unizg.foi.diplomski.fbudic21.finemeals.scheduler;

import edu.unizg.foi.diplomski.fbudic21.finemeals.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountDeletionScheduler {

    private final UserService userService;

    @Scheduled(cron = "${cron.schedule}")
    public void deleteDeactivatedAccounts() {
        userService.deleteDeactivatedAccountsWithCutoff();
    }
}

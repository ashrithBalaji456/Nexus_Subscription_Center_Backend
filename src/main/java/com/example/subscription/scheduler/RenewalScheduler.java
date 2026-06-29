package com.example.subscription.scheduler;

import com.example.subscription.entity.Subscription;
import com.example.subscription.entity.SubscriptionStatus;
import com.example.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.scheduler.enabled", havingValue = "true", matchIfMissing = true)
public class RenewalScheduler {

    private final SubscriptionRepository repository;

    // Runs every morning at 9:00 AM
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkUpcomingRenewals() {
        log.info("Starting scheduled subscription renewal check...");
        LocalDate today = LocalDate.now();
        LocalDate threeDaysFromNow = today.plusDays(3);

        // Find active subscriptions renewing between today and today+3 days
        List<Subscription> upcoming = repository.findByStatusAndRenewalDateBetween(
                SubscriptionStatus.ACTIVE, today, threeDaysFromNow);

        log.info("Found {} active subscriptions renewing within the next 3 days.", upcoming.size());

        for (Subscription sub : upcoming) {
            String timing;
            if (sub.getRenewalDate().equals(today)) {
                timing = "today";
            } else if (sub.getRenewalDate().equals(today.plusDays(1))) {
                timing = "tomorrow";
            } else {
                timing = "on " + sub.getRenewalDate();
            }

            log.warn("REMINDER SYSTEM // Subscription [{}] is renewing {}! Amount: {} {}",
                    sub.getServiceName(), timing, sub.getCurrency(), sub.getPrice());
        }
        log.info("Scheduled renewal check completed.");
    }
}

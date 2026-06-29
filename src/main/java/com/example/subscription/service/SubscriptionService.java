package com.example.subscription.service;

import com.example.subscription.context.ClientContext;
import com.example.subscription.dto.DashboardResponse;
import com.example.subscription.dto.SubscriptionRequest;
import com.example.subscription.dto.SubscriptionResponse;
import com.example.subscription.entity.PlanType;
import com.example.subscription.entity.Subscription;
import com.example.subscription.entity.SubscriptionStatus;
import com.example.subscription.exception.ResourceNotFoundException;
import com.example.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SubscriptionService handles the business logic.
 * Every operation fetches the active clientId from ClientContext and scopes
 * all queries to that client to provide isolated anonymous user accounts.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository repository;

    /**
     * Create a new subscription linked to the active thread's clientId.
     */
    @Transactional
    public SubscriptionResponse addSubscription(SubscriptionRequest request) {
        String clientId = ClientContext.getClientId();
        log.info("Adding new subscription for service: {} under clientId: {}", request.getServiceName(), clientId);
        
        Subscription subscription = Subscription.builder()
                .clientId(clientId) // Save the client identifier from thread context
                .serviceName(request.getServiceName())
                .provider(request.getProvider())
                .planType(request.getPlanType())
                .price(request.getPrice())
                .currency(request.getCurrency() != null ? request.getCurrency() : "INR")
                .purchaseDate(request.getPurchaseDate())
                .renewalDate(request.getRenewalDate())
                .autoRenew(request.getAutoRenew() != null ? request.getAutoRenew() : true)
                .notes(request.getNotes())
                .status(SubscriptionStatus.ACTIVE)
                .build();

        Subscription saved = repository.save(subscription);
        return mapToResponse(saved);
    }

    /**
     * Search and paginate subscriptions belonging only to the active clientId.
     */
    public Page<SubscriptionResponse> getAllSubscriptions(
            String name, PlanType plan, SubscriptionStatus status, String sortBy, int page, int size) {
        String clientId = ClientContext.getClientId();
        log.debug("Fetching subscriptions page={}, size={}, sortBy={}, name={}, plan={}, status={}, clientId={}",
                page, size, sortBy, name, plan, status, clientId);

        Sort sort = Sort.by(Sort.Direction.ASC, "id");
        if (sortBy != null && !sortBy.trim().isEmpty()) {
            sort = Sort.by(Sort.Direction.ASC, sortBy);
        }

        String searchPattern = (name == null || name.trim().isEmpty()) ? null : "%" + name.trim() + "%";
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Subscription> subscriptionPage = repository.searchAndFilter(clientId, searchPattern, plan, status, pageable);
        return subscriptionPage.map(this::mapToResponse);
    }

    /**
     * Fetch a subscription and verify ownership before returning it.
     */
    public SubscriptionResponse getSubscriptionById(Long id) {
        String clientId = ClientContext.getClientId();
        log.debug("Fetching subscription with id: {} for clientId: {}", id, clientId);
        
        Subscription subscription = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        
        // Ownership check: prevent details from leaking across client sessions
        if (!clientId.equals(subscription.getClientId())) {
            throw new ResourceNotFoundException("Subscription not found with id: " + id);
        }
        
        return mapToResponse(subscription);
    }

    /**
     * Update a subscription and verify ownership before applying edits.
     */
    @Transactional
    public SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request) {
        String clientId = ClientContext.getClientId();
        log.info("Updating subscription with id: {} for clientId: {}", id, clientId);
        
        Subscription subscription = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));

        // Ownership check
        if (!clientId.equals(subscription.getClientId())) {
            throw new ResourceNotFoundException("Subscription not found with id: " + id);
        }

        subscription.setServiceName(request.getServiceName());
        subscription.setProvider(request.getProvider());
        subscription.setPlanType(request.getPlanType());
        subscription.setPrice(request.getPrice());
        if (request.getCurrency() != null) {
            subscription.setCurrency(request.getCurrency());
        }
        subscription.setPurchaseDate(request.getPurchaseDate());
        subscription.setRenewalDate(request.getRenewalDate());
        if (request.getAutoRenew() != null) {
            subscription.setAutoRenew(request.getAutoRenew());
        }
        subscription.setNotes(request.getNotes());

        Subscription updated = repository.save(subscription);
        return mapToResponse(updated);
    }

    /**
     * Soft-delete (cancel) a subscription. Verifies ownership.
     */
    @Transactional
    public SubscriptionResponse cancelSubscription(Long id) {
        String clientId = ClientContext.getClientId();
        log.info("Cancelling subscription with id: {} for clientId: {}", id, clientId);
        
        Subscription subscription = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));

        // Ownership check
        if (!clientId.equals(subscription.getClientId())) {
            throw new ResourceNotFoundException("Subscription not found with id: " + id);
        }

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        Subscription saved = repository.save(subscription);
        return mapToResponse(saved);
    }

    /**
     * Retrieve active subscriptions for the client session.
     */
    public List<SubscriptionResponse> getActiveSubscriptions() {
        String clientId = ClientContext.getClientId();
        LocalDate today = LocalDate.now();
        List<Subscription> active = repository.findByClientIdAndStatusAndRenewalDateGreaterThanEqual(clientId, SubscriptionStatus.ACTIVE, today);
        return active.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Retrieve expired subscriptions for the client session.
     */
    public List<SubscriptionResponse> getExpiredSubscriptions() {
        String clientId = ClientContext.getClientId();
        LocalDate today = LocalDate.now();
        List<Subscription> expired = repository.findExpiredSubscriptions(clientId, today);
        return expired.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Retrieve client subscriptions renewing in the next 7 days.
     */
    public List<SubscriptionResponse> getSubscriptionsRenewingThisWeek() {
        String clientId = ClientContext.getClientId();
        LocalDate today = LocalDate.now();
        LocalDate endOfWeek = today.plusDays(7);
        List<Subscription> list = repository.findByClientIdAndStatusAndRenewalDateBetween(clientId, SubscriptionStatus.ACTIVE, today, endOfWeek);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Retrieve client subscriptions renewing today.
     */
    public List<SubscriptionResponse> getSubscriptionsRenewingToday() {
        String clientId = ClientContext.getClientId();
        LocalDate today = LocalDate.now();
        List<Subscription> list = repository.findByClientIdAndStatusAndRenewalDate(clientId, SubscriptionStatus.ACTIVE, today);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Retrieve client subscriptions renewing tomorrow.
     */
    public List<SubscriptionResponse> getSubscriptionsRenewingTomorrow() {
        String clientId = ClientContext.getClientId();
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Subscription> list = repository.findByClientIdAndStatusAndRenewalDate(clientId, SubscriptionStatus.ACTIVE, tomorrow);
        return list.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Calculate monthly cost equivalent for the client's active subscriptions.
     */
    public double calculateMonthlyCost() {
        String clientId = ClientContext.getClientId();
        List<Subscription> active = repository.findByClientIdAndStatusAndRenewalDateGreaterThanEqual(clientId, SubscriptionStatus.ACTIVE, LocalDate.now());
        double total = 0.0;
        for (Subscription sub : active) {
            if (sub.getPlanType() == PlanType.MONTHLY) {
                total += sub.getPrice();
            } else if (sub.getPlanType() == PlanType.YEARLY) {
                total += sub.getPrice() / 12.0;
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Calculate yearly cost projection for the client's active subscriptions.
     */
    public double calculateYearlyCost() {
        String clientId = ClientContext.getClientId();
        List<Subscription> active = repository.findByClientIdAndStatusAndRenewalDateGreaterThanEqual(clientId, SubscriptionStatus.ACTIVE, LocalDate.now());
        double total = 0.0;
        for (Subscription sub : active) {
            if (sub.getPlanType() == PlanType.MONTHLY) {
                total += sub.getPrice() * 12.0;
            } else if (sub.getPlanType() == PlanType.YEARLY) {
                total += sub.getPrice();
            }
        }
        return Math.round(total * 100.0) / 100.0;
    }

    /**
     * Compile dashboard stats aggregated per clientId.
     */
    public DashboardResponse getDashboardData() {
        String clientId = ClientContext.getClientId();
        LocalDate today = LocalDate.now();
        
        long activeCount = repository.findByClientIdAndStatusAndRenewalDateGreaterThanEqual(clientId, SubscriptionStatus.ACTIVE, today).size();
        long expiredCount = repository.findExpiredSubscriptions(clientId, today).size();
        long renewingThisWeekCount = repository.findByClientIdAndStatusAndRenewalDateBetween(clientId, SubscriptionStatus.ACTIVE, today, today.plusDays(7)).size();
        double monthlyCost = calculateMonthlyCost();
        double yearlyCost = calculateYearlyCost();

        return DashboardResponse.builder()
                .activeSubscriptions(activeCount)
                .expiredSubscriptions(expiredCount)
                .renewingThisWeek(renewingThisWeekCount)
                .monthlyCost(monthlyCost)
                .yearlyCost(yearlyCost)
                .build();
    }

    /**
     * Find highest cost active subscription for the client.
     */
    public SubscriptionResponse getHighestCostSubscription() {
        String clientId = ClientContext.getClientId();
        Subscription sub = repository.findHighestPricedActive(clientId);
        if (sub == null) {
            return null;
        }
        return mapToResponse(sub);
    }

    /**
     * Find lowest cost active subscription for the client.
     */
    public SubscriptionResponse getLowestCostSubscription() {
        String clientId = ClientContext.getClientId();
        Subscription sub = repository.findLowestPricedActive(clientId);
        if (sub == null) {
            return null;
        }
        return mapToResponse(sub);
    }

    /**
     * Get average monthly cost for the client.
     */
    public double getAverageCost() {
        String clientId = ClientContext.getClientId();
        List<Subscription> active = repository.findByClientIdAndStatusAndRenewalDateGreaterThanEqual(clientId, SubscriptionStatus.ACTIVE, LocalDate.now());
        if (active.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (Subscription sub : active) {
            if (sub.getPlanType() == PlanType.MONTHLY) {
                total += sub.getPrice();
            } else {
                total += sub.getPrice() / 12.0;
            }
        }
        double avg = total / active.size();
        return Math.round(avg * 100.0) / 100.0;
    }

    /**
     * Get active count for the client.
     */
    public long getActiveCount() {
        String clientId = ClientContext.getClientId();
        return repository.findByClientIdAndStatusAndRenewalDateGreaterThanEqual(clientId, SubscriptionStatus.ACTIVE, LocalDate.now()).size();
    }

    /**
     * Export all client-specific records to CSV.
     */
    public String exportToCsv() {
        String clientId = ClientContext.getClientId();
        List<Subscription> list = repository.findByClientId(clientId);
        
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Service Name,Provider,Plan Type,Price,Currency,Purchase Date,Renewal Date,Status,Auto Renew,Notes\n");
        for (Subscription s : list) {
            csv.append(s.getId()).append(",")
               .append(escapeCsvField(s.getServiceName())).append(",")
               .append(escapeCsvField(s.getProvider())).append(",")
               .append(s.getPlanType()).append(",")
               .append(s.getPrice()).append(",")
               .append(s.getCurrency()).append(",")
               .append(s.getPurchaseDate()).append(",")
               .append(s.getRenewalDate()).append(",")
               .append(s.getStatus()).append(",")
               .append(s.getAutoRenew()).append(",")
               .append(escapeCsvField(s.getNotes() != null ? s.getNotes() : "")).append("\n");
        }
        return csv.toString();
    }

    private String escapeCsvField(String val) {
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    /**
     * Renew subscription. Verifies ownership.
     */
    @Transactional
    public SubscriptionResponse renewSubscription(Long id) {
        String clientId = ClientContext.getClientId();
        log.info("Renewing subscription with id: {} for clientId: {}", id, clientId);
        
        Subscription subscription = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));

        // Ownership check
        if (!clientId.equals(subscription.getClientId())) {
            throw new ResourceNotFoundException("Subscription not found with id: " + id);
        }

        LocalDate baseDate = subscription.getRenewalDate();
        if (baseDate.isBefore(LocalDate.now())) {
            baseDate = LocalDate.now();
        }

        if (subscription.getPlanType() == PlanType.MONTHLY) {
            subscription.setRenewalDate(baseDate.plusMonths(1));
        } else if (subscription.getPlanType() == PlanType.YEARLY) {
            subscription.setRenewalDate(baseDate.plusYears(1));
        }

        subscription.setPurchaseDate(LocalDate.now());
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        Subscription saved = repository.save(subscription);
        return mapToResponse(saved);
    }

    /**
     * Hard-delete a subscription. Verifies ownership.
     */
    @Transactional
    public void hardDeleteSubscription(Long id) {
        String clientId = ClientContext.getClientId();
        log.info("Hard deleting subscription with id: {} for clientId: {}", id, clientId);
        
        Subscription subscription = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));

        // Ownership check
        if (!clientId.equals(subscription.getClientId())) {
            throw new ResourceNotFoundException("Subscription not found with id: " + id);
        }

        repository.delete(subscription);
    }

    private SubscriptionResponse mapToResponse(Subscription s) {
        return SubscriptionResponse.builder()
                .id(s.getId())
                .serviceName(s.getServiceName())
                .provider(s.getProvider())
                .planType(s.getPlanType())
                .price(s.getPrice())
                .currency(s.getCurrency())
                .purchaseDate(s.getPurchaseDate())
                .renewalDate(s.getRenewalDate())
                .status(s.getStatus())
                .autoRenew(s.getAutoRenew())
                .notes(s.getNotes())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}

package com.example.subscription.repository;

import com.example.subscription.entity.PlanType;
import com.example.subscription.entity.Subscription;
import com.example.subscription.entity.SubscriptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * SubscriptionRepository maps JPA queries to the PostgreSQL database.
 * Every query has been refactored to filter by the client's unique clientId
 * to ensure that users only see and manage their own anonymous subscriptions.
 */
@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    // Retrieve all subscriptions by clientId
    List<Subscription> findByClientId(String clientId);

    // Retrieve subscriptions by clientId and status
    List<Subscription> findByClientIdAndStatus(String clientId, SubscriptionStatus status);

    // Retrieve subscriptions by clientId and plan type
    List<Subscription> findByClientIdAndPlanType(String clientId, PlanType planType);

    /**
     * Search and filter subscriptions dynamically using JPQL.
     * Filters by clientId first, then by service name (case-insensitive) and optionally by plan type or status.
     */
    @Query("SELECT s FROM Subscription s WHERE " +
           "s.clientId = :clientId AND " +
           "(CAST(:serviceName AS string) IS NULL OR LOWER(s.serviceName) LIKE LOWER(CAST(:serviceName AS string))) AND " +
           "(:planType IS NULL OR s.planType = :planType) AND " +
           "(:status IS NULL OR s.status = :status)")
    Page<Subscription> searchAndFilter(
            @Param("clientId") String clientId,
            @Param("serviceName") String serviceName,
            @Param("planType") PlanType planType,
            @Param("status") SubscriptionStatus status,
            Pageable pageable);

    // List active subscriptions for a specific client
    List<Subscription> findByClientIdAndStatusAndRenewalDateGreaterThanEqual(String clientId, SubscriptionStatus status, LocalDate date);

    /**
     * List expired subscriptions for a client:
     * Either explicitly marked as 'EXPIRED', or 'ACTIVE' but the renewal date has passed.
     */
    @Query("SELECT s FROM Subscription s WHERE s.clientId = :clientId AND (s.status = 'EXPIRED' OR (s.status = 'ACTIVE' AND s.renewalDate < :date))")
    List<Subscription> findExpiredSubscriptions(@Param("clientId") String clientId, @Param("date") LocalDate date);

    // List renewing subscriptions within a date range for a specific client
    List<Subscription> findByClientIdAndStatusAndRenewalDateBetween(String clientId, SubscriptionStatus status, LocalDate start, LocalDate end);

    // List renewing subscriptions on a specific date for a client
    List<Subscription> findByClientIdAndStatusAndRenewalDate(String clientId, SubscriptionStatus status, LocalDate date);
    
    // Find the highest priced active subscription belonging to the client
    @Query("SELECT s FROM Subscription s WHERE s.clientId = :clientId AND s.status = 'ACTIVE' ORDER BY s.price DESC LIMIT 1")
    Subscription findHighestPricedActive(@Param("clientId") String clientId);

    // Find the lowest priced active subscription belonging to the client
    @Query("SELECT s FROM Subscription s WHERE s.clientId = :clientId AND s.status = 'ACTIVE' ORDER BY s.price ASC LIMIT 1")
    Subscription findLowestPricedActive(@Param("clientId") String clientId);

    // Global list renewing between two dates (inclusive) for active subscriptions (used by background scheduler)
    List<Subscription> findByStatusAndRenewalDateBetween(SubscriptionStatus status, LocalDate start, LocalDate end);
}

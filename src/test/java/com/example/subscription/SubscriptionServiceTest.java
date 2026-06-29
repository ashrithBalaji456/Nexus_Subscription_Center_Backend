package com.example.subscription;

import com.example.subscription.context.ClientContext;
import com.example.subscription.dto.SubscriptionRequest;
import com.example.subscription.dto.SubscriptionResponse;
import com.example.subscription.entity.PlanType;
import com.example.subscription.entity.Subscription;
import com.example.subscription.entity.SubscriptionStatus;
import com.example.subscription.repository.SubscriptionRepository;
import com.example.subscription.service.SubscriptionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SubscriptionServiceTest {

    @Mock
    private SubscriptionRepository repository;

    @InjectMocks
    private SubscriptionService service;

    private Subscription subMonthly;
    private Subscription subYearly;

    @BeforeEach
    void setUp() {
        // Set the thread-local clientId context required by the service layer
        ClientContext.setClientId("test-client");

        subMonthly = Subscription.builder()
                .id(1L)
                .clientId("test-client")
                .serviceName("Netflix")
                .provider("Netflix")
                .planType(PlanType.MONTHLY)
                .price(649.0)
                .currency("INR")
                .purchaseDate(LocalDate.now().minusMonths(1))
                .renewalDate(LocalDate.now().plusDays(2))
                .status(SubscriptionStatus.ACTIVE)
                .autoRenew(true)
                .build();

        subYearly = Subscription.builder()
                .id(2L)
                .clientId("test-client")
                .serviceName("Prime Video")
                .provider("Amazon")
                .planType(PlanType.YEARLY)
                .price(1499.0)
                .currency("INR")
                .purchaseDate(LocalDate.now().minusMonths(6))
                .renewalDate(LocalDate.now().plusMonths(6))
                .status(SubscriptionStatus.ACTIVE)
                .autoRenew(true)
                .build();
    }

    @AfterEach
    void tearDown() {
        // Clear the client identifier after each test
        ClientContext.clear();
    }

    @Test
    void testAddSubscription() {
        SubscriptionRequest request = SubscriptionRequest.builder()
                .serviceName("Netflix")
                .provider("Netflix")
                .planType(PlanType.MONTHLY)
                .price(649.0)
                .purchaseDate(LocalDate.now().minusMonths(1))
                .renewalDate(LocalDate.now().plusDays(2))
                .autoRenew(true)
                .build();

        when(repository.save(any(Subscription.class))).thenReturn(subMonthly);

        SubscriptionResponse response = service.addSubscription(request);

        assertNotNull(response);
        assertEquals("Netflix", response.getServiceName());
        assertEquals(PlanType.MONTHLY, response.getPlanType());
        assertEquals(649.0, response.getPrice());
        verify(repository, times(1)).save(any(Subscription.class));
    }

    @Test
    void testCancelSubscription() {
        when(repository.findById(1L)).thenReturn(Optional.of(subMonthly));
        when(repository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubscriptionResponse response = service.cancelSubscription(1L);

        assertNotNull(response);
        assertEquals(SubscriptionStatus.CANCELLED, response.getStatus());
        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(any(Subscription.class));
    }

    @Test
    void testCalculateMonthlyCost() {
        when(repository.findByClientIdAndStatusAndRenewalDateGreaterThanEqual(eq("test-client"), eq(SubscriptionStatus.ACTIVE), any(LocalDate.class)))
                .thenReturn(Arrays.asList(subMonthly, subYearly));

        double monthlyCost = service.calculateMonthlyCost();

        // 649 (monthly) + 1499/12 (yearly) = 649 + 124.916 = 773.92
        assertEquals(773.92, monthlyCost);
    }

    @Test
    void testCalculateYearlyCost() {
        when(repository.findByClientIdAndStatusAndRenewalDateGreaterThanEqual(eq("test-client"), eq(SubscriptionStatus.ACTIVE), any(LocalDate.class)))
                .thenReturn(Arrays.asList(subMonthly, subYearly));

        double yearlyCost = service.calculateYearlyCost();

        // 649 * 12 (monthly) + 1499 (yearly) = 7788 + 1499 = 9287.0
        assertEquals(9287.0, yearlyCost);
    }
}

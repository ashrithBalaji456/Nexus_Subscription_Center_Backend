package com.example.subscription.dto;

import com.example.subscription.entity.PlanType;
import com.example.subscription.entity.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionResponse {
    private Long id;
    private String serviceName;
    private String provider;
    private PlanType planType;
    private Double price;
    private String currency;
    private LocalDate purchaseDate;
    private LocalDate renewalDate;
    private SubscriptionStatus status;
    private Boolean autoRenew;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

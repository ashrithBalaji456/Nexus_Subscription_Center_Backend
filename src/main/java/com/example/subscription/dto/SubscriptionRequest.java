package com.example.subscription.dto;

import com.example.subscription.entity.PlanType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionRequest {

    @NotBlank(message = "Service name is required")
    private String serviceName;

    @NotBlank(message = "Provider is required")
    private String provider;

    @NotNull(message = "Plan type is required (MONTHLY or YEARLY)")
    private PlanType planType;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Double price;

    private String currency;

    @NotNull(message = "Purchase date is required")
    private LocalDate purchaseDate;

    @NotNull(message = "Renewal date is required")
    private LocalDate renewalDate;

    private Boolean autoRenew;

    private String notes;
}

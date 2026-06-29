package com.example.subscription.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {
    private Long activeSubscriptions;
    private Long expiredSubscriptions;
    private Long renewingThisWeek;
    private Double monthlyCost;
    private Double yearlyCost;
}

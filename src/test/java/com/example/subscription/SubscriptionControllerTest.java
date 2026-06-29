package com.example.subscription;

import com.example.subscription.controller.SubscriptionController;
import com.example.subscription.dto.SubscriptionRequest;
import com.example.subscription.dto.SubscriptionResponse;
import com.example.subscription.entity.PlanType;
import com.example.subscription.entity.SubscriptionStatus;
import com.example.subscription.service.SubscriptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SubscriptionController.class)
public class SubscriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SubscriptionService service;

    @Autowired
    private ObjectMapper objectMapper;

    private SubscriptionResponse responseDto;

    @BeforeEach
    void setUp() {
        responseDto = SubscriptionResponse.builder()
                .id(1L)
                .serviceName("Netflix")
                .provider("Netflix")
                .planType(PlanType.MONTHLY)
                .price(649.0)
                .currency("INR")
                .purchaseDate(LocalDate.of(2026, 6, 5))
                .renewalDate(LocalDate.of(2026, 7, 5))
                .status(SubscriptionStatus.ACTIVE)
                .autoRenew(true)
                .build();
    }

    @Test
    void testAddSubscription() throws Exception {
        SubscriptionRequest request = SubscriptionRequest.builder()
                .serviceName("Netflix")
                .provider("Netflix")
                .planType(PlanType.MONTHLY)
                .price(649.0)
                .purchaseDate(LocalDate.of(2026, 6, 5))
                .renewalDate(LocalDate.of(2026, 7, 5))
                .autoRenew(true)
                .build();

        when(service.addSubscription(any(SubscriptionRequest.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.serviceName").value("Netflix"))
                .andExpect(jsonPath("$.price").value(649.0));
    }

    @Test
    void testGetSubscriptionById() throws Exception {
        when(service.getSubscriptionById(1L)).thenReturn(responseDto);

        mockMvc.perform(get("/api/subscriptions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.serviceName").value("Netflix"));
    }

    @Test
    void testCancelSubscription() throws Exception {
        SubscriptionResponse cancelledDto = responseDto;
        cancelledDto.setStatus(SubscriptionStatus.CANCELLED);

        when(service.cancelSubscription(1L)).thenReturn(cancelledDto);

        mockMvc.perform(delete("/api/subscriptions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void testGetMonthlyCost() throws Exception {
        when(service.calculateMonthlyCost()).thenReturn(773.92);

        mockMvc.perform(get("/api/subscriptions/monthly-cost"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyCost").value(773.92));
    }
}

package com.example.subscription.controller;

import com.example.subscription.dto.SubscriptionRequest;
import com.example.subscription.dto.SubscriptionResponse;
import com.example.subscription.entity.PlanType;
import com.example.subscription.entity.SubscriptionStatus;
import com.example.subscription.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/subscriptions", "/subscriptions"})
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService service;

    @PostMapping
    public ResponseEntity<SubscriptionResponse> addSubscription(@Valid @RequestBody SubscriptionRequest request) {
        return new ResponseEntity<>(service.addSubscription(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<SubscriptionResponse>> getAllSubscriptions(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) PlanType plan,
            @RequestParam(required = false) SubscriptionStatus status,
            @RequestParam(required = false, defaultValue = "id") String sort,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        Page<SubscriptionResponse> response = service.getAllSubscriptions(name, plan, status, sort, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<SubscriptionResponse>> searchSubscriptions(
            @RequestParam String name,
            @RequestParam(required = false, defaultValue = "id") String sort,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        Page<SubscriptionResponse> response = service.getAllSubscriptions(name, null, null, sort, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> getSubscriptionById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getSubscriptionById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> updateSubscription(
            @PathVariable Long id, @Valid @RequestBody SubscriptionRequest request) {
        return ResponseEntity.ok(service.updateSubscription(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> cancelSubscription(@PathVariable Long id) {
        return ResponseEntity.ok(service.cancelSubscription(id));
    }

    @GetMapping("/active")
    public ResponseEntity<List<SubscriptionResponse>> getActiveSubscriptions() {
        return ResponseEntity.ok(service.getActiveSubscriptions());
    }

    @GetMapping("/expired")
    public ResponseEntity<List<SubscriptionResponse>> getExpiredSubscriptions() {
        return ResponseEntity.ok(service.getExpiredSubscriptions());
    }

    @GetMapping("/renewing-this-week")
    public ResponseEntity<List<SubscriptionResponse>> getSubscriptionsRenewingThisWeek() {
        return ResponseEntity.ok(service.getSubscriptionsRenewingThisWeek());
    }

    @GetMapping("/today")
    public ResponseEntity<List<SubscriptionResponse>> getSubscriptionsRenewingToday() {
        return ResponseEntity.ok(service.getSubscriptionsRenewingToday());
    }

    @GetMapping("/tomorrow")
    public ResponseEntity<List<SubscriptionResponse>> getSubscriptionsRenewingTomorrow() {
        return ResponseEntity.ok(service.getSubscriptionsRenewingTomorrow());
    }

    @GetMapping("/monthly-cost")
    public ResponseEntity<Map<String, Object>> getMonthlyCost() {
        Map<String, Object> response = new HashMap<>();
        response.put("monthlyCost", service.calculateMonthlyCost());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/yearly-cost")
    public ResponseEntity<Map<String, Object>> getYearlyCost() {
        Map<String, Object> response = new HashMap<>();
        response.put("yearlyCost", service.calculateYearlyCost());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv() {
        String csvData = service.exportToCsv();
        byte[] csvBytes = csvData.getBytes();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDispositionFormData("attachment", "subscriptions.csv");
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return new ResponseEntity<>(csvBytes, headers, HttpStatus.OK);
    }

    @PostMapping("/{id}/renew")
    public ResponseEntity<SubscriptionResponse> renewSubscription(@PathVariable Long id) {
        return ResponseEntity.ok(service.renewSubscription(id));
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<Void> hardDeleteSubscription(@PathVariable Long id) {
        service.hardDeleteSubscription(id);
        return ResponseEntity.noContent().build();
    }
}

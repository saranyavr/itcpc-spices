package com.itcpc.spices.billing.controller;

import com.itcpc.spices.billing.dto.BillResponse;
import com.itcpc.spices.billing.dto.CreateBillRequest;
import com.itcpc.spices.billing.dto.UpdateBillStatusRequest;
import com.itcpc.spices.billing.service.BillingService;
import com.itcpc.spices.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping
    public ApiResponse<BillResponse> create(@Valid @RequestBody CreateBillRequest request) {
        return ApiResponse.ok("Bill created", billingService.create(request));
    }

    @GetMapping
    public ApiResponse<List<BillResponse>> getAll(
            @RequestParam(required = false) Long traderId) {
        return ApiResponse.ok(billingService.getAll(traderId));
    }

    @GetMapping("/{id}")
    public ApiResponse<BillResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok(billingService.getById(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BillResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBillStatusRequest request) {
        return ApiResponse.ok("Bill status updated",
                billingService.updateStatus(id, request.status()));
    }
}

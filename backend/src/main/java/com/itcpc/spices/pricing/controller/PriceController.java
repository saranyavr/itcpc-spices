package com.itcpc.spices.pricing.controller;


import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.pricing.dto.ClosePriceRequest;
import com.itcpc.spices.pricing.dto.CreatePriceRequest;
import com.itcpc.spices.pricing.dto.PriceResponse;
import com.itcpc.spices.pricing.service.PriceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

        import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/prices")
public class PriceController {

    private final PriceService priceService;

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','AUCTIONEER')")
    public ApiResponse<PriceResponse> create(@Valid @RequestBody CreatePriceRequest request) {
        return ApiResponse.ok("Open price saved", priceService.create(request));
    }

    @PutMapping("/{date}/close")
    @PreAuthorize("hasAnyRole('ADMIN','AUCTIONEER')")
    public ApiResponse<PriceResponse> close(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody ClosePriceRequest request) {
        return ApiResponse.ok("Close price saved", priceService.setClosePrice(date, request));
    }

    @GetMapping
    public ApiResponse<List<PriceResponse>> range(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.ok(priceService.getRange(from, to));
    }

    @GetMapping("/latest")
    public ApiResponse<PriceResponse> latest() {
        return ApiResponse.ok(priceService.getLatest());
    }
}

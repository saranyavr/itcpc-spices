package com.itcpc.spices.reporting.controller;

import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.reporting.dto.CreateReportRequest;
import com.itcpc.spices.reporting.dto.ReportResponse;
import com.itcpc.spices.reporting.entity.ReportType;
import com.itcpc.spices.reporting.service.ReportingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reporting")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @PostMapping
    public ApiResponse<ReportResponse> create(@Valid @RequestBody CreateReportRequest request) {
        return ApiResponse.ok("Report created", reportingService.create(request));
    }

    @GetMapping
    public ApiResponse<List<ReportResponse>> getAll(
            @RequestParam(required = false) ReportType reportType) {
        return ApiResponse.ok(reportingService.getAll(reportType));
    }

    @GetMapping("/{id}")
    public ApiResponse<ReportResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok(reportingService.getById(id));
    }
}

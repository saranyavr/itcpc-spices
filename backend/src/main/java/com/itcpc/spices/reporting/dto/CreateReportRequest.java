package com.itcpc.spices.reporting.dto;

import com.itcpc.spices.reporting.entity.ReportType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateReportRequest(
        @NotBlank @Size(max = 150) String title,
        @NotNull ReportType reportType,
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd,
        @NotBlank String summary,
        @NotBlank @Size(max = 100) String generatedBy) {
}

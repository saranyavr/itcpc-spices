package com.itcpc.spices.reporting.dto;

import com.itcpc.spices.reporting.entity.Report;
import com.itcpc.spices.reporting.entity.ReportType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        String title,
        ReportType reportType,
        LocalDate periodStart,
        LocalDate periodEnd,
        String summary,
        String generatedBy,
        LocalDateTime generatedAt) {

    public static ReportResponse from(Report report) {
        return new ReportResponse(
                report.getId(),
                report.getTitle(),
                report.getReportType(),
                report.getPeriodStart(),
                report.getPeriodEnd(),
                report.getSummary(),
                report.getGeneratedBy(),
                report.getGeneratedAt());
    }
}

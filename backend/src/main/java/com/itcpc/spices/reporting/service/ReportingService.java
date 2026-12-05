package com.itcpc.spices.reporting.service;

import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.reporting.dto.CreateReportRequest;
import com.itcpc.spices.reporting.dto.ReportResponse;
import com.itcpc.spices.reporting.entity.Report;
import com.itcpc.spices.reporting.entity.ReportType;
import com.itcpc.spices.reporting.repository.ReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReportingService {

    private final ReportRepository reportRepository;

    public ReportingService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public ReportResponse create(CreateReportRequest request) {
        if (request.periodEnd().isBefore(request.periodStart())) {
            throw new IllegalArgumentException("periodEnd must be on or after periodStart");
        }

        Report report = new Report();
        report.setTitle(request.title().trim());
        report.setReportType(request.reportType());
        report.setPeriodStart(request.periodStart());
        report.setPeriodEnd(request.periodEnd());
        report.setSummary(request.summary().trim());
        report.setGeneratedBy(request.generatedBy().trim());
        return ReportResponse.from(reportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public ReportResponse getById(Long id) {
        return ReportResponse.from(findReport(id));
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getAll(ReportType reportType) {
        List<Report> reports = reportType == null
                ? reportRepository.findAllByOrderByGeneratedAtDesc()
                : reportRepository.findAllByReportTypeOrderByGeneratedAtDesc(reportType);
        return reports.stream().map(ReportResponse::from).toList();
    }

    private Report findReport(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + id));
    }
}

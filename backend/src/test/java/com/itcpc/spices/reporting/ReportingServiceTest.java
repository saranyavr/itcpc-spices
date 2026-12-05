package com.itcpc.spices.reporting;

import com.itcpc.spices.reporting.dto.CreateReportRequest;
import com.itcpc.spices.reporting.entity.Report;
import com.itcpc.spices.reporting.entity.ReportType;
import com.itcpc.spices.reporting.repository.ReportRepository;
import com.itcpc.spices.reporting.service.ReportingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportingServiceTest {

    @Mock
    private ReportRepository reportRepository;

    @InjectMocks
    private ReportingService reportingService;

    @Test
    void createsReportAndTrimsText() {
        when(reportRepository.save(any(Report.class))).thenAnswer(invocation -> {
            Report report = invocation.getArgument(0);
            report.setId(1L);
            report.setGeneratedAt(java.time.LocalDateTime.now());
            return report;
        });

        var response = reportingService.create(new CreateReportRequest(
                "  Daily sales  ",
                ReportType.DAILY_SALES,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 4),
                "  25 bills paid  ",
                "  Admin  "));

        assertEquals("Daily sales", response.title());
        assertEquals("25 bills paid", response.summary());
        assertEquals("Admin", response.generatedBy());
    }

    @Test
    void rejectsEndBeforeStart() {
        var request = new CreateReportRequest(
                "Daily sales",
                ReportType.DAILY_SALES,
                LocalDate.of(2026, 12, 4),
                LocalDate.of(2026, 12, 1),
                "No sales",
                "Admin");

        assertThrows(IllegalArgumentException.class,
                () -> reportingService.create(request));
    }
}

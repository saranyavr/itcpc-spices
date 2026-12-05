package com.itcpc.spices.reporting.repository;

import com.itcpc.spices.reporting.entity.Report;
import com.itcpc.spices.reporting.entity.ReportType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findAllByOrderByGeneratedAtDesc();

    List<Report> findAllByReportTypeOrderByGeneratedAtDesc(ReportType reportType);
}

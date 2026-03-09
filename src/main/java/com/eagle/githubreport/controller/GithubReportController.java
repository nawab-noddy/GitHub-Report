package com.eagle.githubreport.controller;

import com.eagle.githubreport.dto.UserAccessReport;
import com.eagle.githubreport.service.GithubReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/github")
public class GithubReportController {

    private final GithubReportService reportService;

    public GithubReportController(GithubReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/orgs/{organization}/access-report")
    public ResponseEntity<UserAccessReport> getReport(@PathVariable String organization) {
        UserAccessReport report = reportService.generateAccessReport(organization);
        return ResponseEntity.ok(report);
    }
}
package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    // Générer rapport
    @PostMapping("/generate")
    public ResponseEntity<?> generateReport(@RequestBody Map<String, String> body) {
        try {
            Report report = reportService.generateReport(
                    UUID.fromString(body.get("childId")),
                    ReportTypeEnum.valueOf(body.get("type"))
            );
            return ResponseEntity.ok(report);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir rapports d'un enfant
    @GetMapping("/child/{childId}")
    public ResponseEntity<?> getReports(@PathVariable UUID childId) {
        try {
            return ResponseEntity.ok(reportService.getReportsByChild(childId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

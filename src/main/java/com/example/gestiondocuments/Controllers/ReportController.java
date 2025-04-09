package com.example.gestiondocuments.Controllers;

import com.example.gestiondocuments.Entities.Report;
import com.example.gestiondocuments.Services.IReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins="http://localhost:4200")
@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final IReportService reportService;

    // ✅ Add Report (Upload PDF as Base64)
    @PostMapping("/add")
    public ResponseEntity<Report> addReport(@RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(reportService.addReport(file));
    }

    // ✅ Get All Reports
    @GetMapping("/all")
    public ResponseEntity<List<Report>> getAllReports() {
        return ResponseEntity.ok(reportService.getAllReports());
    }

    // ✅ Get Report by ID
    @GetMapping("/{id}")
    public ResponseEntity<Report> getReportById(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getReportById(id));
    }

    // ✅ Update Report (Replace file)
    @PutMapping("/update/{id}")
    public ResponseEntity<Report> updateReport(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(reportService.updateReport(id, file));
    }

    // ✅ Delete Report
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        reportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }

    // ✅ Add a signature to a report
    @PutMapping("/sign/{reportId}")
    public ResponseEntity<String> addSignature(@PathVariable Long reportId, @RequestBody SignatureRequest request) {
        boolean success = reportService.addSignatureToReport(reportId, request.getSignature());
        if (success) {
            return ResponseEntity.ok("Signature added successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Report not found");
        }
    }

    // ✅ Download the signed PDF
    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadSignedReport(@PathVariable Long id) {
        try {
            byte[] signedPdfBytes = reportService.getSignedPdfWithSignature(id);  // Add the signature to the PDF

            // Return the signed PDF as a response with the proper headers
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=report_" + id + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(signedPdfBytes);  // Return the signed PDF bytes as the response body
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Error occurred: " + e.getMessage()).getBytes());  // Return an error message if something goes wrong
        }
    }

    @GetMapping("/stats")
    public Map<String, Long> getReportStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("validated", reportService.getValidatedReportsCount());
        stats.put("notValidated", reportService.getNotValidatedReportsCount());
        return stats;
    }

    // DTO for handling signature requests
    static class SignatureRequest {
        private String signature;

        public String getSignature() {
            return signature;
        }

        public void setSignature(String signature) {
            this.signature = signature;
        }
    }
}

package com.example.gestiondocuments.Services;

import com.example.gestiondocuments.Entities.JobSeeker;
import com.example.gestiondocuments.Entities.Offer;
import com.example.gestiondocuments.Entities.Report;
import com.example.gestiondocuments.Repositories.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements IReportService {

    private final ReportRepository reportRepository;

    @Override
    public Report addReport(MultipartFile file) throws IOException {
        // ✅ Manually create JobSeeker with ID 1
        JobSeeker jobSeeker = new JobSeeker();
        jobSeeker.setId(1L); // Set ID manually

        // ✅ Manually create Offer with ID 1
        Offer offer = new Offer();
        offer.setId(1L); // Set ID manually

        // Convert file to Base64
        String base64File = Base64.getEncoder().encodeToString(file.getBytes());

        // Create Report
        Report report = new Report();
        report.setFilePath(base64File);
        report.setSubmissionDate(new Date());
        report.setValidatedByCompany(false);
        report.setJobSeeker(jobSeeker);
        report.setOffer(offer);

        return reportRepository.save(report);
    }

    @Override
    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }

    @Override
    public Report getReportById(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));
    }

    @Override
    public Report updateReport(Long id, MultipartFile file) throws IOException {
        Report report = getReportById(id);

        if (file != null && !file.isEmpty()) {
            String base64File = Base64.getEncoder().encodeToString(file.getBytes());
            report.setFilePath(base64File);
        }

        return reportRepository.save(report);
    }

    @Override
    public void deleteReport(Long id) {
        reportRepository.deleteById(id);
    }
}

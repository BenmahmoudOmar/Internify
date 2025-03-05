package com.example.gestiondocuments.Services;

import com.example.gestiondocuments.Entities.Report;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface IReportService {
    Report addReport(MultipartFile file) throws IOException;
    List<Report> getAllReports();
    Report getReportById(Long id);
    Report updateReport(Long id, MultipartFile file) throws IOException;
    void deleteReport(Long id);
}

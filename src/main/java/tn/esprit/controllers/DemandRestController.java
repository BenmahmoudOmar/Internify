package tn.esprit.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.entities.Demand;
import tn.esprit.entities.StatisticsResponse;
import tn.esprit.services.IDemandService;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Tag(name="Demands Management")
@RestController
@AllArgsConstructor
@RequestMapping("/api/demands")
public class DemandRestController {


    private static final String UPLOAD_DIR = "C:/Users/youss/Desktop/InternshipDemands/src/main/resources";
    private final ObjectMapper objectMapper;
    IDemandService demandService;

    @GetMapping("/nearby")

    public List<Demand> getNearbyDemands(@RequestParam double lat, @RequestParam double lng, @RequestParam double radius) {

        return demandService.findNearbyDemands(lat, lng, radius);

    }

    @GetMapping("/getAllDemands")
    public List<Demand> getAllDemands() {
        return demandService.getAllDemands();
    }


    @GetMapping("/getDemandById/{id}")
    public Demand getDemandById(@PathVariable Long id) {
        return demandService.getDemandById(id);
    }
    @PutMapping(value = "/updateDemand/{id}", consumes = "multipart/form-data")
    public ResponseEntity<Demand> updateDemand(@PathVariable Long id,
                                               @RequestPart("demand") String demandJson,
                                               @RequestPart(value = "cv", required = false) MultipartFile cvFile) {
        try {
            // Parse the updated demand from JSON
            Demand demandToUpdate = objectMapper.readValue(demandJson, Demand.class);

            // Retrieve the existing demand from the database
            Demand existingDemand = demandService.getDemandById(id);
            if (existingDemand == null) {
                return ResponseEntity.notFound().build();  // If the demand doesn't exist, return 404
            }

            // Update the demand with the new data
            existingDemand.setTitle(demandToUpdate.getTitle());
            existingDemand.setDescription(demandToUpdate.getDescription());
            existingDemand.setField(demandToUpdate.getField());
            existingDemand.setStatus(demandToUpdate.getStatus());
            existingDemand.setDate(java.sql.Date.valueOf(LocalDate.now()));  // Update the date to the current date

            // Handle the CV file update (if provided)
            if (cvFile != null && !cvFile.isEmpty()) {
                String base64File = Base64.getEncoder().encodeToString(cvFile.getBytes());
                existingDemand.setCv(base64File);  // Replace the CV with the new one
            }

            // Save the updated demand to the database
            Demand updatedDemand = demandService.updateDemand(id, existingDemand);

            // Return the updated demand
            return ResponseEntity.ok(updatedDemand);

        } catch (IOException e) {
            // Handle error if there's an issue parsing the JSON or any other IO exception
            return ResponseEntity.status(500).body(null);
        }
    }



    @GetMapping("/statistics")
    public ResponseEntity<Object> getDemandStatistics(
            @RequestParam(required = false) String field,
            @RequestParam(required = false) String status) {
        long totalDemands = demandService.countTotalDemands();
        long demandsByField = (field != null) ? demandService.countDemandsByField(field) : 0;
        long demandsByStatus = (status != null) ? demandService.countDemandsByStatus(status) : 0;

        return ResponseEntity.ok(new StatisticsResponse(totalDemands, demandsByField, demandsByStatus));
    }
    @GetMapping("/search")
    public List<Demand> searchDemands(@RequestParam String field) {
        return demandService.searchDemandsByField(field);
    }
    @GetMapping("/downloadCv/{id}")
    public ResponseEntity<byte[]> downloadCv(@PathVariable Long id) {
        Demand demand = demandService.getDemandById(id);  // Fetch the demand by ID
        if (demand == null || demand.getCv() == null) {
            return ResponseEntity.notFound().build();  // Return 404 if no demand or CV is found
        }

        // Decode the Base64 encoded CV file data
        byte[] cvFileBytes = Base64.getDecoder().decode(demand.getCv());

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=cv.pdf")  // You can adjust the file name as needed
                .body(cvFileBytes);
    }
    public Map<String, Object> parseCV(File cvFile) throws IOException {
        String scriptPath = "C:\\Users\\youss\\Downloads\\cv_parser.py";
        ProcessBuilder processBuilder = new ProcessBuilder("python", scriptPath, cvFile.getAbsolutePath());
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();
        StringBuilder output = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }
        }

        try {
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IOException("Python script exited with code " + exitCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(output.toString(), new TypeReference<Map<String, Object>>() {});
    }
    @GetMapping("/parseCv/{id}")
    public ResponseEntity<?> parseCvFromDemand(@PathVariable Long id) {
        Demand demand = demandService.getDemandById(id);
        if (demand == null || demand.getCv() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Demand or CV not found.");
        }

        try {
            // Decode the Base64 CV and write to a temp file
            byte[] decodedBytes = Base64.getDecoder().decode(demand.getCv());
            File tempFile = File.createTempFile("cv_temp", ".pdf");
            Files.write(tempFile.toPath(), decodedBytes);

            // Call the parser
            Map<String, Object> parsedData = parseCV(tempFile);

            // Delete temp file
            tempFile.delete();

            return ResponseEntity.ok(parsedData);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error parsing CV: " + e.getMessage());
        }
    }

    @PostMapping("/upload-cv")
    public ResponseEntity<?> uploadCV(@RequestParam("file") MultipartFile file) {
        try {
            File convFile = new File(System.getProperty("java.io.tmpdir") + "/" + file.getOriginalFilename());
            file.transferTo(convFile);
            Map<String, Object> parsedData = parseCV(convFile);
            return ResponseEntity.ok(parsedData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }


    @PostMapping(value = "/addDemand", consumes = "multipart/form-data")
    public ResponseEntity<Demand> addDemand(@RequestPart("demand") String demandJson,
                                            @RequestPart(value = "cv", required = false) MultipartFile cvFile) {
        try {
            // Parse the demand object from JSON
            Demand demand = objectMapper.readValue(demandJson, Demand.class);

            // Handle file upload
            if (cvFile != null && !cvFile.isEmpty()) {
                String base64File = Base64.getEncoder().encodeToString(cvFile.getBytes());
                demand.setCv(base64File);  // Save base64 encoded CV
            }

            // Save the demand
            Demand savedDemand = demandService.addDemand(demand, cvFile);

            // Return the saved demand as a response
            return ResponseEntity.ok(savedDemand);

        } catch (IOException e) {
            // Handle error and return a meaningful response
            return ResponseEntity.status(500).body(null);
        }
    }




    @DeleteMapping("/deleteDemand/{id}")
    public void deleteDemand(@PathVariable Long id) {
        demandService.deleteDemand(id);
    }
}

package com.esprit.spring.PiProject.Controllers;

import com.esprit.spring.PiProject.Repository.OfferRepository;
import com.esprit.spring.PiProject.Services.*;
import com.esprit.spring.PiProject.entities.Application;
import com.esprit.spring.PiProject.entities.Comment;
import com.esprit.spring.PiProject.entities.Offer;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@AllArgsConstructor
@RequestMapping("/offers")
@CrossOrigin(origins = "http://localhost:4200")
public class OfferController {

    private final OfferRepository offerRepository;
    IOfferService offerService;
    EmailService emailService;
    private final WebScraperService webScraperService;



    @GetMapping("/Get-All-Offers")
    public List<Offer> GetAllOffers() {
        List<Offer> listoffer=offerService.GetAllOffers();
        return listoffer;

    }
    @PostMapping("/Add-Offer")
    public Offer addOffer(@RequestBody Offer offer) {
        return offerService.AddOffer(offer);
    }

    @DeleteMapping("/Delete-Offer/{id}")
    public void deleteOffer(@PathVariable Long id) {
        offerService.DeleteOffer(id);
    }

    @PutMapping("/Update-Offer/{id}")
    public Offer updateOffer(@PathVariable Long id, @RequestBody Offer offer) {
        Offer existingOffer = offerRepository.findById(id).orElse(null);
        if (existingOffer != null) {
            existingOffer.setTitle(offer.getTitle());
            existingOffer.setDescription(offer.getDescription());
            existingOffer.setImage(offer.getImage());
            existingOffer.setDatePub(offer.getDatePub());
            existingOffer.setDateExp(offer.getDateExp());
            existingOffer.setCategory(offer.getCategory());
            return offerRepository.save(existingOffer);
        }
        return null;
    }
    @GetMapping("/GetComments/{id}")
    public List<Comment> GetCommentsOffre(@PathVariable Long id){
        return offerService.getCommentsByOfferId(id);
    }


    @GetMapping("/NumberOfComments/{id}")
    public int NumberOfComments(@PathVariable Long id) {
        return offerService.NumberOfComment(id);
    }

    @GetMapping("/GetOfferById/{id}")
    public Offer GetOfferById(@PathVariable Long id) {
        return offerService.getOfferById(id);
    }
    @GetMapping("/GetAppById/{id}")
    public List<Application> GetAppById(@PathVariable Long id) {
        return offerService.getAppByOfferId(id);
    }
    @GetMapping("/search")
    public List<Offer> searchOffers(@RequestParam String title) {
        return offerRepository.findByTitleContainingIgnoreCase(title);
    }

    @GetMapping("/offers/{id}/pdf")
    public ResponseEntity<?> generateOfferPdf(@PathVariable long id) {
        try {
            Offer offer = offerService.getOfferById(id);
            byte[] pdfBytes = offerService.generatePdfForOffer(offer);

            ByteArrayResource resource = new ByteArrayResource(pdfBytes);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=offer_" + id + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(pdfBytes.length)
                    .body(resource);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Offer not found");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to generate PDF: " + e.getMessage());
        }
    }
    @PutMapping("/accept/{applicationId}")
    public ResponseEntity<String> acceptApplication(@PathVariable Long applicationId) {
        offerService.acceptApplication(applicationId);
        return ResponseEntity.ok("Application Accepted");
    }

    @DeleteMapping("/deny/{applicationId}")
    public ResponseEntity<String> denyApplication(@PathVariable Long applicationId) {
        offerService.denyApplication(applicationId);
        return ResponseEntity.ok("Application Denied and Deleted");
    }

    @GetMapping("/test-email")
    public String sendTestEmail(@RequestParam String to) {
        emailService.sendApplicationAcceptedEmail( "Test User", "Test Offer" ,"test zoom" , "fdd");
        return "Test email sent to " + to;
    }
    @GetMapping("/best-offers")
    public ResponseEntity<List<Map<String, Object>>> getBestOffers() {
        Map<Offer, Integer> bestOffers = offerService.getBestOffers();

        // Convert Offer to a simple list of maps
        List<Map<String, Object>> bestOffersData = bestOffers.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("title", entry.getKey().getTitle());
                    map.put("score", entry.getValue()); // Sum of comments and applications
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(bestOffersData);
    }
    // Folder location for storing uploaded files
    private static String UPLOAD_DIR = "uploads/";

    @PostMapping("/add")
    public ResponseEntity<Offer> addOffer(@RequestParam("title") String title,
                                          @RequestParam("description") String description,
                                          @RequestParam("category") String category,
                                          @RequestParam("datePub") String datePub,
                                          @RequestParam("dateExp") String dateExp,
                                          @RequestParam("image") MultipartFile image) throws IOException {
        // Save the image to the server or cloud storage
        String imageName = saveImage(image);  // Implement image saving logic

        // Create a new offer
        Offer offer = new Offer();
        offer.setTitle(title);
        offer.setDescription(description);
        offer.setCategory(category);
        offer.setDatePub(java.sql.Date.valueOf(datePub));
        offer.setDateExp(java.sql.Date.valueOf(dateExp));
        offer.setImage(imageName);

        // Save offer to DB
        offerService.AddOffer(offer);

        return ResponseEntity.ok(offer);
    }

    // Method to save the image to the server and return the image URL
    private String saveImage(MultipartFile image) throws IOException {
        String originalFilename = image.getOriginalFilename();
        Path path = Paths.get(UPLOAD_DIR + originalFilename);

        // Check if the file already exists
        if (Files.exists(path)) {
            // If file exists, create a new file name by appending a timestamp or UUID
            String newFilename = System.currentTimeMillis() + "_" + originalFilename;
            path = Paths.get(UPLOAD_DIR + newFilename);
        }

        // Save the image
        Files.copy(image.getInputStream(), path);

        // Return the URL of the saved image
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/")
                .path(path.getFileName().toString())  // Use the potentially new filename
                .toUriString();
    }


    @GetMapping("/scrape/{offerId}/download")
    public ResponseEntity<Resource> downloadScrapedFile(@PathVariable Long offerId) {
        try {
            // Trigger scraping and get the generated file
            File scrapedFile = offerService.triggerScraping(offerId);

            // Create a resource from the file to send as a download
            Resource fileResource = new FileSystemResource(scrapedFile);

            // Check if the file exists
            if (!fileResource.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }

            // Set up the headers for the download
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=" + scrapedFile.getName());
            headers.add("Content-Type", "application/octet-stream");

            // Return the file as a downloadable resource
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileResource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PutMapping(value = "/updateWithImage/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateOfferWithImage(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("category") String category,
            @RequestParam("datePub") String datePub,
            @RequestParam("dateExp") String dateExp,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        Offer existingOffer = offerRepository.findById(id).orElse(null);
        if (existingOffer == null) {
            return ResponseEntity.notFound().build();
        }
        //image
        // Update basic fields
        existingOffer.setTitle(title);
        existingOffer.setDescription(description);
        existingOffer.setCategory(category);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
        LocalDateTime pubDateTime = LocalDateTime.parse(datePub, formatter);
        LocalDateTime expDateTime = LocalDateTime.parse(dateExp, formatter);

// Convert to java.sql.Date (only date part)
        existingOffer.setDatePub(java.sql.Date.valueOf(pubDateTime.toLocalDate()));
        existingOffer.setDateExp(java.sql.Date.valueOf(expDateTime.toLocalDate()));


        // Handle new image upload if provided
        if (image != null && !image.isEmpty()) {
            try {
                String imageName = saveImage(image); // You already have this method
                existingOffer.setImage(imageName);
            } catch (IOException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to upload image: " + e.getMessage());
            }
        }

        offerRepository.save(existingOffer);
        return ResponseEntity.ok(existingOffer);
    }





}

package com.esprit.spring.PiProject.Services;

import com.esprit.spring.PiProject.Repository.ApplicationRepository;
import com.esprit.spring.PiProject.Repository.OfferRepository;
import com.esprit.spring.PiProject.entities.Application;
import com.esprit.spring.PiProject.entities.Comment;
import com.esprit.spring.PiProject.entities.Offer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
@AllArgsConstructor
@Slf4j

public class OfferService implements IOfferService {
    OfferRepository offerRepository;
    ApplicationRepository applicationRepository;
    EmailService emailService;
    ZoomService zoomService;
    WebScraperService webScraperService;

    @Override
    public Offer AddOffer(Offer offer) {
        return offerRepository.save(offer);
    }

    @Override
    public Offer EditOffer(Long id, Offer offer) {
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


    @Override
    public void DeleteOffer(Long id) {
        offerRepository.deleteById(id);
    }

    @Override
    public List<Offer> GetAllOffers() {
        return offerRepository.findAll();
    }

    @Override
    public int NumberOfComment(Long id) {
        Offer offer = offerRepository.findById(id).get();
        return offer.getComments().size();
    }

    @Override
    public int NumberOfOffers() {
        return offerRepository.findAll().size();
    }

    //add auto delete every day at midnight
    @Scheduled(cron = "0 0 0 * * ?") //every day at midnight
    public void AutoDeleteOffer() {
        Date today = new Date();
        List<Offer> expiredOffers = offerRepository.findByDateExpBefore(today);

        if (!expiredOffers.isEmpty()) {
            offerRepository.deleteAll(expiredOffers);
            System.out.println("deleted" + expiredOffers.size() + " expired offers");
        } else {
            System.out.println("no expired offers to delete");
        }
    }

    @Override
    public Offer getOfferById(Long id) {
        return offerRepository.findById(id).orElse(null);
    }

    @Override
    public List<Comment> getCommentsByOfferId(Long offerId) {
        Offer offer = offerRepository.findById(offerId).orElse(null);
        if (offer != null) {
            // Convert Set<Comment> to List<Comment>
            return new ArrayList<>(offer.getComments());
        }
        return null; // Return null if offer is not found
    }

    @Override
    public List<Application> getAppByOfferId(Long offerId) {
        Offer offer = offerRepository.findById(offerId).orElse(null);
        if (offer != null) {
            return new ArrayList<>(offer.getApplications());
        }
        return null;
    }
    //add pdf for offer details
    public byte[] generatePdfForOffer(Offer offer) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                float margin = 50;
                float yPosition = page.getMediaBox().getHeight() - margin;

                // Background color
                contentStream.setNonStrokingColor(220, 230, 230);
                contentStream.addRect(0, 0, page.getMediaBox().getWidth(), page.getMediaBox().getHeight());
                contentStream.fill();

                // Add White Box for Content
                contentStream.setNonStrokingColor(255, 255, 255);
                contentStream.addRect(margin - 10, margin - 10, page.getMediaBox().getWidth() - 2 * (margin - 10), yPosition - margin);
                contentStream.fill();

                // Add Logo
                try {
                    PDImageXObject logo = PDImageXObject.createFromFile("src/main/resources/images/logo.png", document);
                    contentStream.drawImage(logo, margin, yPosition - 50, 150, 50);
                    yPosition -= 70;
                } catch (IOException e) {
                    System.err.println("Logo not found: " + e.getMessage());
                }

                // Title
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 18);
                contentStream.setNonStrokingColor(140, 100, 50);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Details d'Offre");
                contentStream.endText();
                yPosition -= 30;

                // Table Header
                float tableX = margin;
                float tableY = yPosition;
                float tableWidth = page.getMediaBox().getWidth() - 2 * margin;
                float rowHeight = 20;
                float col1Width = tableWidth * 0.4f;
                float col2Width = tableWidth * 0.6f;

                // Draw table headers
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                contentStream.setNonStrokingColor(0, 0, 0);

                contentStream.beginText();
                contentStream.newLineAtOffset(tableX, tableY);
                contentStream.showText("");
                contentStream.endText();

                contentStream.beginText();
                contentStream.newLineAtOffset(tableX + col1Width, tableY);
                contentStream.showText("");
                contentStream.endText();

                tableY -= rowHeight;

                // Draw table rows
                contentStream.setFont(PDType1Font.HELVETICA, 12);

                String[][] data = {
                        {"Titre", offer.getTitle()},
                        {"Description", offer.getDescription()},
                        {"Catégorie", offer.getCategory()},
                        {"Date de publication", formatDate(offer.getDatePub())},
                        {"Date d'expiration", formatDate(offer.getDateExp())}
                };

                for (String[] row : data) {
                    contentStream.beginText();
                    contentStream.newLineAtOffset(tableX, tableY);
                    contentStream.showText(row[0]);
                    contentStream.endText();

                    contentStream.beginText();
                    contentStream.newLineAtOffset(tableX + col1Width, tableY);
                    contentStream.showText(row[1]);
                    contentStream.endText();

                    tableY -= rowHeight;
                }
            }

            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            document.save(byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate PDF: " + e.getMessage(), e);
        }
    }
    private String formatDate(Date date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        return Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .format(formatter);
    }



    @Override
    public void saveOffer(Offer offer) {
        offerRepository.save(offer);
    }
    //accept offer or deny
    @Override
    public void acceptApplication(Long applicationId) {
        Optional<Application> optionalApplication = applicationRepository.findById(applicationId);
        if (optionalApplication.isPresent()) {
            Application application = optionalApplication.get();
            application.setStatus("ACCEPTED");
            applicationRepository.save(application);

            // Generate Zoom meeting link (use the actual access token)
            String accessToken = "eyJzdiI6IjAwMDAwMiIsImFsZyI6IkhTNTEyIiwidiI6IjIuMCIsImtpZCI6IjIyODZiYWY2LWQwNDgtNGMyZi04YzdkLWQxNjdiMTcyNWE1YiJ9.eyJhdWQiOiJodHRwczovL29hdXRoLnpvb20udXMiLCJ1aWQiOiI3aGVWQUJTYlFRV1FPT2lnSElQSnpRIiwidmVyIjoxMCwiYXVpZCI6ImYzMDJjNGI4NThlMWEwYzk2Mzg3NWI4N2E0YTQ4YTBkMjQ0ZjA5NDE2NTEwMWE1NWE4ZTYyNDk4ODgwMjkwYTEiLCJuYmYiOjE3NDQyODExMjYsImNvZGUiOiJBbzFHd05mNFJ5RzVlQVBlZ3VaUTJDSkhyZ0J4TWZZZ1EiLCJpc3MiOiJ6bTpjaWQ6SUM5d0UzbXNTZUcyam05NkUwd2xzZyIsImdubyI6MCwiZXhwIjoxNzQ0Mjg0NzI2LCJ0eXBlIjowLCJpYXQiOjE3NDQyODExMjYsImFpZCI6Iko5V2FWWEs0U3pXZ1FPUXNjMEtnUGcifQ.56is3rGCMs0Ysse1qa9gIPT9JmO-rNfKlZmtcW0ZZmLa3I3RSLImnk_E6W9Pr1xpbs104dqvWtJ8aCLlBn5U2Q"; // You should replace this with the dynamic token
            String zoomLink = zoomService.createMeeting(
                    "Interview for " + application.getOffer().getTitle(),   // Topic
                    "2025-04-11T10:00:00Z",                                // Start time (example)
                    30,                                                    // Duration in minutes
                    accessToken                                             // OAuth token
            );

            // Send Email Notification with the Zoom link
            emailService.sendApplicationAcceptedEmail(
                    "omar.ben.mahmoud2002@gmail.com", // Recipient email (can be dynamically fetched)
                    "Mr User",                         // Recipient name (can be dynamically fetched)
                    application.getOffer().getTitle(),  // Offer title
                    zoomLink                             // Zoom meeting link
            );
        } else {
            throw new RuntimeException("Application not found");
        }
    }




    @Override
    public void denyApplication(Long applicationId) {
        Optional<Application> optionalApplication = applicationRepository.findById(applicationId);
        if (optionalApplication.isPresent()) {
            Application application = optionalApplication.get();
            application.setStatus("DENIED");
            applicationRepository.delete(application); // Deletes application from DB
        } else {
            throw new RuntimeException("Application not found");
        }
    }
    @Override
    public Map<Offer, Integer> getBestOffers() {
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        Date dateThirtyDaysAgo = java.sql.Date.valueOf(thirtyDaysAgo);

        List<Offer> offers = offerRepository.findByDatePubAfter(dateThirtyDaysAgo);
        Map<Offer, Integer> offerScores = new HashMap<>();

        for (Offer offer : offers) {
            int numberOfComments = offer.getComments().size();
            int numberOfApplications = offer.getApplications().size();
            // Calculate score, here adding comments and applications
            int score = numberOfComments + numberOfApplications;

            offerScores.put(offer, score);
        }

        return offerScores;
    }
    public File generateScrapedDataFile(Long offerId) throws IOException {
        // Fetch the offer by ID
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new RuntimeException("Offer not found"));
        // Get the URL to scrape from the offer's description field
        String urlToScrape = offer.getDescription(); // Assuming description stores the URL
        // Scrape the company data using the WebScraperService
        Map<String, String> companyData = webScraperService.scrapeCompanyData(urlToScrape);
        // Generate a file with the scraped data
        String filename = "scraped_data_offer_" + offerId;
        return webScraperService.generateFile(companyData, filename); // Generate the file
    }
    @Override
    public File triggerScraping(Long offerId) throws IOException {
        // Fetch the offer by ID
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new RuntimeException("Offer not found"));
        // Get the URL to scrape from the offer's description field
        String urlToScrape = offer.getDescription(); // Assuming description stores the URL
        // Scrape the company data using the WebScraperService
        Map<String, String> companyData = webScraperService.scrapeCompanyData(urlToScrape);
        // Generate and return the file with scraped data
        String filename = "scraped_data_offer_" + offerId;
        return webScraperService.generateFile(companyData, filename); // Generate and return the file
    }

    public Offer updateOfferWithImage(Long id, Offer updatedOffer, MultipartFile imageFile) {
        Offer existingOffer = offerRepository.findById(id).orElse(null);

        if (existingOffer != null) {
            existingOffer.setTitle(updatedOffer.getTitle());
            existingOffer.setDescription(updatedOffer.getDescription());
            existingOffer.setDatePub(updatedOffer.getDatePub());
            existingOffer.setDateExp(updatedOffer.getDateExp());
            existingOffer.setCategory(updatedOffer.getCategory());

            // Handle image upload
            if (imageFile != null && !imageFile.isEmpty()) {
                try {
                    // Save image to local directory
                    String imagePath = "uploads/" + UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
                    File destinationFile = new File(imagePath);
                    destinationFile.getParentFile().mkdirs(); // Create directories if not exist
                    imageFile.transferTo(destinationFile);

                    existingOffer.setImage(imagePath); // Save image path to DB (assuming your image field stores path)
                } catch (IOException e) {
                    throw new RuntimeException("Error saving image: " + e.getMessage());
                }
            }

            return offerRepository.save(existingOffer);
        }

        return null;
    }



}


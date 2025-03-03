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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j

public class OfferService implements IOfferService {
    OfferRepository offerRepository;
    ApplicationRepository applicationRepository;
    EmailService emailService;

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

    @Override
    public byte[] generatePdfForOffer(Offer offer) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            // Create a content stream to write text to the page
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                // Fonts
                PDType1Font boldFont = PDType1Font.HELVETICA_BOLD;
                PDType1Font regularFont = PDType1Font.HELVETICA;
                int headerSize = 18;
                int bodySize = 12;
                int smallSize = 10;

                float margin = 50;
                float yStart = page.getMediaBox().getHeight() - margin;
                float yPosition = yStart;

                // Add Logo to PDF
                try {
                    PDImageXObject logo = PDImageXObject.createFromFile("src/main/resources/images/logo.png", document);
                    contentStream.drawImage(logo, margin, yPosition - 100, 150, 50); // Adjust size as needed
                    yPosition -= 60;  // Adjust the position after the logo
                } catch (IOException e) {
                    log.error("Logo not found or cannot be added: " + e.getMessage());
                }

                // Title Section
                contentStream.setFont(boldFont, headerSize);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("OFFER DETAILS");
                contentStream.endText();

                yPosition -= 20;
                contentStream.moveTo(margin, yPosition);
                contentStream.lineTo(page.getMediaBox().getWidth() - margin, yPosition);
                contentStream.stroke();
                yPosition -= 20;

                // Offer Title and Description
                contentStream.setFont(boldFont, bodySize);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Title:");
                contentStream.newLineAtOffset(250, 0);
                contentStream.showText(offer.getTitle());
                contentStream.endText();
                yPosition -= 15;

                contentStream.setFont(regularFont, smallSize);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Description: " + offer.getDescription());
                contentStream.endText();
                yPosition -= 40;

                // Publication and Expiry Dates
                contentStream.setFont(boldFont, bodySize);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Publication Date:");
                contentStream.newLineAtOffset(250, 0);
                contentStream.showText("Expiry Date:");
                contentStream.endText();
                yPosition -= 15;

                contentStream.setFont(regularFont, smallSize);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText(offer.getDatePub().toString());
                contentStream.newLineAtOffset(250, 0);
                contentStream.showText(offer.getDateExp().toString());
                contentStream.endText();
                yPosition -= 40;

                // Category Section
                contentStream.setFont(boldFont, bodySize);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Category:");
                contentStream.endText();
                yPosition -= 15;

                contentStream.setFont(regularFont, smallSize);
                contentStream.beginText();
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText(offer.getCategory());
                contentStream.endText();
                yPosition -= 30;

                // Optionally, you can add more formatting or sections as needed

            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            // Save the PDF to a byte array and return it
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            document.save(byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Failed to generate PDF: " + e.getMessage(), e);
        }
    }


    @Override
    public void saveOffer(Offer offer) {
        offerRepository.save(offer);
    }

    @Override
    public void acceptApplication(Long applicationId) {
        Optional<Application> optionalApplication = applicationRepository.findById(applicationId);
        if (optionalApplication.isPresent()) {
            Application application = optionalApplication.get();
            application.setStatus("ACCEPTED");
            applicationRepository.save(application);

            // Send Email Notification
            emailService.sendApplicationAcceptedEmail("omar.ben.mahmoud2002@gmail.com",
                    "Mr User",
                    application.getOffer().getTitle());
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


}

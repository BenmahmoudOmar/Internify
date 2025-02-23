package com.esprit.spring.PiProject.Controllers;

import com.esprit.spring.PiProject.Repository.OfferRepository;
import com.esprit.spring.PiProject.Services.IOfferService;
import com.esprit.spring.PiProject.Services.OfferService;
import com.esprit.spring.PiProject.entities.Application;
import com.esprit.spring.PiProject.entities.Comment;
import com.esprit.spring.PiProject.entities.Offer;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/offers")
@CrossOrigin(origins = "http://localhost:4200")
public class OfferController {
    private final OfferRepository offerRepository;
    IOfferService offerService;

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
}

package com.esprit.spring.PiProject.Controllers;

import com.esprit.spring.PiProject.Services.IOfferService;
import com.esprit.spring.PiProject.Services.OfferService;
import com.esprit.spring.PiProject.entities.Comment;
import com.esprit.spring.PiProject.entities.Offer;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/offers")
public class OfferController {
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

    @PutMapping("/Update-Offer")
    public Offer updateOffer(@RequestBody Offer offer) {
        return offerService.EditOffer(offer);
    }

    @GetMapping("/NumberOfComments/{id}")
    public int NumberOfComments(@PathVariable Long id) {
        return offerService.NumberOfComment(id);
    }
    @GetMapping("/search")
    public ResponseEntity<List<Offer>> searchOffers(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        List<Offer> offers = offerService.searchOffers(title, category, startDate, endDate);
        return ResponseEntity.ok(offers);
    }
}

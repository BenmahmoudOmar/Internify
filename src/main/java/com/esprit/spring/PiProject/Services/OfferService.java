package com.esprit.spring.PiProject.Services;

import com.esprit.spring.PiProject.Repository.OfferRepository;
import com.esprit.spring.PiProject.entities.Application;
import com.esprit.spring.PiProject.entities.Comment;
import com.esprit.spring.PiProject.entities.Offer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j

public class OfferService implements IOfferService {
    OfferRepository offerRepository;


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
}

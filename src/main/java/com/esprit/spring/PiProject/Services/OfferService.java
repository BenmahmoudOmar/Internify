package com.esprit.spring.PiProject.Services;

import com.esprit.spring.PiProject.Repository.OfferRepository;
import com.esprit.spring.PiProject.entities.Offer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j

public class OfferService implements IOfferService{
    OfferRepository offerRepository;


    @Override
    public Offer AddOffer(Offer offer) {
        return offerRepository.save(offer);
    }

    @Override
    public Offer EditOffer(Offer offer) {
        return offerRepository.save(offer);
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
    public int NumberOfOffers(){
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
    public List<Offer> searchOffers(String title, String category, Date startDate, Date endDate) {
        return offerRepository.searchOffers(title, category, startDate, endDate);
    }


}

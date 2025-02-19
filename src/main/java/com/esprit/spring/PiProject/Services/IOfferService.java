package com.esprit.spring.PiProject.Services;

import com.esprit.spring.PiProject.entities.Application;
import com.esprit.spring.PiProject.entities.Offer;

import java.util.Date;
import java.util.List;

public interface IOfferService {
    public Offer AddOffer(Offer offer);
    public Offer EditOffer(Offer offer);
    public void DeleteOffer(Long id);
    public List<Offer> GetAllOffers();
    public int NumberOfComment(Long id);

    int NumberOfOffers();

    List<Offer> searchOffers(String title, String category, Date startDate, Date endDate);
}

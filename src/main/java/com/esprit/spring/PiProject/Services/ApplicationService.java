package com.esprit.spring.PiProject.Services;

import com.esprit.spring.PiProject.Repository.ApplicationRepository;
import com.esprit.spring.PiProject.Repository.OfferRepository;
import com.esprit.spring.PiProject.Repository.UserRepository;
import com.esprit.spring.PiProject.entities.Application;
import com.esprit.spring.PiProject.entities.Offer;
import com.esprit.spring.PiProject.entities.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class ApplicationService implements  IApplicationService {
    ApplicationRepository applicationRepository;
    OfferRepository offerRepository;
    UserRepository userRepository;


    @Override
    public Application AddApplication(Application application) {
        return applicationRepository.save(application);
    }

    @Override
    public Application EditApplication(Application application) {
        return applicationRepository.save(application);
    }

    @Override
    public void DeleteApplication(Long id) {
         applicationRepository.deleteById(id);
    }

    @Override
    public List<Application> GetAllApplications() {
        return applicationRepository.findAll();
    }

    @Override
    public Application applyForOffer(Long offerId, int userId, String cv, String motivationLetter) {
        // Find the Offer and User by their IDs
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new RuntimeException("Offer not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Create a new Application object
        Application application = new Application();
        application.setOffer(offer);
        application.setUser(user);
        application.setCv(cv);
        application.setMotivationLetter(motivationLetter);
        application.setPostDate(new Date());
        application.setStatus("Pending");

        // Save the Application to the database
        return applicationRepository.save(application);}

}

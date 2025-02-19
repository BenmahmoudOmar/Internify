package com.esprit.spring.PiProject.Services;

import com.esprit.spring.PiProject.Repository.ApplicationRepository;
import com.esprit.spring.PiProject.entities.Application;

import java.util.List;

public interface IApplicationService {
    public Application AddApplication(Application application);
    public Application EditApplication(Application application);
    public void DeleteApplication(Long id);
    public List<Application> GetAllApplications();

    Application applyForOffer(Long offerId, int userId, String cv, String motivationLetter);
}

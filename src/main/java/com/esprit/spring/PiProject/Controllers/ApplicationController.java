package com.esprit.spring.PiProject.Controllers;

import com.esprit.spring.PiProject.Services.IApplicationService;
import com.esprit.spring.PiProject.entities.Application;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/Application")
public class ApplicationController {
    IApplicationService applicationService;



    @GetMapping("/retrieve-all-application")
    public List<Application> getApplications() {
        List<Application> listApplications = applicationService.GetAllApplications();
        return listApplications;
    }
    @PostMapping("/Add-Application")
    public Application addApplication(@RequestBody Application application) {
        return applicationService.AddApplication(application);
    }
    @DeleteMapping("/Delete-Application/{id}")
    public void deleteApplication(@PathVariable Long id) {
        applicationService.DeleteApplication(id);
    }
    @PutMapping("/Update-Application")
    public Application updateApplication(@RequestBody Application application) {
        return applicationService.EditApplication(application);
    }
    @PostMapping("/apply")
    public ResponseEntity<Application> applyForOffer(
            @RequestParam Long offerId,
            @RequestParam int userId,
            @RequestParam String cv,
            @RequestParam String motivationLetter) {

        // Call the service to apply for the offer
        Application application = applicationService.applyForOffer(offerId, userId, cv, motivationLetter);

        // Return the response with the application
        return ResponseEntity.ok(application);
    }
}

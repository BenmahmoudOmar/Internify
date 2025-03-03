package com.esprit.spring.PiProject.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Offer {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private long id;
  private String title;
  private String description;
  private String image;
  private Date datePub;
  private Date dateExp;
  private String category;
  @JsonIgnore
  @OneToMany(mappedBy = "offer", cascade = CascadeType.ALL)
  private Set<Comment> comments = new HashSet<>();
  @JsonIgnore
  @OneToMany(mappedBy = "offer", cascade = CascadeType.ALL)
  private Set<Application> applications = new HashSet<>();
  @JsonIgnore
  @ManyToOne
  User user;

  public void acceptApplication(Application application) {
    if (applications.contains(application)) {
      application.setStatus("ACCEPTED");  // Set status as string
    }
  }

  // Method to deny (delete) an application
  public void denyApplication(Application application) {
    if (applications.contains(application)) {
      // Remove the application from the offer's set
      applications.remove(application);
      // Set status to DENIED as a String
      application.setStatus("DENIED");
      application.getOffer().getApplications().remove(application);  // Ensure the application is removed from the offer
    }
  }

}

package com.esprit.spring.PiProject.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
        import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
  @NotBlank(message = "Le titre est requis")
  @Size(min = 3, message = "Le titre doit contenir au moins 3 caractères")
  private String title;
  @NotBlank(message = "La description est requise")
  @Size(min = 10, message = "La description doit contenir au moins 10 caractères")
  private String description;
  private String image;
  @NotNull(message = "La date de publication est requise")
  private Date datePub;
  @NotNull(message = "La date d'expiration est requise")
  @Future(message = "La date d'expiration doit être dans le futur")
  private Date dateExp;
  @NotBlank(message = "La catégorie est requise")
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



}

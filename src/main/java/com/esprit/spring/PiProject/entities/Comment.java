package com.esprit.spring.PiProject.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @NotBlank(message = "Le commentaire ne peut pas être vide.")
    @Size(min = 5, max = 500, message = "Le commentaire doit avoir entre 5 et 500 caractères.")
    private String content;
    private Date creationDate;
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "offer_id")
    private Offer offer;
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    @Column(name = "report_count")
    private int reportCount = 0;
    @ManyToMany
    @JoinTable(
            name = "reported_users",
            joinColumns = @JoinColumn(name = "comment_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> reportedByUsers;



}

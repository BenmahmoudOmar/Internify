package com.esprit.spring.PiProject.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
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

public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private Date PostDate;
    private String status;
    private String cv;
    private String MotivationLetter;
    @JsonIgnore
    @ManyToOne
    Offer offer;
    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "user_id")
    User user;

}

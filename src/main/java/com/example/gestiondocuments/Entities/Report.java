package com.example.gestiondocuments.Entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    private String filePath;

    @Temporal(TemporalType.DATE)
    private Date submissionDate;

    private boolean validatedByCompany = false; // Default: false

    // Relationships
    @ManyToOne
    @JoinColumn(name = "jobseeker_id", nullable = false)
    private JobSeeker jobSeeker;

    @OneToOne
    @JoinColumn(name = "offer_id", unique = true, nullable = false) // One report per offer
    private Offer offer;
}

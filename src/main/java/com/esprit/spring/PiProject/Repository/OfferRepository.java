package com.esprit.spring.PiProject.Repository;

import com.esprit.spring.PiProject.entities.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {
    List<Offer> findByDateExpBefore(Date date);
    @Query("SELECT o FROM Offer o WHERE " +
            "(:title IS NULL OR LOWER(o.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
            "AND (:category IS NULL OR o.category = :category) " +
            "AND (:startDate IS NULL OR o.datePub >= :startDate) " +
            "AND (:endDate IS NULL OR o.dateExp <= :endDate) " +
            "ORDER BY o.datePub DESC") // Removed premium sorting
    List<Offer> searchOffers(@Param("title") String title,
                             @Param("category") String category,
                             @Param("startDate") Date startDate,
                             @Param("endDate") Date endDate);
}

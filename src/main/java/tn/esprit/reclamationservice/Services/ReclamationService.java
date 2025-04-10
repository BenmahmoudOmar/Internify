package tn.esprit.reclamationservice.Services;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tn.esprit.reclamationservice.Entities.Reclamation;
import tn.esprit.reclamationservice.Entities.Status;
import tn.esprit.reclamationservice.Entities.User;
import tn.esprit.reclamationservice.Repository.ReclamationRepository;
import tn.esprit.reclamationservice.Repository.UserRepository;

import java.util.List;
import java.util.Optional;


@Service
public class ReclamationService {

    private final ReclamationRepository reclamationRepository;
    private final UserRepository userRepository;

    public ReclamationService(ReclamationRepository reclamationRepository, UserRepository userRepository) {
        this.reclamationRepository = reclamationRepository;
        this.userRepository = userRepository;
    }

    public ResponseEntity<?> createReclamation(Reclamation reclamation, Long userId) {
        try {
            // Basic validation
            if (reclamation.getSubject() == null || reclamation.getSubject().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: Subject is required.");
            }

            if (reclamation.getMessage() == null || reclamation.getMessage().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: Message is required.");
            }

            // Load user
            Optional<User> userOptional = userRepository.findById(userId);
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("Error: User not found with ID = " + userId);
            }

            reclamation.setUser(userOptional.get());

            // Save
            Reclamation saved = reclamationRepository.save(reclamation);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }

    public ResponseEntity<?> createReclamation1(Reclamation reclamation, String username) {
        try {
            // Basic validation for subject and message
            if (reclamation.getSubject() == null || reclamation.getSubject().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: Subject is required.");
            }

            if (reclamation.getMessage() == null || reclamation.getMessage().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: Message is required.");
            }

            // Check if username is provided
            if (username == null || username.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: Username is required.");
            }

            // Load user by username
            Optional<User> userOptional = userRepository.findByUsername(username);
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("Error: User not found with username = " + username);
            }

            reclamation.setUser(userOptional.get());

            // Save the reclamation
            Reclamation saved = reclamationRepository.save(reclamation);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }



    public List<Reclamation> getAllReclamations() {
        return reclamationRepository.findAll();
    }

    public Reclamation getReclamationById(Long id) {
        return reclamationRepository.findById(id).orElse(null);
    }

    public ResponseEntity<?> updateReclamation(Long id, Reclamation updatedReclamation) {
        try {
            if (updatedReclamation.getSubject() == null || updatedReclamation.getSubject().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: Subject is required.");
            }

            if (updatedReclamation.getMessage() == null || updatedReclamation.getMessage().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Error: Message is required.");
            }

            Optional<Reclamation> existingOptional = reclamationRepository.findById(id);
            if (existingOptional.isEmpty()) {
                return ResponseEntity.status(404).body("Error: Reclamation not found");
            }

            Reclamation existing = existingOptional.get();
            existing.setSubject(updatedReclamation.getSubject());
            existing.setMessage(updatedReclamation.getMessage());
            existing.setStatus(updatedReclamation.getStatus());



            Reclamation saved = reclamationRepository.save(existing);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }


    public ResponseEntity<?> updateReclamation1(Reclamation updatedReclamation) {

        updatedReclamation.setStatus(Status.RESOLVED);


            Reclamation saved = reclamationRepository.save(updatedReclamation);
            return ResponseEntity.ok(saved);


    }


    public void deleteReclamation(Long id) {
        reclamationRepository.deleteById(id);
    }


    public long countPendingReclamations() {
        return reclamationRepository.countByStatus(Status.PENDING);
    }

    public long countResolvedReclamations() {
        return reclamationRepository.countByStatus(Status.RESOLVED);
    }
}

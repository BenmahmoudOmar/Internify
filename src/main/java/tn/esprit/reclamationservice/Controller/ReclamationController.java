package tn.esprit.reclamationservice.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.reclamationservice.Entities.Reclamation;
import tn.esprit.reclamationservice.Repository.ReclamationRepository;
import tn.esprit.reclamationservice.Services.LocationStorageUtil;
import tn.esprit.reclamationservice.Services.MailSendService;
import tn.esprit.reclamationservice.Services.ReclamationService;

import java.util.List;

@RestController
@RequestMapping("/api/reclamations")
public class ReclamationController {
@Autowired
    private  ReclamationService reclamationService;


    @Autowired
    private MailSendService mailSendService;

    @Autowired
    private LocationStorageUtil locationStorageUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping("/save-resolved")
    public String saveResolvedReclamations(@RequestBody List<ObjectNode> resolvedReclamations) {
        locationStorageUtil.saveResolvedReclamations(objectMapper, resolvedReclamations);
        return "Resolved Reclamations saved successfully!";
    }

    @GetMapping("/resolved")
    public List<ObjectNode> getResolvedReclamations() {
        return locationStorageUtil.getResolvedReclamations(objectMapper);
    }

    @DeleteMapping("/resolved/clear")
    public ResponseEntity<String> clearResolvedReclamations() {
        locationStorageUtil.clearResolvedReclamations(objectMapper);
        return ResponseEntity.ok("All resolved reclamations have been cleared.");
    }



    // Endpoint to send email
    @PostMapping("/send")
    public String sendEmail(@RequestParam String toEmail,
                            @RequestParam String body,
                            @RequestParam String subject) {
        try {
            // Call the sendEmail method in MailSendService
            mailSendService.sendEmail(toEmail, body, subject);
            return "Email sent successfully!";
        } catch (Exception e) {
            return "Error sending email: " + e.getMessage();
        }
    }

    @Autowired
    private ReclamationRepository ReclamationRepository;

    public ReclamationController(ReclamationService reclamationService) {
        this.reclamationService = reclamationService;
    }

    // ✅ Add Reclamation with userId passed from frontend
    @PostMapping("/add/{userId}")
    public ResponseEntity<?> createReclamation(@PathVariable Long userId, @RequestBody Reclamation reclamation) {
        return reclamationService.createReclamation(reclamation, userId);
    }

    @PostMapping("/add1/{userId}")
    public ResponseEntity<?> createReclamation1(@PathVariable String userId, @RequestBody Reclamation reclamation) {
        return reclamationService.createReclamation1(reclamation, userId);
    }

    // ✅ Update Reclamation with validation
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateReclamation(@PathVariable Long id, @RequestBody Reclamation updatedReclamation) {
        return reclamationService.updateReclamation(id, updatedReclamation);
    }

    @PutMapping("/update1")
    public ResponseEntity<?> updateReclamation1( @RequestBody Reclamation updatedReclamation) {
        return reclamationService.updateReclamation1( updatedReclamation);
    }

    // ✅ Get all
    @GetMapping("/all")
    public List<Reclamation> getAllReclamations() {
        return reclamationService.getAllReclamations();
    }

    // ✅ Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getReclamationById(@PathVariable Long id) {
        List<Reclamation> reclamation = ReclamationRepository.findByUserId(id);
        if (reclamation == null) {
            return ResponseEntity.status(404).body("Reclamation not found with ID = " + id);
        }
        return ResponseEntity.ok(reclamation);
    }

    // ✅ Delete by ID
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteReclamation(@PathVariable Long id) {
        try {
            reclamationService.deleteReclamation(id);
            return ResponseEntity.ok("Reclamation deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting reclamation: " + e.getMessage());
        }
    }


    @GetMapping("/stats")
    public ReclamationStats getReclamationStats() {
        long pending = reclamationService.countPendingReclamations();
        long resolved = reclamationService.countResolvedReclamations();
        return new ReclamationStats(pending, resolved);
    }
}

class ReclamationStats {
    private long pending;
    private long resolved;

    public ReclamationStats(long pending, long resolved) {
        this.pending = pending;
        this.resolved = resolved;
    }

    // Getters
    public long getPending() {
        return pending;
    }

    public long getResolved() {
        return resolved;
    }
}

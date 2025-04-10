package tn.esprit.reclamationservice.Services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class LocationStorageUtil {

    private static final String RECLAMATION_FILE = "Reclamation.json";

    public void saveResolvedReclamations(ObjectMapper objectMapper, List<ObjectNode> reclamations) {
        File file = new File(RECLAMATION_FILE);
        ArrayNode records;
        try {
            if (file.exists()) {
                // Read the existing JSON array from the file
                records = (ArrayNode) objectMapper.readTree(file);
            } else {
                // Create a new JSON array if file doesn't exist
                records = objectMapper.createArrayNode();
            }

            // Add all new resolved reclamations
            for (ObjectNode reclamation : reclamations) {
                records.add(reclamation);
            }

            // Write the updated JSON array back to the file
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, records);
            System.out.println("Reclamations saved successfully.");
        } catch (IOException e) {
            System.err.println("Error saving reclamations: " + e.getMessage());
        }
    }


    public List<ObjectNode> getResolvedReclamations(ObjectMapper objectMapper) {
        File file = new File(RECLAMATION_FILE);
        List<ObjectNode> reclamations = new ArrayList<>();
        try {
            if (file.exists()) {
                // Read the existing JSON array from the file
                ArrayNode records = (ArrayNode) objectMapper.readTree(file);

                // Convert the ArrayNode to a List of ObjectNode
                for (JsonNode record : records) {
                    reclamations.add((ObjectNode) record);
                }
            } else {
                System.out.println("No reclamation records found.");
            }
        } catch (IOException e) {
            System.err.println("Error reading reclamations: " + e.getMessage());
        }
        return reclamations;
    }

    public void clearResolvedReclamations(ObjectMapper objectMapper) {
        File file = new File(RECLAMATION_FILE);
        try {
            // Overwrite the file with an empty JSON array
            ArrayNode emptyArray = objectMapper.createArrayNode();
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, emptyArray);
            System.out.println("Reclamations cleared successfully.");
        } catch (IOException e) {
            System.err.println("Error clearing reclamations: " + e.getMessage());
        }
    }

}

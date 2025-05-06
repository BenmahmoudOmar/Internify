package tn.esprit.utility;

import com.opencsv.*;
import com.opencsv.exceptions.CsvException;
import org.springframework.stereotype.Service;
import tn.esprit.Entities.Entreprise;

import java.io.*;
import java.util.*;

@Service
public class CompanyDatasetService {

    private static final String DATASET_PATH = "ScoreEn/company.csv";

    public void overwriteCompany(Entreprise entreprise) throws IOException, CsvException {
        List<String[]> allData;
        boolean updated = false;

        try (CSVReader reader = new CSVReader(new FileReader(DATASET_PATH))) {
            allData = reader.readAll();
        }

        String[] header = allData.get(0);
        List<String[]> updatedData = new ArrayList<>();
        updatedData.add(header);

        for (int i = 1; i < allData.size(); i++) {
            String[] row = allData.get(i);
            if (row[0].equalsIgnoreCase(entreprise.getUser().getUsername())) {
                updatedData.add(toRow(entreprise));
                updated = true;
            } else {
                updatedData.add(row);
            }
        }

        if (!updated) {
            updatedData.add(toRow(entreprise));
        }

        try (CSVWriter writer = new CSVWriter(new FileWriter(DATASET_PATH))) {
            writer.writeAll(updatedData);
        }
    }

    private String[] toRow(Entreprise entreprise) {
        String name = entreprise.getUser().getUsername();
        String rating = entreprise.getRatings() != null ? entreprise.getRatings().toString() : "0.0";
        String reviewCount = entreprise.getReviewCount() != null ? entreprise.getReviewCount().toString() : "0.0";
        String hq = entreprise.getHq() != null ? entreprise.getHq() : "Unknown HQ";

        return new String[] {
                name,
                rating,
                reviewCount,
                hq,
                ""  // Leave score empty for later prediction
        };
    }

    public void updateScoreAttractivite(String username, String score) throws IOException, CsvException {
        List<String[]> allData;

        try (CSVReader reader = new CSVReader(new FileReader(DATASET_PATH))) {
            allData = reader.readAll();
        }

        String[] header = allData.get(0);
        List<String[]> updatedData = new ArrayList<>();
        updatedData.add(header);

        for (int i = 1; i < allData.size(); i++) {
            String[] row = allData.get(i);
            if (row[0].equalsIgnoreCase(username)) {
                row[4] = score; // Assuming score_attractivite is in column index 4
            }
            updatedData.add(row);
        }

        try (CSVWriter writer = new CSVWriter(new FileWriter(DATASET_PATH))) {
            writer.writeAll(updatedData);
        }
    }
}

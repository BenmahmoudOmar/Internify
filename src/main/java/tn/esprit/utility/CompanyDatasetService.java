package tn.esprit.utility;

import com.opencsv.*;
import com.opencsv.exceptions.CsvException;
import org.springframework.stereotype.Service;
import tn.esprit.Entities.Entreprise;

import java.io.*;
import java.util.*;

@Service
public class CompanyDatasetService {

    private static final String DATASET_PATH = "company.csv";
    public void overwriteCompany(Entreprise entreprise) throws IOException, CsvException {
        List<String[]> allData;
        boolean updated = false;

        try (CSVReader reader = new CSVReader(new FileReader(DATASET_PATH))) {
            allData = reader.readAll();
        }

        String[] header = allData.get(0);
        List<String[]> updatedData = new ArrayList<>();
        updatedData.add(header);

        Map<String, Integer> hqEncoding = buildHqEncoding(allData);

        List<Double> ratingsList = new ArrayList<>();
        List<Double> reviewCountList = new ArrayList<>();
        List<Double> hqEncodedList = new ArrayList<>();

        // Collect all values to re-normalize
        for (int i = 1; i < allData.size(); i++) {
            String[] row = allData.get(i);
            try {
                ratingsList.add(Double.parseDouble(row[1]));
            } catch (NumberFormatException e) {
                ratingsList.add(0.0);
            }
            try {
                reviewCountList.add(Double.parseDouble(row[2]));
            } catch (NumberFormatException e) {
                reviewCountList.add(0.0);
            }
            hqEncodedList.add((double) hqEncoding.getOrDefault(row[3], 0));
        }

        // Get values from Entreprise object with null safety
        double entRating = entreprise.getRatings() != null ? entreprise.getRatings() : 0.0;
        double entReview = entreprise.getReviewCount() != null ? entreprise.getReviewCount() : 0.0;
        String entHq = entreprise.getHq() != null ? entreprise.getHq() : "Unknown HQ";

        ratingsList.add(entRating);
        reviewCountList.add(entReview);
        int encodedHq = hqEncoding.computeIfAbsent(entHq, k -> hqEncoding.size());
        hqEncodedList.add((double) encodedHq);

        double minRating = Collections.min(ratingsList);
        double maxRating = Collections.max(ratingsList);
        double minReview = Collections.min(reviewCountList);
        double maxReview = Collections.max(reviewCountList);
        double minHq = Collections.min(hqEncodedList);
        double maxHq = Collections.max(hqEncodedList);

        for (int i = 1; i < allData.size(); i++) {
            String[] row = allData.get(i);
            if (row[0].equalsIgnoreCase(entreprise.getUser().getUsername())) {
                updatedData.add(toRow(entreprise, minRating, maxRating, minReview, maxReview, minHq, maxHq, encodedHq));
                updated = true;
            } else {
                updatedData.add(row);
            }
        }

        if (!updated) {
            updatedData.add(toRow(entreprise, minRating, maxRating, minReview, maxReview, minHq, maxHq, encodedHq));
        }

        try (CSVWriter writer = new CSVWriter(new FileWriter(DATASET_PATH))) {
            writer.writeAll(updatedData);
        }
    }

    private String[] toRow(Entreprise entreprise, double minRating, double maxRating,
                           double minReview, double maxReview, double minHq, double maxHq,
                           int encodedHq) {
        String name = entreprise.getUser().getUsername();
        double rating = minMaxScale(entreprise.getRatings(), minRating, maxRating);
        double reviewCount = minMaxScale(entreprise.getReviewCount(), minReview, maxReview);
        double scaledHq = minMaxScale(encodedHq, minHq, maxHq);

        // 🔽 If HQ is "Unknown HQ", override with 0.1
        if ("Unknown HQ".equalsIgnoreCase(entreprise.getHq())) {
            scaledHq = 0.1;
        }
        return new String[] {
                name,
                String.valueOf(rating),
                String.valueOf(reviewCount),
                String.valueOf(scaledHq),
                ""  // Leave score empty for later prediction
        };
    }

    private double minMaxScale(double value, double min, double max) {
        return max - min == 0 ? 0 : (value - min) / (max - min);
    }

    private Map<String, Integer> buildHqEncoding(List<String[]> allData) {
        Map<String, Integer> encoding = new HashMap<>();
        int code = 0;
        for (int i = 1; i < allData.size(); i++) {
            String hq = allData.get(i)[3]; // HQ is in column 4 (index 3)
            if (!encoding.containsKey(hq)) {
                encoding.put(hq, code++);
            }
        }
        return encoding;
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

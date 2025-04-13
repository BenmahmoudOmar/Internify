package com.esprit.spring.PiProject.Services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.Map;

@Service
public class WebScraperService {

    // Generate the output file based on the data
    public File generateFile(Map<String, String> data, String filename) throws IOException {
        File file = new File("company-info/" + filename + ".txt");
        file.getParentFile().mkdirs(); // Ensure the directory exists
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Map.Entry<String, String> entry : data.entrySet()) {
                writer.write(entry.getKey() + ": " + entry.getValue());
                writer.newLine();
            }
        }
        return file;
    }

    // Scrape the company data by invoking the Python script
    public Map<String, String> scrapeCompanyData(String url) throws IOException {
        // Specify the path to your Python script and make sure it's correct
        String pythonScriptPath = "C:\\\\Users\\\\benma\\\\OneDrive\\\\Desktop\\\\WebScrapping.py";

        // Create the ProcessBuilder to run the Python script
        ProcessBuilder processBuilder = new ProcessBuilder("C:\\Users\\benma\\AppData\\Local\\Programs\\Python\\Python313\\python.exe", pythonScriptPath, url);
        processBuilder.redirectErrorStream(true);

        // Start the process and capture output
        Process process = processBuilder.start();
        StringBuilder jsonOutput = new StringBuilder();

        // Capture the output from the Python script
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                jsonOutput.append(line);
            }
        }

        // Wait for the process to finish
        try {
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.out.println("test1");
                throw new IOException("Python script failed with exit code " + exitCode);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Python script interrupted", e);
        }
        // Parse the JSON output from the Python script
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(jsonOutput.toString(), new TypeReference<Map<String, String>>() {});
        } catch (IOException e) {
            throw new IOException("Failed to parse JSON output from Python script", e);
        }
    }
}

package tn.esprit.reclamationservice.Controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/predict")
public class PredictionController {

    @Value("${python.script.path}")
    private String pythonScriptPath;


    @PostMapping("/top3")
    public ResponseEntity<List<String>> predictTop3(@RequestBody String userInput) {
        try {
            // Log the incoming user input for debugging
            System.out.println("User  input received: " + userInput);

            // Call the Python script with the user input
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "C:\\Users\\Dell\\Desktop\\Reclamation-service\\venv\\Scripts\\python.exe",
                    pythonScriptPath,
                    userInput);
            processBuilder.redirectErrorStream(true);

            // Start the process and get the output
            Process process = processBuilder.start();

            // Wait for the process to finish, but with a timeout (e.g., 30 seconds)
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);

            if (!finished) {
                process.destroy();
                return ResponseEntity.status(500).body(null); // Return null or an empty list
            }

            // Capture the output from the Python script
            InputStream inputStream = process.getInputStream();
            String result = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);

            // Log the output from the Python script
            System.out.println("Python script output: " + result);

            // Parse the JSON output into a list of strings
            ObjectMapper objectMapper = new ObjectMapper();
            List<String> responses = objectMapper.readValue(result, new TypeReference<List<String>>() {});

            // Return the list of responses as the response
            return ResponseEntity.ok(responses);

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(null); // Return null or an empty list
        }
    }

}

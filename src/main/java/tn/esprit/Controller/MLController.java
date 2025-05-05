package tn.esprit.Controller;

import com.opencsv.exceptions.CsvException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.utility.CompanyDatasetService;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/anomaly")
public class MLController {

    // Path to the Python script
    @Value("${python.script.path1}")
    private String pythonScriptPath1;

    @Autowired
    private CompanyDatasetService companyDatasetService;

        @PostMapping("/predict1")
    public ResponseEntity<String> predict1(@RequestBody String requestBody) {
        try {
            // ✅ Parse JSON manually to extract the "name"
            JSONObject jsonObject = new JSONObject(requestBody);
            String name = jsonObject.getString("name");

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "C:\\\\Users\\\\Dell\\\\Desktop\\\\User\\\\.venv\\\\Scripts\\\\python.exe",
                    pythonScriptPath1, name
            );
            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            InputStream inputStream = process.getInputStream();
            String result = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8).trim();

            System.out.println("Python script output: " + result);
            process.waitFor();

            try {
                float percentage = Float.parseFloat(result);
                companyDatasetService.updateScoreAttractivite(name, String.format("%.2f", percentage));

                return ResponseEntity.ok(String.valueOf(percentage));


            } catch (NumberFormatException e) {
                System.err.println("Invalid number returned from Python script: " + result);
                return ResponseEntity.status(500).body("{\"message\": \"Invalid number returned from Python script\"}");
            } catch (CsvException e) {
                throw new RuntimeException(e);
            }

        } catch (IOException | InterruptedException | JSONException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("{\"message\": \"An error occurred while processing the request.\"}");
        }
    }

}

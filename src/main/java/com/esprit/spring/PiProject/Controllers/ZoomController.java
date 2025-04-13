package com.esprit.spring.PiProject.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@RestController
public class ZoomController {

    private final RestClient restClient;

    @Autowired
    public ZoomController(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    // Callback endpoint to receive the OAuth code
    @GetMapping("/Application/zoom/callback")
    public String zoomCallback(@RequestParam("code") String code) {
        // This code will be used to obtain the access token
        return "Received code: " + code;
    }

    // Endpoint to create a Zoom meeting
    @GetMapping("/createZoomMeeting")
    public String createZoomMeetingEndpoint(@RequestParam String topic, @RequestParam String startTime) {
        return createZoomMeeting(topic, startTime);
    }

    // Method to create a Zoom meeting using the Zoom API
    public String createZoomMeeting(String topic, String startTime) {
        try {
            String zoomApiUrl = "https://api.zoom.us/v2/users/me/meetings";

            // Fetch OAuth token dynamically (this could come from your OAuth service)
            String token = "YOUR_DYNAMIC_OAUTH_ACCESS_TOKEN"; // You should replace this with a dynamic token

            // Set up headers with the OAuth token
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Request body for creating a Zoom meeting
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("topic", topic);
            requestBody.put("type", 2);  // Scheduled meeting
            requestBody.put("start_time", startTime);  // Format: "yyyy-MM-dd'T'HH:mm:ss'Z'"
            requestBody.put("duration", 30);  // Duration in minutes
            requestBody.put("timezone", "UTC");

            // Zoom meeting settings
            Map<String, Object> settings = new HashMap<>();
            settings.put("host_video", true);
            settings.put("participant_video", true);
            settings.put("mute_upon_entry", true);
            settings.put("waiting_room", false);
            requestBody.put("settings", settings);

            // Make POST request to create the meeting
            Map<String, Object> response = restClient.post()
                    .uri(zoomApiUrl)
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            // Extract join URL from response
            if (response != null && response.containsKey("join_url")) {
                return "Meeting created: " + response.get("join_url");
            } else {
                return "Failed to create meeting. No join_url in response.";
            }
        } catch (Exception e) {
            throw new RuntimeException("Error creating Zoom meeting: " + e.getMessage(), e);
        }
    }
}

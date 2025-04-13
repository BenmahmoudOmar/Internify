package com.esprit.spring.PiProject.Services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class ZoomService {

    @Value("${zoom.apiUrl}")
    private String zoomApiUrl;

    private final RestClient restClient;

    // Constructor-based injection for RestClient
    public ZoomService(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    /**
     * Creates a Zoom meeting using the provided details.
     * @param topic The topic of the meeting.
     * @param startTime The start time of the meeting in "yyyy-MM-dd'T'HH:mm:ss'Z" format.
     * @param duration The duration of the meeting in minutes.
     * @param accessToken The OAuth access token for Zoom API authentication.
     * @return The join URL for the created meeting.
     * @throws RuntimeException If the Zoom meeting creation fails.
     */
    public String createMeeting(String topic, String startTime, int duration, String accessToken) {
        // Zoom API URL for creating a meeting
        String createMeetingUrl = "https://api.zoom.us/v2/users/me/meetings";

        // Set up the headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken); // Use the access token passed as a parameter

        // Create request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("topic", topic);
        requestBody.put("type", 2); // Scheduled meeting
        requestBody.put("start_time", startTime); // Format: "yyyy-MM-dd'T'HH:mm:ss'Z"
        requestBody.put("duration", duration);  // Meeting duration in minutes
        requestBody.put("timezone", "UTC");

        // Meeting settings
        Map<String, Object> settings = new HashMap<>();
        settings.put("host_video", true);
        settings.put("participant_video", true);
        settings.put("mute_upon_entry", true);
        settings.put("waiting_room", false);
        requestBody.put("settings", settings);

        // Make the POST request using RestClient
        Map<String, Object> response = restClient.post()
                .uri(createMeetingUrl)
                .headers(httpHeaders -> httpHeaders.addAll(headers))
                .body(requestBody)
                .retrieve()
                .body(Map.class);

        // Check the response for join URL
        if (response != null && response.containsKey("join_url")) {
            return response.get("join_url").toString();
        }

        // Throw an exception if join_url is not found in response
        throw new RuntimeException("Failed to create Zoom meeting");
    }
}

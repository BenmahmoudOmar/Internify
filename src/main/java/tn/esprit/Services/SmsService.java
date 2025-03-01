package tn.esprit.Services;

import okhttp3.*;
import org.springframework.stereotype.Service;
import java.io.IOException;

@Service
public class SmsService {

    private final String API_KEY = "724e15087b922b319deb930e29224752-512f0a6a-4f36-429d-b08f-e2814e5360a3";
    private final String BASE_URL = "https://m3z534.api.infobip.com";
    private final OkHttpClient client = new OkHttpClient();

    public String sendSms(String phoneNumber, String message) throws IOException {
        // Create the JSON body for the request
        String jsonBody = "{"
                + "\"messages\": ["
                + "{"
                + "\"destinations\": ["
                + "{"
                + "\"to\": \"" + phoneNumber + "\""
                + "}"
                + "],"
                + "\"from\": \"Internify\","
                + "\"text\": \"Your verification pin is: " + message + "\""
                + "}"
                + "]"
                + "}";



        // Prepare the HTTP request
        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));
        Request request = new Request.Builder()
                .url(BASE_URL + "/sms/2/text/advanced") // Infobip SMS endpoint
                .post(body)
                .addHeader("Authorization", "App " + API_KEY) // Authorization header with API key
                .addHeader("Content-Type", "application/json")
                .build();

        // Send the request and get the response
        try (Response response = client.newCall(request).execute()) {
            return response.body() != null ? response.body().string() : "No Response";
        }
    }
}

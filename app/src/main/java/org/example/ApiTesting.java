package org.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * The following class was written by ChatGPT on 4/8/25. I (Archie) have made a geniuine effort to understand every line
 * of code here.
 **/
public class ApiExample {
    public static void main(String[] args) {
        // 1. Create an HTTP client
        HttpClient client = HttpClient.newHttpClient();

        // 2. Create a GET request to a sample API
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.gbif.org/v1/species/suggest?datasetKey=d7dddbf4-2cf0-4f39-9b2a-bb099caae36c&isExtinct=false")) // This is a test API
                .GET()
                .build();

        // 3. Send the request and handle the response
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 4. Print response status and body
            System.out.println("Status code: " + response.statusCode());
            System.out.println("Response body: " + response.body());

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}

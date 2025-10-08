package org.example.services;

import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.Sighting;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Objects;

public class SightingService {

    SystemManager sm;
    Sighting newSpecies;

    final String suggestSpeciesEndpoint = "https://api.gbif.org/v1/species/suggest?datasetKey=d7dddbf4-2cf0-4f39-9b2a-bb099caae36c&rank=SPECIES&isExtinct=false&q=";
    final String vernacularNameEndpoint = "https://api.gbif.org/v1/species/";


    public SightingService() {this.sm = SystemManager.getInstance();}

    public Sighting getNewSpecies() {return newSpecies;}

    public boolean validSpecies(String speciesName) {
        newSpecies = new Sighting(0, null, null, null);
        if (callSpeciesSuggestAPI(speciesName)) {
            uploadSpeciesToDB();
            sm.getReviewService().addSpecies(newSpecies);
            sm.getReviewService().addSpeciesName(newSpecies.getVernacularName());
            System.out.println("Species successfully added: " + newSpecies.toString());
            return true;
        } else {
            return false;
        }
    }

    private boolean callSpeciesSuggestAPI(String speciesName) {
        String speciesAPIName = speciesName.replaceAll(" ", "%20");
        String apiResponse = callAPI(suggestSpeciesEndpoint, speciesAPIName);
        if (apiResponse != null && !apiResponse.equals("[]")) {
            JSONArray returnedSpecies = new JSONArray(apiResponse);
            if (returnedSpecies.length() > 1) {
                System.out.println("Too many species returned");
                return false;
            } else {
                JSONObject speciesDetails = returnedSpecies.getJSONObject(0);
                int speciesNameKey = speciesDetails.getInt("key");
                String returnedSpeciesName = speciesDetails.getString("species");
                System.out.println("Extracted key: " + speciesNameKey);
                System.out.println("Extracted species: " + returnedSpeciesName);
                newSpecies.setScientificName(returnedSpeciesName); //TODO: Should I check if the speciesName matches the API call suggestion?
                callVernacularNamingAPI(speciesNameKey);
                return true;
            }
        } else {
            System.out.println("No species returned");
            return false;
        }
    }

    private void callVernacularNamingAPI(int speciesKey) {
        String finalEndpoint = vernacularNameEndpoint + speciesKey + "/vernacularNames";
        String apiResponse  = callAPI(finalEndpoint, "");

        if (apiResponse != null && !apiResponse.equals("[]")) {
            JSONObject returnedJSON = new JSONObject(apiResponse);
            JSONArray returnedNames = returnedJSON.getJSONArray("results");
            for (int i = 0; i < returnedNames.length(); i++) {
                JSONObject returnedName = returnedNames.getJSONObject(i);
                if (Objects.equals(returnedName.getString("language"), "eng")) {
                    String englishVernacularName = returnedName.getString("vernacularName");
                    System.out.println("Found english vernacular name: " + englishVernacularName);
                    newSpecies.setVernacularName(englishVernacularName);
                    return;
                }
            }
        } else {
            System.out.println("No vernacular names returned");
        }
    }

    private String callAPI(String apiUrl, String speciesName) {
        // 1. Create an HTTP client
        HttpClient client = HttpClient.newHttpClient();

        String url = apiUrl;
        url = url + speciesName;

        // 2. Create a GET request to a sample API
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url)) // This is a test API
                .GET()
                .build();

        // 3. Send the request and handle the response
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 4. Print response status and body
            System.out.println("\nStatus code: " + response.statusCode());
            System.out.println("Response body: " + response.body());
            if (response.statusCode() == 200) {
                return response.body();
            } else {
                return null;
            }


        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void uploadSpeciesToDB() {
        SupabaseAuthHelper.javaInsertNewSpecies(newSpecies);
    }

    public boolean speciesIsTaken(String enteredSpeciesName) {
        boolean queryResult = Boolean.parseBoolean(SupabaseAuthHelper.javaSpeciesIsNew(enteredSpeciesName));
        System.out.println("Species " + enteredSpeciesName + " in DB: " + queryResult);
        return queryResult;
    }

}

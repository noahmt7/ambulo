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

    /**
     * This is the master method for checking if a newSpecies entered by the user is valid or not. It calls the API
     * methods and if the species is valid, it is uploaded to the DB and added to various lists used in the search
     * functionality.
     * @param speciesName A string containing the name of the species which the user entered
     * @return A boolean value which indicates if the species was valid (and therefore added to the species list) or not
     **/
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

    /**
     *  This method calls the species suggest endPoint, checking if the scientific name provided by the user matches
     *  provides a result in the GBIF database. If it does not return exactly one species, the new species is rejected.
     *  Otherwise, the species name and key are extracted for use in constructing the newSpecies object
     * @param speciesName The scientific name of the species which the user entered and is trying to add
     * @return A boolean value which is true if the API call returned a valid result
     **/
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
                newSpecies.setScientificName(returnedSpeciesName);
                callVernacularNamingAPI(speciesNameKey);
                return true;
            }
        } else {
            System.out.println("No species returned");
            return false;
        }
    }

    /**
     * This method calls the vernacular naming endPoint. It gets the first vernacular name (in english) for a given species
     * and adds that to the newSpecies object.
     * @param speciesKey This key directly references the species we are searching for namings of. This is what links
     *                   the scientific name to the vernacular name.
     **/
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

    /**
     * This is a general method for calling the various GBIF endpoints because otherwise we would end up with lots of
     * redundant code across the different endpoints. It essentially just creates a HTTP client, sends a request and then
     * returns the body of the HTTP response.
     * @param apiUrl The endpoint which we are requesting from
     * @param speciesName The name of the species we want to search for. If we are calling the vernacular naming API,
     *                    this is an empty string as we search by key rather than scientific name
     **/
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

    /**
     * This method is used to upload a species to the database. This is only done once we have confirmed that this is a
     * new species and that a species was found in the API matching the input
     **/
    public void uploadSpeciesToDB() {
        SupabaseAuthHelper.javaInsertNewSpecies(newSpecies);
    }

    /**
     * This method checks if there exists a species in the database with the users entered name already.
     * @param enteredSpeciesName The name of the species which the user entered (and the one which we are checking it
     *                           already exists)
     * @return True if the speciesIsTaken. In this case, the userInput is then invalid so the same species cannot be
     *         added more than once
     **/
    public boolean speciesIsTaken(String enteredSpeciesName) {
        boolean queryResult = Boolean.parseBoolean(SupabaseAuthHelper.javaSpeciesIsNew(enteredSpeciesName));
        System.out.println("Species " + enteredSpeciesName + " in DB: " + queryResult);
        return queryResult;
    }

}

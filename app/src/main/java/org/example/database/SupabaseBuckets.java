package org.example.database;

import io.github.cdimascio.dotenv.Dotenv;
import javafx.scene.image.Image;
import org.json.HTTP;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

public class SupabaseBuckets {

    private static HttpClient client = HttpClient.newHttpClient();

    public static String bucketGet(String imageName) {

        String url = SupabaseAuthHelper.getSupabaseURL();

        url += "/storage/v1/object/UserImages/" + imageName;

        return url;
    }

    public static void bucketPost(Path filePath) {

        File file = new File("./src/main/resources/");
        String path;
        if (file.exists()) {
            path = "./src/main/resources/";
        } else {
            path = "./";
        }

        String url = SupabaseAuthHelper.getSupabaseURL();

        try {
            // Read the file bytes
            byte[] fileBytes = Files.readAllBytes(filePath);

            // Infer content type (default to jpeg if you want to simplify)
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                //Octet-stream is used to represent some arbitrary binary file type. This is useful for when the file
                // type could not be identified
                contentType = "application/octet-stream";
            }

            String jwt = SupabaseAuthHelper.getJwtToken();

            if (jwt == null) {
                throw new IllegalStateException("Could not retrieve JWT");
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url + "/storage/v1/object/UserImages/testing.jpg"))
                    .header("Authorization", "Bearer " + jwt)
                    .header("Content-Type", contentType)
                    .PUT(HttpRequest.BodyPublishers.ofByteArray(fileBytes)) //TODO: Document how this part works! (and then
                    // document the rest of this class and the Kotlin class
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // Check Supabase response
            System.out.println("Status: " + response.statusCode());
            System.out.println("Response: " + response.body());
        }
        catch (IOException | InterruptedException e) {
            System.err.println(e);
        }
    }


}

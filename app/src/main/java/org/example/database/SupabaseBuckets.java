package org.example.database;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

public class SupabaseBuckets {

    private static final HttpClient client = HttpClient.newHttpClient();

    public static String bucketGet(String imageName) {

        String url = SupabaseAuthHelper.getSupabaseURL();

        url += "/storage/v1/object/UserImages/" + imageName;

        return url;
    }

    public static void bucketPost(Path filePath, String imageType, int newReviewId) {

        String url = SupabaseAuthHelper.getSupabaseURL();
        String imageName = "review" + newReviewId + imageType;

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
                    .uri(URI.create(url + "/storage/v1/object/UserImages/" + imageName))
                    .header("Authorization", "Bearer " + jwt)
                    .header("Content-Type", contentType)
                    .PUT(HttpRequest.BodyPublishers.ofByteArray(fileBytes))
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

    public static void correctImageRotation(String reviewImageURL, ImageView reviewCardImage, boolean extended) {
        try {
            InputStream imageStream;
            if (reviewImageURL.equals("defaultReview.jpg")) {
                imageStream = SupabaseBuckets.class.getResourceAsStream("/Images/default.jpg");
            } else {
                imageStream = new URL(SupabaseBuckets.bucketGet(reviewImageURL)).openStream();
            }

            // Read EXIF metadata
            Metadata metadata = ImageMetadataReader.readMetadata(imageStream);
            ExifIFD0Directory directory = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);
            int orientation = 1;
            if (directory != null && directory.containsTag(ExifIFD0Directory.TAG_ORIENTATION)) {
                orientation = directory.getInt(ExifIFD0Directory.TAG_ORIENTATION);
            }

            // Reopen the stream for Image (since metadata reading consumes it)
            if (reviewImageURL.equals("defaultReview.jpg")) {
                imageStream = SupabaseBuckets.class.getResourceAsStream("/Images/default.jpg");
            } else {
                imageStream = new URL(SupabaseBuckets.bucketGet(reviewImageURL)).openStream();
            }
            Image reviewImageObject = new Image(imageStream);
            reviewCardImage.setImage(reviewImageObject);

            // Rotate based on EXIF orientation
            switch (orientation) {
                case 3:
                    reviewCardImage.setRotate(180);
                    reviewCardImage.setFitHeight(400);
                    reviewCardImage.setFitWidth(600);
                    if (extended) {
                        reviewCardImage.setFitHeight(300);
                        reviewCardImage.setFitWidth(450);
                    }
                    break;
                case 6:
                    reviewCardImage.setRotate(90);
                    reviewCardImage.setFitWidth(400);
                    reviewCardImage.setFitHeight(600);
                    if (extended) {
                        reviewCardImage.setFitWidth(300);
                        reviewCardImage.setFitHeight(450);
                    }
                    break;
                case 8:
                    reviewCardImage.setRotate(-90);
                    reviewCardImage.setFitWidth(400);
                    reviewCardImage.setFitHeight(600);
                    if (extended) {
                        reviewCardImage.setFitWidth(300);
                        reviewCardImage.setFitHeight(450);
                    }
                    break;
                default:
                    reviewCardImage.setRotate(0);
                    reviewCardImage.setFitHeight(400);
                    reviewCardImage.setFitWidth(600);
                    if (extended) {
                        reviewCardImage.setFitHeight(300);
                        reviewCardImage.setFitWidth(450);
                    }
            }

        } catch (Exception e) {
            e.printStackTrace();
            reviewCardImage.setImage(new Image("/Images/default.jpg"));
        }
    }


}

package org.example.models;

import org.json.JSONObject;

public class User {
    private String id;
    private String email;
    private String username;
    private String createdAt;
    private String profileImageUrl;
    private String role;

    /**
     * Constructor for User
     * @param userJson a JSON object (returned from a database query) containing User attributes
     */
    public User(JSONObject userJson) {
        this.id = userJson.getString("id");
        this.email = userJson.getString("email");
        this.username = userJson.getString("username");
        this.createdAt = userJson.getString("created_at");
        if (userJson.has("profile_image_url")) {
            this.profileImageUrl = userJson.getString("profile_image_url");
        } else {
            this.profileImageUrl = "";
        }
        this.role = userJson.getString("role");
    }

    /**
     * Getter for id
     * @return this User's id
     */
    public String getId() {
        return id;
    }

    /**
     * Getter for email
     * @return this User's email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Getter for username
     * @return this User's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Getter for created at
     * @return this User's account creation date
     */
    public String getCreatedAt() {
        return createdAt;
    }

    /**
     * Getter for profile image url
     * @return the URL for this User's profile image
     */
    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    /**
     * Getter for users role
     * @return String of what the users role is
     */
    public String getRole() {
        return role;
    }
}

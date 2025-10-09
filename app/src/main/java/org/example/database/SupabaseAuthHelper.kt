package org.example.database

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.runBlocking
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.result.PostgrestResult
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.reactor.mono
import kotlinx.serialization.json.*
import org.example.models.Review
import org.example.models.Sighting
import reactor.core.publisher.Mono
import java.util.*


object SupabaseAuthHelper {

    private const val SUPABASE_URL = "https://tldnjgubwkqsprhsadeu.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRsZG5qZ3Vid2txc3ByaHNhZGV1Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUwNzY0NzYsImV4cCI6MjA3MDY1MjQ3Nn0.d3jjRaT9RLuv14t6PO-tE4KihdLCNKF_JN817_mzO48"

    private val supabase = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_ANON_KEY
    ) {
        install(Auth)
        install(Postgrest)
    }

    /**
     * Attempts to sign up with given credentials
     *
     * @param userEmail the inputted email address
     * @param userPassword the inputted user password
     *
     * @throws IllegalArgumentException If there is an Auth exception (error codes explanations are available on the Supabase
     * docs webpage) or a PostGrestRestException (something has gone wrong during the transaction with the database)
     */
    @JvmStatic
    @Throws (java.lang.IllegalArgumentException::class)
    suspend fun signUp(userEmail: String, userPassword: String) {
        try {
            supabase.auth.signUpWith(Email) {
                this.email = userEmail
                this.password = userPassword
            }
        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException("Something went wrong. Try again later. - SIGN UP")
        }
    }

    /**
     * Allows [signUp] to be called by a Java Class.
     * [setUsername] is also called upon signup
     *
     * @param userEmail the inputted email address
     * @param userPassword the inputted user password
     * @param username the inputted username
     *
     * @throws IllegalArgumentException This exception comes from the [signUp] function itself and is propagated back
     * to the java class calling this method for error handling
     */
    @JvmStatic
    @Throws (java.lang.IllegalArgumentException::class)
    fun javaSignUpCall(userEmail: String, userPassword: String, username: String) {
        runBlocking {
            signUp(userEmail, userPassword)
            setUsername(username)
        }
    }

    /**
     * Attempts to log in up with given credentials
     *
     * @param userEmail the inputted email address
     * @param userPassword the inputted user password
     *
     * @throws IllegalArgumentException If there is an Auth exception (error codes explanations are available on the
     * Supabase docs webpage)
     */
    @JvmStatic
    @Throws (java.lang.IllegalArgumentException::class)
    suspend fun logIn(userEmail: String, userPassword: String) {
        try {
            supabase.auth.signInWith(Email) {
                this.email = userEmail
                this.password = userPassword
            }
        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        }
    }

    /**
     * Sets the current users username to the given username. This will only execute if the user has already signed in and
     * therefore has a current session
     *
     * @param username the given display name
     */
    private suspend fun setUsername(username: String) {
        val user = supabase.auth.currentUserOrNull()
        if (user != null) {
            val userId = user.id
            try {
                supabase.postgrest.rpc(
                    function = "setusername",
                    parameters = buildJsonObject {
                        put("inputid", userId)
                        put("inputusername", username)
                    }
                )
            } catch (e: AuthRestException) {
                throw java.lang.IllegalArgumentException(e.errorDescription)
            } catch (e: PostgrestRestException) {
                throw java.lang.IllegalArgumentException("Something went wrong. Try again later. - SET USERNAME")
            }
        }
    }

    /**
     * Allows [logIn] to be called by a Java Class
     *
     * @param userEmail the inputted email address
     * @param userPassword the inputted user password
     */
    @JvmStatic
    fun javaLogInCall(userEmail: String, userPassword: String) {
        runBlocking {
            logIn(userEmail, userPassword)
        }
    }

    /**
     * Logs out user and removes the active session
     */
    private suspend fun logOut() {
        supabase.auth.signOut()
    }

    /**
     * Allows [logOut] to be called by a Java Class
     */
    @JvmStatic
    fun javaLogOutCall() {
       runBlocking {
            logOut()
       }
    }

    /**
     * Given a database function name (defined in our Supabase project)
     * Call the function with the client and return its result
     *
     * @param functionStr the name of the database function we are calling
     *
     * @return A JSON Array (wrapped as a String) containing the data returned from the table
     */
    @JvmStatic
    suspend fun queryDB(functionStr: String) : String {
        val data: PostgrestResult = supabase.postgrest.rpc(functionStr)
        return data.data
    }

    /**
     * Allows [queryDB] to be called by a Java Class
     *
     * @param functionStr the name of the database function we are calling
     */
    @JvmStatic
    fun javaQueryDB(functionStr: String): String {
        return runBlocking {
            queryDB(functionStr)
        }
    }

    /**
     * Allows [queryDBTopSightings] to be called by a Java Class
     *
     * @param functionStr the name of the database function being called
     * @param trackId an integer id linked to a track
     *
     */
    @JvmStatic
    fun javaQueryDBTopSightings(functionStr: String, trackId: Int): String {
        return runBlocking {
            queryDBTopSightings(functionStr, trackId)
        }
    }

    /**
     * Given a database function name (defined in the Supabase project) and a track id that
     * we are searching for
     * Calls the function with the client and returns its result
     *
     * @param functionStr the name of the database function being called
     * @param trackId an integer id linked to a track
     *
     * @return A JSON Array (wrapped as a String) containing the number sightings per species for a given track in desc
     *         order
     */
    @JvmStatic
    suspend fun queryDBTopSightings(functionStr: String, trackId: Int): String {
        try {
            val result = supabase.postgrest.rpc(
                function = functionStr,
                parameters = buildJsonObject {
                    put("trackid", trackId)
                })
            return result.data
        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Given a database function name (defined in our Supabase project) and a search term
     * Calls the function with the client and return its result
     *
     * @param functionStr the name of the database function we are calling. This takes two values and depends on if
     *        we are searching by track name or by species
     * @param searchTerm The search input
     * @param selectedFilters The filters which the user has selected from the all tracks page
     *
     * @return A JSON Array (wrapped as a String) containing the tracks which match the given searchTerm and selectedFilters
     */
    @JvmStatic
    suspend fun searchTracks(functionStr: String, searchTerm: String, selectedFilters: List<String>) : String {
        val jsonParams = mapToJson(searchTerm, selectedFilters)
        val data: PostgrestResult = supabase.postgrest.rpc(functionStr, jsonParams)
        return data.data
    }

    /**
     * Allows[searchTracks] to be called by a Java Class
     *
     * @param searchTerm The search input
     * @param functionStr the name of the database function we are calling
     */
    @JvmStatic
    fun javaSearchTracks(functionStr: String, searchTerm: String, selectedFilters: List<String>): String {
        return runBlocking {
            searchTracks(functionStr, searchTerm, selectedFilters)
        }
    }

    /**
     * Allows the function [queryDBTrackID] to be called from Java
     *
     * @param functionStr the function name which we are calling
     * @param trackId the track ID which links to the track we are querying about
     */
    @JvmStatic
    fun javaQueryDBTrackID(functionStr: String, trackId: Int): String {
        return runBlocking {
            queryDBTrackID(functionStr, trackId)
        }
    }

    /**
     * Given a database function string name (as defined in the Supabase project) and an Integer track ID (for the
     * track we are requesting information about)
     *
     * @param functionStr the function name which we are calling
     * @param trackId the track ID which links to the track we are querying about
     *
     * @return A JSON Array (wrapped as a String) containing the track with the selected id
     */
    @JvmStatic
    suspend fun queryDBTrackID(functionStr: String, trackId: Int) : String {
        val result = supabase.postgrest.rpc(
            function = functionStr,
            parameters = buildJsonObject {
                put("track_id", trackId)
            }
        )
        return result.data
    }

    /**
     * Converts a String map to a JSonObject
     * Only entries with String are included (as the user input only supplies String data)
     *
     * @param searchTerm String that the user is searching for
     * @param selectedFilters a list of string names of the user selected filers
     * @return the JSON object containing String entries
     */
    private fun mapToJson(searchTerm: String, selectedFilters: List<String>): JsonObject {
        val filters = buildJsonArray {
            selectedFilters.forEach {
                add(it)
            }
        }
        return buildJsonObject {
            put("search_term", searchTerm)
            put("filters", filters)
        }
    }

    /**
     * Returns the JWT access token, if the user has a current active session
     *
     * Can be called directly from Java.
     *
     * @return A string containing the JWT token which the user can use to upload an image to the bucket
     */
    @JvmStatic
    fun getJwtToken(): String? = runBlocking {
        // Check for existing session
        val session = supabase.auth.currentSessionOrNull()

        return@runBlocking session?.accessToken
    }

    /**
     * Gets the current logged in User (if there is one)
     *
     * @return The User's information (id, email, username, date the profile was created, profile pic imageUrl and role/access level)
     */
    suspend fun getCurrentUser() : String {
        val session = supabase.auth.currentSessionOrNull()
        if (session != null) {
            try {
                val userId = session.user?.id
                val result = supabase.postgrest.rpc(
                    function = "new_select_user_with_id",
                    parameters = buildJsonObject {
                        put("user_id", userId)
                    }
                )
                return result.data

            } catch (e: AuthRestException) {
                throw java.lang.IllegalArgumentException(e.errorDescription)
            } catch (e: PostgrestRestException) {
                throw java.lang.IllegalArgumentException("Something went wrong. Try again later.")
            }
        }
        return "None" // if some other error occurred or no current user
    }

    /**
     * Allows [getCurrentUser] to be called by a Java Class
     */
    @JvmStatic
    fun javaGetCurrentUser() : String {
        return runBlocking {
            getCurrentUser()
        }
    }

    /**
     * Given a Username, check if the username is taken.
     *
     * @param username the given username
     *
     * @return A boolean (wrapped as a String) which is True if there already exists a user with that userName
     */
    private suspend fun isUsernameTaken(username: String): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "is_username_taken",
                parameters = buildJsonObject {
                    put("inputusername", username)
                }
            )
            return result.data

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException("Something went wrong. Try again later. - USERNAME AVAILABILITY")
        }
    }

    /**
     * Allows [isUsernameTaken] to be called by a Java Class
     *
     * @param username the given username
     */
    @JvmStatic
    fun javaIsUsernameTaken(username: String) : String {
        return runBlocking {
            isUsernameTaken(username)
        }
    }

    /**
     * Allows [getUserReviews] to be called by a Java Class
     *
     * @param userId the given user id
     */
    @JvmStatic
    fun javaGetUserReviews(userId: String): String {
        return runBlocking {
            getUserReviews(userId)
        }
    }

    /**
     * Receives the current logged in users id
     *
     * @param userId the given user id
     *
     * @return A JSON Array (wrapped as a String) containing all the reviews a given user has made
     */
    @JvmStatic
    suspend fun getUserReviews(userId: String): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "test_get_user_reviews",
                parameters = buildJsonObject {
                    put("user_id", userId)
                }
            )
            return result.data

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException("Something went wrong. Try again later.")
        }
    }

    /**
     * Allows [getReviewLikes] to be called by a Java Class
     *
     * @param reviewId the given review id
     */
    @JvmStatic
    fun javaGetReviewLikes(reviewId: Int): Int {
        return runBlocking {
            getReviewLikes(reviewId)
        }
    }

    /**
     * This method fetches the number of likes a given review has (specified by the reviewId)
     *
     * @param reviewId the given review id
     *
     * @return An integer containing the number of likes the review has.
     */
    @JvmStatic
    suspend fun getReviewLikes(reviewId: Int) : Int {
        try {
            val result = supabase.postgrest.rpc(
                function = "get_review_num_likes",
                parameters = buildJsonObject {
                    put("review_id", reviewId)
                }
            )
            return result.data.toInt()

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException("Something went wrong. Try again later.")
        }
    }

    /**
     * Inserts new sightings into the database. Iterating through a list of sightings that were made in a single review
     *
     * @param sightings - The list of sightings made in the review, as Integers such that each integer contains the species id
     *                    of the species that was sighted
     * @param reviewId - The id of the review that was just inserted into the database. This id was returned by the
     *                   insertReviewDB function and is important for linking the sightings to a specific review
     ***/
    private suspend fun insertSigthingDB(sightings: Array<Int>, reviewId: Int) {
        try {
            for (s in sightings) {
                supabase.postgrest.rpc(
                    function = "add_sighting",
                    parameters = buildJsonObject {
                        put("review", reviewId)
                        put("species", s)
                    }
                )
            }
            println("Sightings successfully inserted")
        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [insertSigthingDB] to be called by a Java class
     *
     * @param sightings - A list of the sightings to be uploaded
     * @param reviewId - The id of the review which these sightings were made/reported
     **/
    @JvmStatic
    fun javainsertSightingDB(sightings: Array<Int>, reviewId: Int) {
        return runBlocking {
            insertSigthingDB(sightings, reviewId)
        }
    }

    /**
     * This function inserts a new review into the database given that the user is currently signed in. There are also a
     * couple of different flows depending on if the user is uploading a custom image or using the default review image.
     * This decision affects the name of the database function which is being called and also the param for the inputImage
     * which will the filetype for custom images (i.e. .jpg or .png) to allow for automatic naming when uploading to the
     * buckets or it will just be 'defaultReview.jpg' if the default image is being used to avoid the default image being
     * uploaded to the buckets multiple times
     *
     * @param inputData - The review that is being uploaded to the DB. Encapsulated in a model class to minimise number
     *                    of parameters
     * @param imageType - The type of image being uploaded (.png, .jpg, .jpeg or .webp)
     * @param trackId - The id of the track which the review is being made on
     *
     * @return A string which contains the id of this review. This is needed for the bucket image naming process. If
     * for any reason the review was not inserted successfully into Supabase, null is returned
     **/
    private suspend fun insertReviewDB(inputData: Review, imageType:String, trackId: Int): String {
        val user = supabase.auth.currentUserOrNull()
        if (user != null) {
            val userId = user.id
            try {
                println("Image uploading to DB:" + inputData.imageURL)
                var inputImage: String = imageType
                var functionName = "add_review_new"
                if (inputData.imageURL == "defaultReview.jpg") {
                    inputImage = inputData.imageURL
                    functionName = "add_review_default"
                }
                val data = supabase.postgrest.rpc(
                    function = functionName,
                    parameters = buildJsonObject {
                        put("stars", inputData.stars)
                        put("duration", inputData.duration)
                        put("image", inputImage)
                        put("comment", inputData.text)
                        put("track", trackId)
                        put("curr_user", userId)
                    }
                )
                println("Review successfully inserted")
                return data.data
            } catch (e: AuthRestException) {
                throw java.lang.IllegalArgumentException(e.errorDescription)
            } catch (e: PostgrestRestException) {
                throw java.lang.IllegalArgumentException(e.message)
            }
        } else {
            return "null"
        }
    }

    /**
     * Allows [insertReviewDB] to be called in Java classes
     *
     * @param inputData - The review object containing the details just entered by the user
     * @param imageType - A string containing the file extension of the image being uploaded
     * @param trackId - The ID of the track which the review is being made on
     *
     * @return A string which contains the reviewId of the newly inserted track
     **/
    @JvmStatic
    fun javainsertReviewDB(inputData: Review, imageType:String, trackId: Int): String {
        return runBlocking {
            insertReviewDB(inputData, imageType, trackId)
        }
    }

    /**
     * A method used for the bucketPost() method in the SupabaseBuckets class which is used to direct the image being
     * uploaded to the correct Supabase account.
     *
     * @return - A String which holds the supabase URL
     **/
    @JvmStatic
    fun getSupabaseURL(): String {
        return SUPABASE_URL
    }

    /**
     * Allows [getTrackReviews] to be called by a Java Class
     *
     * @param trackId the given track id
     */
    @JvmStatic
    fun javaGetTrackReviews(trackId: Int, userId: String): String {
        return runBlocking {
            getTrackReviews(trackId, userId)
        }
    }

    /**
     * Calls get_track_reviews database function to get all the reviews for a track
     *
     * @param trackId the given track id
     * @param userId the given user id
     *
     * @return A JSON Array (wrapped as a String) containing all the reviews on a given track
     */
    @JvmStatic
    suspend fun getTrackReviews(trackId: Int, userId: String): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "test_get_track_reviews",
                parameters = buildJsonObject {
                    put("track_id", trackId)
                    put("user_id", userId)
                }
            )
            return result.data

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }


    /**
     * Allows [likeReview] to be called by a Java Class
     *
     * @param reviewId the given review id
     * @param userId the given user id
     */
    @JvmStatic
    fun javaLikeReview(reviewId: Int, userId: String) {
        return runBlocking {
            likeReview(reviewId, userId)
        }
    }

    /**
     * Calls like_review database function to like a review
     *
     * @param reviewId the given review id
     * @param userId the given user id
     */
    @JvmStatic
    suspend fun likeReview(reviewId: Int, userId: String) {
        try {
            supabase.postgrest.rpc(
                function = "like_review",
                parameters = buildJsonObject {
                    put("review_id", reviewId)
                    put("user_id", userId)
                }
            )

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [unlikeReview] to be called by a Java Class
     *
     * @param reviewId the given review id
     * @param userId the given user id
     */
    @JvmStatic
    fun javaUnlikeReview(reviewId: Int, userId: String) {
        return runBlocking {
            unlikeReview(reviewId, userId)
        }
    }

    /**
     * Calls unlike_review database function to unlike a review
     *
     * @param reviewId the given review id
     * @param userId the given user id
     */
    @JvmStatic
    suspend fun unlikeReview(reviewId: Int, userId: String) {
        try {
            supabase.postgrest.rpc(
                function = "unlike_review",
                parameters = buildJsonObject {
                    put("review_id", reviewId)
                    put("user_id", userId)
                }
            )

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [flagReview] to be called by a Java Class
     *
     * @param reviewId the given review id
     * @param userId the given user id
     */
    @JvmStatic
    fun javaFlagReview(reviewId: Int, userId: String) {
        return runBlocking {
            flagReview(reviewId, userId)
        }
    }

    /**
     * Calls the database function flag_review to flag a review
     *
     * @param reviewId the given review id
     * @param userId the given user id
     */
    @JvmStatic
    suspend fun flagReview(reviewId: Int, userId: String) {
        try {
            supabase.postgrest.rpc(
                function = "flag_review",
                parameters = buildJsonObject {
                    put("review_id", reviewId)
                    put("user_id", userId)
                }
            )

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [unflagReview] to be called by a Java Class
     *
     * @param reviewId the given review id
     * @param userId the given user id
     */
    @JvmStatic
    fun javaUnflagReview(reviewId: Int, userId: String) {
        return runBlocking {
            unflagReview(reviewId, userId)
        }
    }

    /**
     * Calls the database function unflag_review to unflag a review
     *
     * @param reviewId the given review id
     * @param userId the given user id
     */
    @JvmStatic
    suspend fun unflagReview(reviewId: Int, userId: String) {
        try {
            supabase.postgrest.rpc(
                function = "unflag_review",
                parameters = buildJsonObject {
                    put("review_id", reviewId)
                    put("user_id", userId)
                }
            )

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [getReviewSightings] to be called by a Java Class
     *
     * @param reviewId the given review id
     */
    @JvmStatic
    fun javaGetReviewSightings(reviewId: Int): String {
        return runBlocking {
            getReviewSightings(reviewId)
        }
    }

    /**
     * Calls the database function get_review_sightings to get sightings for the relevant review
     *
     * @param reviewId the given review id
     *
     * @return A JSON Array (wrapped as a String) containing the vernacular and te-reo names of each species sighted in that review
     */
    @JvmStatic
    suspend fun getReviewSightings(reviewId: Int): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "get_review_sightings",
                parameters = buildJsonObject {
                    put("review_id", reviewId)
                }
            )
            return result.data

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [getFeaturedReviews] to be called by a Java Class
     *
     * @param userId the given user id
     */
    @JvmStatic
    fun javaGetFeaturedReviews(userId: String): String {
        return runBlocking {
            getFeaturedReviews(userId)
        }
    }

    /**
     * Calls the database function get_review_sightings to get sightings for the relevant review
     *
     * @param userId the given user id
     *
     * @return A JSON Array (wrapped as a String) containing the top 5 most liked reviews made in the last week
     */
    @JvmStatic
    suspend fun getFeaturedReviews(userId: String): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "user_get_featured_reviews",
                parameters = buildJsonObject {
                    put("user_id", userId)
                }
            )
            return result.data

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [deleteAllFlagsForReview] to be called by a Java Class
     *
     * @param reviewId the given review id
     */
    @JvmStatic
    fun javaDeleteAllFlagsForReview(reviewId: Int) {
        runBlocking {
            deleteAllFlagsForReview(reviewId)
        }
    }

    /**
     * Calls the database function delete_all_flags_for_review to delete all flags for the relevant review
     *
     * @param reviewId the given review id
     */
    @JvmStatic
    suspend fun deleteAllFlagsForReview(reviewId: Int) {
        try {
            supabase.postgrest.rpc(
                function = "delete_all_flags_for_review",
                parameters = buildJsonObject {
                    put("review_id", reviewId)
                }
            )

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [deleteAllFlagsForReview] to be called by a Java Class
     *
     * @param reviewId the given review id
     */
    @JvmStatic
    fun javaDeleteReview(reviewId: Int) {
        runBlocking {
            deleteReview(reviewId)
        }
    }

    /**
     * Calls the database function delete_review to delete the relevant review
     *
     * @param reviewId the given review id
     */
    @JvmStatic
    suspend fun deleteReview(reviewId: Int) {
        try {
            supabase.postgrest.rpc(
                function = "delete_review",
                parameters = buildJsonObject {
                    put("review_id", reviewId)
                }
            )

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Calls the database function get_most_liked_review_image
     * to get the image for the most liked review for a given track
     *
     * @param trackId the given track id
     */
    @JvmStatic
    suspend fun getMostLikedReviewImage(trackId: Int): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "get_most_liked_review_image",
                parameters = buildJsonObject {
                    put("trackid", trackId)
                }
            )
            return result.data
        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [getMostLikedReviewImage] to be called by a Java Class
     *
     * @param trackId the given track id
     */
    @JvmStatic
    fun javaGetMostLikedReviewImage(trackId: Int): String {
        return runBlocking {
            getMostLikedReviewImage(trackId)
        }
    }


    /**
     * Allows [getAverageTrackDuration] to be called by a Java Class
     *
     * @param trackid the given track id
     */
    @JvmStatic
    fun javaGetAverageTrackDuration(trackid: Int): String {
        return runBlocking {
            getAverageTrackDuration(trackid)
        }
    }

    /**
     * Gets the average track duration for a given track based on the reviews for that track
     *
     * @param trackid the given track id
     *
     * @return the average track duration from reviews.
     */
    @JvmStatic
    suspend fun getAverageTrackDuration(trackid: Int) : String {
        try {
            val result = supabase.postgrest.rpc(
                function = "get_average_track_duration",
                parameters = buildJsonObject {
                    put("trackid", trackid)
                }
            )
            return result.data

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException("Something went wrong. Try again later.")
        }
    }

    /**
     * Allows [getAverageTrackRating] to be called by a Java Class
     *
     * @param trackid the given track id
     */
    @JvmStatic
    fun javaGetAverageTrackRating(trackid: Int): String {
        return runBlocking {
            getAverageTrackRating(trackid)
        }
    }

    /**
     * Gets the average track rating for a given track based on the reviews for that track
     *
     * @param trackid the given track id
     *
     * @return the average track rating from reviews.
     */
    @JvmStatic
    suspend fun getAverageTrackRating(trackid: Int) : String {
        try {
            val result = supabase.postgrest.rpc(
                function = "get_average_track_rating",
                parameters = buildJsonObject {
                    put("trackid", trackid)
                }
            )
            return result.data

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException("Something went wrong. Try again later.")
        }
    }


    /**
     * Inserts a new species into the species table based off the users input
     * @param newSpecies The species which is being inserted. This is of type Sighting because it includes both the
     *                   scientific and vernacular names in a single object
     **/
    @JvmStatic
    suspend fun insertNewSpecies(newSpecies: Sighting) {
        try {
            supabase.postgrest.rpc(
                function = "add_new_species",
                parameters = buildJsonObject {
                    put("scientificname", newSpecies.scientificName)
                    put("vernacularname", newSpecies.vernacularName)
                }
            )

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }

    /**
     * Allows [insertNewSpecies] to be called from Java classes
     *
     * @param newSpecies The species which is being inserted into the species table
     **/
    @JvmStatic
    fun javaInsertNewSpecies(newSpecies: Sighting) {
        return runBlocking {
            insertNewSpecies(newSpecies)
        }
    }


    /**
     * Allows [SpeciesIsNew] to be called from Java classes
     *
     * @param newSpecies The species which is being inserted into the species table
     **/
    @JvmStatic
    fun javaSpeciesIsNew(newSpecies: String): String{
        return runBlocking {
            speciesIsNew(newSpecies)
        }
    }


    /**
     * Given a species scientific name, check if it is already in the species table.
     *
     * @param checkingSpecies the given species (scientific name given) which we are checking if it exists
     *
     * @return A boolean which is True if the speciesIsNew
     */
    private suspend fun speciesIsNew(checkingSpecies: String): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "species_is_new",
                parameters = buildJsonObject {
                    put("checkingspecies", checkingSpecies)
                }
            )
            return result.data

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException("Something went wrong. Try again later.")
        }
    }
}



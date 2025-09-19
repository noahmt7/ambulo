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
import kotlinx.coroutines.reactor.mono
import kotlinx.serialization.json.*
import org.example.models.Review
import org.json.JSONObject
import reactor.core.publisher.Mono
import java.util.*

// TODO: Rename to SupabaseClientHelper?
object SupabaseAuthHelper {

    private val SUPABASE_URL = "https://tldnjgubwkqsprhsadeu.supabase.co"
    private val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRsZG5qZ3Vid2txc3ByaHNhZGV1Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUwNzY0NzYsImV4cCI6MjA3MDY1MjQ3Nn0.d3jjRaT9RLuv14t6PO-tE4KihdLCNKF_JN817_mzO48"

    private val userEmail: String = ""
    private val userPassword: String = ""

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
     */
    @JvmStatic
    @Throws (java.lang.IllegalArgumentException::class)
    suspend fun signUp(userEmail: String, userPassword: String) {
        // TODO: Error checking and exception handling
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
     * Allows [signUp] to be called by a Java Class
     * [setUsername] is also called upon signup
     *
     * @param userEmail the inputted email address
     * @param userPassword the inputted user password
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
     * Sets the current users username to the given username
     *
     * @param username the given display name
     */
    private suspend fun setUsername(username: String) {
        val user = supabase.auth.currentUserOrNull();
        if (user != null) {
            val userId = user.id;
            try {
                val data = supabase.postgrest.rpc(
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
    suspend fun logOut() {
        supabase.auth.signOut();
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
     * Given a database function name (defined in our Supabase project) and a track name we are searching for
     * Calls the function with the client and return its result
     *
     * @param params the string we are searching for in the database
     * @param functionStr the name of the database function we are calling
     */
    @JvmStatic
    suspend fun queryDBTrackName(functionStr: String, name: String, selectedFilters: List<String>) : Any {
        val jsonParams = mapToJson(name, selectedFilters);
        val data: PostgrestResult = supabase.postgrest.rpc(functionStr, jsonParams)
        return data.data
    }

    /**
     * Allows[queryDBTrackName] to be called by a Java Class
     *
     * @param params the track name the user is searching for
     * @param functionStr the name of the database function we are calling
     */
    @JvmStatic
    fun javaQueryDBTrackName(functionStr: String, params: String, selectedFilters: List<String>): Mono<Any?> {
        return mono {
            val data = queryDBTrackName(functionStr, params, selectedFilters)
            return@mono data
        }
    }

    /**
     * Converts a String map to a JSonObject
     * Only entries with String are included (as the user input only supplies String data)
     *
     * @param params the map of strings being turned into a JsonObject
     * @return the JSON object containing String entries
     */
    fun mapToJson(name: String, selectedFilters: List<String>): JsonObject {
        val filters = buildJsonArray {
            selectedFilters.forEach {
                add(it)
            }
        }
        return buildJsonObject {
            name.forEach {
                put("search_term", name)
                put("filters", filters)
            }
        }
    }

    /**
     * Logs in with the shared account if not already logged in,
     * then returns the JWT access token.
     *
     * Can be called directly from Java.
     */
    @JvmStatic
    fun getJwtToken(): String? = runBlocking {
        // Check for existing session

        var session = supabase.auth.currentSessionOrNull()

        return@runBlocking session?.accessToken
    }

    /**
     * Gets the current logged in User (if there is one)
     *
     * @return the User's information.
     */
    suspend fun getCurrentUser() : Any {
        val session = supabase.auth.currentSessionOrNull()
        if (session != null) {
            try {
                val userId = session.user?.id;
                val result = supabase.postgrest.rpc(
                    function = "select_user_with_id",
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
        return -1 // if some other error occurred or no current user
    }

    /**
     * Allows [getCurrentUser] to be called by a Java Class
     */
    @JvmStatic
    fun javaGetCurrentUser() : Any {
        return runBlocking {
            getCurrentUser()
        }
    }

    /**
     * Given a Username, check if the username is taken.
     *
     * @param username the given username
     */
    suspend fun isUsernameTaken(username: String): Any {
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
    fun javaIsUsernameTaken(username: String) : Any {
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
     * @return the User's reviews they have created.
     */
    @JvmStatic
    suspend fun getUserReviews(userId: String): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "get_user_reviews",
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
     * Receives a review id
     *
     * @param reviewId the given review id
     *
     * @return the number of likes the review has.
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


    suspend fun insertSigthingDB(sightings: Array<Int>, reviewId: Int) {
        try {
            for (s in sightings) {
                val data = supabase.postgrest.rpc(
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

    @JvmStatic
    fun javainsertSightingDB(sightings: Array<Int>, reviewId: Int) {
        return runBlocking {
            insertSigthingDB(sightings, reviewId)
        }
    }


    suspend fun insertReviewDB(inputData: Review, imageType:String, trackId: Int): String {
        val user = supabase.auth.currentUserOrNull();
        if (user != null) {
            val userId = user.id;
            try {
                println(inputData.imageURL)
                val data = supabase.postgrest.rpc(
                    function = "add_review_new",
                    parameters = buildJsonObject {
                        put("stars", inputData.stars)
                        put("duration", inputData.duration)
                        put("image", imageType)
                        put("comment", inputData.text)
                        put("track", trackId)
                        put("curr_user", userId)
                    }
                )
                println("Review successfully inserted")
                return data.data;
            } catch (e: AuthRestException) {
                throw java.lang.IllegalArgumentException(e.errorDescription)
            } catch (e: PostgrestRestException) {
                throw java.lang.IllegalArgumentException(e.message)
            }
        } else {
            return "null";
        }
    }

    @JvmStatic
    fun javainsertReviewDB(inputData: Review, imageType:String, trackId: Int): String {
        return runBlocking {
           insertReviewDB(inputData, imageType, trackId);
        }
    }

    @JvmStatic
    public fun getSupabaseURL(): String {
        return SUPABASE_URL;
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
     * @return the tracks reviews
     */
    @JvmStatic
    suspend fun getTrackReviews(trackId: Int, userId: String): String {
        try {
            val result = supabase.postgrest.rpc(
                function = "get_track_reviews",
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
            return result.data;

        } catch (e: AuthRestException) {
            throw java.lang.IllegalArgumentException(e.errorDescription)
        } catch (e: PostgrestRestException) {
            throw java.lang.IllegalArgumentException(e.message)
        }
    }
}



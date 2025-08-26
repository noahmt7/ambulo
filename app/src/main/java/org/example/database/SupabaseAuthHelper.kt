package org.example.database

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.runBlocking
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.result.PostgrestResult
import kotlinx.coroutines.reactor.mono
import reactor.core.publisher.Mono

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
    suspend fun signUp(userEmail: String, userPassword: String): Unit {
        // TODO: Error checking and exception handling
        supabase.auth.signUpWith(Email) {
            this.email = userEmail
            this.password = userPassword
        }
    }

    /**
     * Allows [signUp] to be called by a Java Class
     *
     * @param userEmail the inputted email address
     * @param userPassword the inputted user password
     */
    @JvmStatic
    fun javaSignUpCall(userEmail: String, userPassword: String): Mono<Unit> {
        // TODO: Research what Mono is more comprehensively
        return mono {
            signUp(userEmail, userPassword)
        }
    }

    /**
     * Attempts to log in up with given credentials
     *
     * @param userEmail the inputted email address
     * @param userPassword the inputted user password
     */
    @JvmStatic
    suspend fun logIn(userEmail: String, userPassword: String): Unit {
        // TODO: Error checking and exception handling
        supabase.auth.signInWith(Email) {
            this.email = userEmail
            this.password = userPassword
        }
    }

    /**
     * Allows [logIn] to be called by a Java Class
     *
     * @param userEmail the inputted email address
     * @param userPassword the inputted user password
     */
    @JvmStatic
    fun javaLogInCall(userEmail: String, userPassword: String): Mono<Unit> {
        // TODO: Research what Mono is more comprehensively
        return mono {
            signUp(userEmail, userPassword)
        }
    }

    /**
     * Logs out user and removes the active session
     */
    suspend fun logOut(): Unit {
        supabase.auth.signOut();
    }

    /**
     * Allows [logOut] to be called by a Java Class
     */
    @JvmStatic
    fun javaLogOutCall(): Mono<Unit> {
        return mono {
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
    suspend fun queryDB(functionStr: String) : Any {
        val data: PostgrestResult = supabase.postgrest.rpc(functionStr)
        return data.data
    }

    /**
     * Allows [queryDB] to be called by a Java Class
     *
     * @param functionStr the name of the database function we are calling
     */
    @JvmStatic
    fun javaQueryDB(functionStr: String): Mono<Any> {
        return mono {
            val data = queryDB(functionStr)
            return@mono data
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

        /*if (session == null) {
            // Login with Email/Password provider
            supabase.auth.signInWith(Email) {
                this.email = userEmail
                this.password = userPassword
            }

            // Refresh session after login
            session = supabase.auth.currentSessionOrNull()
        }*/

        return@runBlocking session?.accessToken
    }
}

package org.example.services;
import org.example.SystemManager;
import org.example.database.SupabaseAuthHelper;
import org.example.models.User;
import org.json.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class LoginServiceTest {
    private static LoginService loginService;
    private static User testUser;

    @BeforeAll
    public static void setUp() {

        loginService = new LoginService();
        JSONObject userJson = new JSONObject();
        userJson.put("id", "testId");
        userJson.put("email", "testuser@test.com");
        userJson.put("username", "testUser");
        userJson.put("created_at", "2025-10-09T22:00:00Z");
        userJson.put("role", "user");

        testUser =  new User(userJson);
    }

    @Test
    public void testExceptionThrownWhenBlankEmail() {
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> loginService.validateCredentials("", "test"));
        Assertions.assertEquals("Please fill in all fields.", e.getMessage());
    }

    @Test
    public void testExceptionThrownWhenBlankPassword() {
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> loginService.validateCredentials("test", ""));
        Assertions.assertEquals("Please fill in all fields.", e.getMessage());
    }


    @Test
    public void testStoreCurrentUser() {
        SystemManager mockedSystemManager = mock(SystemManager.class);
        LoginService testLoginService = new LoginService(mockedSystemManager);

        String testUserJson = "[{\"id\":testId,\"email\":\"testuser@test.com\",\"username\":\"testUser\",\"created_at\":\"2025-10-09T22:00:00Z\",\"role\":\"user\"}]";

        try (MockedStatic<SupabaseAuthHelper> mockSupabaseAuthHelper = Mockito.mockStatic(SupabaseAuthHelper.class)){
            mockSupabaseAuthHelper.when(SupabaseAuthHelper::javaGetCurrentUser)
                    .thenReturn(testUserJson);

            testLoginService.storeCurrentUser();
            mockSupabaseAuthHelper.verify(SupabaseAuthHelper::javaGetCurrentUser, Mockito.times(1));
        }


    }


    @Test
    public void testMock() {

        // Attach MockedStatic to the Kotlin object class
        try (MockedStatic<SupabaseAuthHelper> mock = Mockito.mockStatic(SupabaseAuthHelper.class)) {

            // for methods that return void
            mock.when(() -> SupabaseAuthHelper.javaLogInCall("test@email.com", "1234"))
                    .thenAnswer(invocation -> {
                        System.out.println("Mocked login called!");
                        return null; // javaLogInCall returns void / Kotlin Unit
                    });

            // Call the method - will hit the mock, not the real network call
            SupabaseAuthHelper.javaLogInCall("test@email.com", "1234");
        }

        // for methods that return something
        MockedStatic<SupabaseAuthHelper> mock = Mockito.mockStatic(SupabaseAuthHelper.class);
        mock.when(SupabaseAuthHelper::javaGetCurrentUser).thenReturn("test user");

        System.out.println(SupabaseAuthHelper.javaGetCurrentUser());

    }
}

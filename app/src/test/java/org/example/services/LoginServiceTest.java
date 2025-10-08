package org.example.services;
import org.example.database.SupabaseAuthHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.mockito.Mockito.when;

public class LoginServiceTest {
    private static LoginService loginService;

    @BeforeAll
    public static void setUp() {
        loginService = new LoginService();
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

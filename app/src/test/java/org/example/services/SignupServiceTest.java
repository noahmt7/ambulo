package org.example.services;

import org.example.SystemManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class SignupServiceTest {
    private static SignupService signupService;

    @BeforeAll
    public static void setUp() {
        signupService = new SignupService(new SystemManager());
    }

    @Test
    public void testExceptionThrownWhenBlankUsername() {
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> signupService.validateCredentials("", "test", "test"));
        Assertions.assertEquals("Please fill in all fields.", e.getMessage());
    }

    @Test
    public void testExceptionThrownWhenBlankEmail() {
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> signupService.validateCredentials("test", "test", ""));
        Assertions.assertEquals("Please fill in all fields.", e.getMessage());
    }

    @Test
    public void testExceptionThrownWhenBlankPassword() {
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> signupService.validateCredentials("test", "", "test"));
        Assertions.assertEquals("Please fill in all fields.", e.getMessage());
    }

    @Test
    public void testExceptionThrownWhenInvalidUsernameLength() {
        // username too short
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> signupService.validateCredentials("te", "test", "test"));
        Assertions.assertEquals("Username must be between 3 and 15 characters.", e.getMessage());

        // username too long
        Exception d = Assertions.assertThrows(IllegalArgumentException.class, () -> signupService.validateCredentials("teeeeeeeeeeeeest", "test", "test"));
        Assertions.assertEquals("Username must be between 3 and 15 characters.", d.getMessage());

    }

    @Test
    public void testExceptionThrownWhenInvalidUsernameCharacters() {
        // username contains non-alphanumeric characters
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> signupService.validateCredentials("test!!@@$$", "test", "test"));
        Assertions.assertEquals("Username must contain alphanumeric characters.", e.getMessage());

    }
}

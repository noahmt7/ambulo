package org.example.services;
import org.example.SystemManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class LoginServiceTest {
    private static LoginService loginService;

    @BeforeAll
    public static void setUp() {
        loginService = new LoginService(new SystemManager());
    }

    @Test
    public void testExceptionThrownWhenBlankEmail() {
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> {loginService.validateCredentials("", "test");});
        Assertions.assertEquals("Please fill in all fields.", e.getMessage());
    }

    @Test
    public void testExceptionThrownWhenBlankPassword() {
        Exception e = Assertions.assertThrows(IllegalArgumentException.class, () -> {loginService.validateCredentials("test", "");});
        Assertions.assertEquals("Please fill in all fields.", e.getMessage());
    }
}

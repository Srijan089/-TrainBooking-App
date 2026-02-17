package com.irctc.trainbooking.services;

import com.irctc.trainbooking.entities.Users;
import com.irctc.trainbooking.util.UserServiceUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

class UserBookingServiceTest {

    @Test
    void testLoginUserSuccess() throws IOException {
        String hash = UserServiceUtil.hashPassword("12345");
        System.out.println("HASH_OF_12345: " + hash);
        // "Srijan Srivastava" with password "12345" exists in User.json
        Users userToLogin = new Users("Srijan Srivastava", "12345",
                UserServiceUtil.hashPassword("12345"), new ArrayList<>(), UUID.randomUUID().toString());

        UserBookingService service = new UserBookingService(userToLogin);
        boolean result = service.loginUser();

        Assertions.assertTrue(result, "Login should succeed for valid credentials");
    }

    @Test
    void testLoginUserFailure() throws IOException {
        Users userToLogin = new Users("Srijan Srivastava", "wrongpassword",
                UserServiceUtil.hashPassword("wrongpassword"), new ArrayList<>(), UUID.randomUUID().toString());

        UserBookingService service = new UserBookingService(userToLogin);
        boolean result = service.loginUser();

        Assertions.assertFalse(result, "Login should fail for invalid credentials");
    }
}

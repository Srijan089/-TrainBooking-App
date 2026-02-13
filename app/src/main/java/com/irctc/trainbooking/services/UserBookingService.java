package com.irctc.trainbooking.services;

import com.irctc.trainbooking.entities.Users;

import java.io.File;


public class UserBookingService {
    private Users user;

    private static final String USER_PATH="../LocalDB/user.json";

    public UserBookingService(Users user1) {

        this.user = user1;
        File users=new File(USER_PATH);
    }
}

package com.irctc.trainbooking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irctc.trainbooking.entities.Users;

import java.io.File;
import java.io.IOException;
import java.util.List;


public class UserBookingService {
    private Users user;
    private List<Users> usersList;
    private ObjectMapper mapper=new ObjectMapper();
    private static final String USER_PATH="../LocalDB/user.json";

    public UserBookingService(Users user1) throws IOException {

        this.user = user1;
        File users=new File(USER_PATH);
        usersList= mapper.readValue(users, new TypeReference<List<Users>>(){});
    }
}

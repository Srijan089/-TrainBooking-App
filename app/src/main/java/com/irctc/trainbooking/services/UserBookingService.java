package com.irctc.trainbooking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irctc.trainbooking.entities.Users;
import com.irctc.trainbooking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;


public class UserBookingService {
    private Users user;
    private List<Users> usersList;
    private ObjectMapper mapper=new ObjectMapper();
    private static final String USER_PATH="app/src/main/java/ticket/booking/localDb/users.json";

    public UserBookingService(Users user1) throws IOException {

        this.user = user1;
        usersList= loadUsers();
    }

    public UserBookingService() throws IOException {
      usersList= loadUsers();
    }

    public List<Users> loadUsers() throws IOException{
        File users=new File(USER_PATH);
        return mapper.readValue(users, new TypeReference<List<Users>>(){});
    }

    public Boolean loginUser(){
        Optional<Users> foundUser= usersList.stream().filter(user1->{
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),user1.getHashedPassword());
        }).findFirst();
        return foundUser.isPresent();
    }

    public Boolean signUp(Users user1){
        try{
            usersList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
    }
        catch(IOException ex){
        return Boolean.FALSE;}
    }

    private void saveUserListToFile() throws IOException {
        File usersFile = new File(USER_PATH);
        mapper.writeValue(usersFile, usersList);
    }

//serialization is done here ||

    public void fetchBookings(){
        Optional<Users> userFetched = usersList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        userFetched.ifPresent(Users::printTickets);
    }


}

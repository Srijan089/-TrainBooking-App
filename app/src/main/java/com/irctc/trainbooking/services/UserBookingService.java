package com.irctc.trainbooking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irctc.trainbooking.entities.Ticket;
import com.irctc.trainbooking.entities.Train;
import com.irctc.trainbooking.entities.Users;
import com.irctc.trainbooking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserBookingService {
    private Users user;
    private List<Users> usersList;

    // ObjectMapper is from Jackson library — it converts Java objects to JSON and
    // vice versa
    private ObjectMapper mapper = new ObjectMapper();

    // We point directly to the SOURCE file (not the build copy) so that
    // any changes (like new signups) are saved permanently and don't get
    // wiped out when we rebuild the project with "gradle build"
    private static final String USER_DB_PATH = "app/src/main/resources/LocalDB/User.json";
    private File userDbFile;

    // Constructor with user — used when logging in (we know who the user is)
    public UserBookingService(Users user1) throws IOException {
        this.user = user1;
        this.userDbFile = new File(USER_DB_PATH);
        usersList = loadUsers();
    }

    // Constructor without user — used at app startup before anyone has logged in
    public UserBookingService() throws IOException {
        this.userDbFile = new File(USER_DB_PATH);
        usersList = loadUsers();
    }

    private List<Users> loadUsers() throws IOException {
        List<Users> usersList = mapper.readValue(userDbFile,
                new TypeReference<List<Users>>() {
                });
        System.out.println("Users loaded: " + usersList.size());
        return usersList;
    }

    public Boolean loginUser() {
        Optional<Users> foundUser = usersList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName())
                    && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        if (foundUser.isPresent()) {
            this.user = foundUser.get();
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public Boolean signUp(Users user1) {
        try {
            usersList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }

    private void saveUserListToFile() throws IOException {
        mapper.writeValue(userDbFile, usersList);
    }

    public void fetchBookings() {
        if (user == null) {
            System.out.println("Please login first.");
            return;
        }
        Optional<Users> userFetched = usersList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName())
                    && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        if (userFetched.isPresent() && userFetched.get().getTicketsBooked() != null
                && !userFetched.get().getTicketsBooked().isEmpty()) {
            userFetched.get().printTickets();
        } else {
            System.out.println("No bookings found.");
        }
    }

    public List<Train> getTrains(String source, String destination) {
        try {
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        } catch (IOException ex) {
            return new ArrayList<>();
        }
    }

    public List<List<Integer>> fetchSeats(Train train) {
        return train.getSeats();
    }

    public Boolean bookTrainSeat(Train train, int row, int seat) {
        try {
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();
            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);

                    if (user != null) {
                        Ticket ticket = new Ticket(java.util.UUID.randomUUID().toString(), user.getUserId(),
                                train.getStations().get(0),
                                train.getStations().get(train.getStations().size() - 1),
                                "2024-05-20", train, row, seat);

                        if (user.getTicketsBooked() == null) {
                            user.setTicketsBooked(new ArrayList<>());
                        }
                        user.getTicketsBooked().add(ticket);
                        saveUserListToFile();
                    }

                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }

    public Boolean cancelBooking(String ticketId) {
        try {
            if (user == null || user.getTicketsBooked() == null) {
                return Boolean.FALSE;
            }

            Optional<Ticket> ticketOptional = user.getTicketsBooked().stream()
                    .filter(ticket -> ticket.getTicketId().equals(ticketId))
                    .findFirst();

            if (ticketOptional.isPresent()) {
                Ticket ticket = ticketOptional.get();
                TrainService trainService = new TrainService();
                Train train = trainService.getTrainById(ticket.getTrain().getTrainId());

                if (train != null) {
                    List<List<Integer>> seats = train.getSeats();
                    int row = ticket.getRow();
                    int col = ticket.getCol();

                    if (row >= 0 && row < seats.size() && col >= 0 && col < seats.get(row).size()) {
                        seats.get(row).set(col, 0);
                        train.setSeats(seats);
                        trainService.addTrain(train);

                        user.getTicketsBooked().remove(ticket);
                        saveUserListToFile();
                        return Boolean.TRUE;
                    }
                }
            }
            return Boolean.FALSE;
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }
}

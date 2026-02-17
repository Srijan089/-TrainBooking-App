package com.irctc.trainbooking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irctc.trainbooking.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TrainService {

    private List<Train> trainList;

    // ObjectMapper is from Jackson library — it converts Java objects to JSON and
    // vice versa
    private ObjectMapper objectMapper = new ObjectMapper();

    // We point directly to the SOURCE file (not the build copy) so that
    // any changes (like seat bookings) are saved permanently and don't get
    // wiped out when we rebuild the project with "gradle build"
    private static final String TRAIN_DB_PATH = "app/src/main/resources/LocalDB/train.json";
    private File trainDbFile;

    public TrainService() throws IOException {
        // Point to the source train.json file and load all trains into memory
        this.trainDbFile = new File(TRAIN_DB_PATH);
        trainList = objectMapper.readValue(trainDbFile, new TypeReference<List<Train>>() {
        });
    }

    public List<Train> searchTrains(String source, String destination) {
        return trainList.stream().filter(train -> validTrain(train, source, destination)).collect(Collectors.toList());
    }

    public void addTrain(Train newTrain) {
        Optional<Train> existingTrain = trainList.stream()
                .filter(train -> train.getTrainId().equalsIgnoreCase(newTrain.getTrainId()))
                .findFirst();

        if (existingTrain.isPresent()) {
            updateTrain(newTrain);
        } else {
            trainList.add(newTrain);
            saveTrainListToFile();
        }
    }

    public void updateTrain(Train updatedTrain) {
        OptionalInt index = IntStream.range(0, trainList.size())
                .filter(i -> trainList.get(i).getTrainId().equalsIgnoreCase(updatedTrain.getTrainId()))
                .findFirst();

        if (index.isPresent()) {
            trainList.set(index.getAsInt(), updatedTrain);
            saveTrainListToFile();
        } else {
            addTrain(updatedTrain);
        }
    }

    private void saveTrainListToFile() {
        try {
            objectMapper.writeValue(trainDbFile, trainList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean validTrain(Train train, String source, String destination) {
        List<String> stationOrder = train.getStations().stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        int sourceIndex = stationOrder.indexOf(source.toLowerCase());
        int destinationIndex = stationOrder.indexOf(destination.toLowerCase());

        return sourceIndex != -1 && destinationIndex != -1 && sourceIndex < destinationIndex;
    }

    public Train getTrainById(String trainId) {
        return trainList.stream()
                .filter(train -> train.getTrainId().equalsIgnoreCase(trainId))
                .findFirst()
                .orElse(null);
    }
}
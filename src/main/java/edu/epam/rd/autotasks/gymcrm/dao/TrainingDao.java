package edu.epam.rd.autotasks.gymcrm.dao;

import edu.epam.rd.autotasks.gymcrm.entity.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;


import java.util.Map;
import java.util.Optional;

@Repository
public class TrainingDao {
    private Map<String, Training> trainingStorage;

    //setter injection for trainingStorage
    @Autowired
    public void setTrainingStorage(Map<String, Training> trainingStorage) {
        this.trainingStorage = trainingStorage;
    }

    /*
     * This method is responsible for saving Training object in storage.
     * @param training - Training object to be saved
     * @return Training - Training object that was saved
     *
     * @throws IllegalArgumentException if Training object with same ID already exists
     *
     * NOTE: We assume that one trainee does not take the same training from the same trainer
     * so we use composite key "{traineeId}-{trainerId}" as a key
     */
    public Training saveTraining(Training training) {
        String compositePrimaryKey = training.getTraineeId() + "-" + training.getTrainerId();
        if (trainingStorage.containsKey(compositePrimaryKey))
            throw new IllegalArgumentException("Training with ID " + compositePrimaryKey + " already exists");

        trainingStorage.put(compositePrimaryKey, training);

        return training;
    }

    /*
     * This method is responsible for fetching Training object from storage.
     * @param traineeId - ID of Trainee object to be fetched
     * @param trainerId - ID of Trainer object to be fetched
     * @return Optional<Training> - Training object if found, empty Optional otherwise
     */
    public Optional<Training> getTraining(Long traineeId, Long trainerId) {
        return Optional.ofNullable(trainingStorage.get(traineeId + "-" + trainerId));
    }
}

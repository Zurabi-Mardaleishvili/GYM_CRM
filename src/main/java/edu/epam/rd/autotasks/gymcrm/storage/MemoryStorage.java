//package edu.epam.rd.autotasks.gymcrm.storage;
//
//import edu.epam.rd.autotasks.gymcrm.entity.Trainee;
//import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
//import edu.epam.rd.autotasks.gymcrm.entity.Training;
//import org.springframework.stereotype.Component;
//
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//
//@Component
//public class MemoryStorage {
//    private final Map<Long, Trainer> trainerStorage = new ConcurrentHashMap<>();
//    private final Map<Long, Trainee> traineeStorage = new ConcurrentHashMap<>();
//    private final Map<String, Training> trainingStorage = new ConcurrentHashMap<>();
//
//    public Map<Long, Trainer> getTrainerStorage() {
//        return trainerStorage;
//    }
//
//    public Map<Long, Trainee> getTraineeStorage() {
//        return traineeStorage;
//    }
//
//    public Map<String, Training> getTrainingStorage() {
//        return trainingStorage;
//    }
//}

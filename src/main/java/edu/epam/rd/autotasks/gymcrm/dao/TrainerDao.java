package edu.epam.rd.autotasks.gymcrm.dao;

import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public class TrainerDao {
    private final Map<Long, Trainer> trainerStorage;

    @Autowired
    public TrainerDao(Map<Long, Trainer> trainerStorage) {
        this.trainerStorage = trainerStorage;
    }

    public Trainer saveTrainer(Trainer trainer) {
        trainerStorage.put(trainer.getUserId(), trainer);

        return trainer;
    }

    public Optional<Trainer> getTrainer(Long userId) {
        return Optional.ofNullable(trainerStorage.get(userId));
    }

    public Trainer updateTrainer(Trainer trainer) {
        return trainerStorage.put(trainer.getUserId(), trainer);
    }
}

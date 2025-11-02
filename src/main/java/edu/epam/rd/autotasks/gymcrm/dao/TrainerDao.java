package edu.epam.rd.autotasks.gymcrm.dao;

import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import edu.epam.rd.autotasks.gymcrm.entity.User;
import edu.epam.rd.autotasks.gymcrm.storage.MemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public class TrainerDao {
    private final UserDao userDao;
    private final Map<Long, Trainer> trainerStorage;

    @Autowired
    public TrainerDao(MemoryStorage memoryStorage, UserDao userDao) {
        this.userDao = userDao;
        this.trainerStorage = memoryStorage.getTrainerStorage();
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization) {
        User user = userDao.createUser(firstName, lastName);

        Trainer trainer = new Trainer(user, specialization);

        trainerStorage.put(user.getUserId(), trainer);

        return trainer;
    }

    public Optional<Trainer> getTrainer(Long userId) {
        return Optional.ofNullable(trainerStorage.get(userId));
    }

    public Trainer updateTrainer(Trainer trainer) {
        return trainerStorage.put(trainer.getUser().getUserId(), trainer);
    }
}

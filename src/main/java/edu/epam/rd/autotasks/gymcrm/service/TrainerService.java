package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dao.TrainerDao;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TrainerService {
    private final TrainerDao trainerDao;

    @Autowired
    public TrainerService(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization) {
        return trainerDao.createTrainer(firstName, lastName, specialization);
    }

    public Optional<Trainer> getTrainer(Long userId) {
        return trainerDao.getTrainer(userId);
    }

    public Trainer updateTrainer(Trainer Trainer) {
        return trainerDao.updateTrainer(Trainer);
    }
}

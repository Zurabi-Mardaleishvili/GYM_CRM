package edu.epam.rd.autotasks.gymcrm.service;

import edu.epam.rd.autotasks.gymcrm.dao.TrainerDao;
import edu.epam.rd.autotasks.gymcrm.entity.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TrainerService {
    private UserService userService;
    private TrainerDao trainerDao;

    //setter injections
    @Autowired
    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    public Trainer createTrainer(String firstName, String lastName, String specialization) {
        Trainer trainer = new Trainer(
                userService.generateTrainerId(),
                firstName,
                lastName,
                userService.generateUsername(firstName, lastName),
                userService.generatePassword(),
                specialization
        );

        return trainerDao.saveTrainer(trainer);    }

    public Optional<Trainer> getTrainer(Long userId) {
        return trainerDao.getTrainer(userId);
    }

    public Trainer updateTrainer(Trainer Trainer) {
        return trainerDao.updateTrainer(Trainer);
    }
}

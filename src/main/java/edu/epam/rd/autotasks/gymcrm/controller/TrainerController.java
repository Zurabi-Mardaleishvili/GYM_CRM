package edu.epam.rd.autotasks.gymcrm.controller;

import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerCreateDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerProfileDto;
import edu.epam.rd.autotasks.gymcrm.dto.trainer.TrainerUpdateDto;
import edu.epam.rd.autotasks.gymcrm.dto.training.TrainerTrainingListItemDto;
import edu.epam.rd.autotasks.gymcrm.service.TrainerService;
import edu.epam.rd.autotasks.gymcrm.service.TrainingService;
import edu.epam.rd.autotasks.gymcrm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/trainers")
@RequiredArgsConstructor
@Tag(name = "Trainer Management", description = "Endpoints for managing trainers")
public class TrainerController {

    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create a new trainer")
    public ResponseEntity<TrainerService.TrainerCreateResponse> createTrainer(@RequestBody TrainerCreateDto trainerCreateDto) {
        return ResponseEntity.status(201).body(trainerService.createTrainer(trainerCreateDto));
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get trainer profile")
    public ResponseEntity<TrainerProfileDto> getTrainerProfile(
            @PathVariable String username) {

        Optional<TrainerProfileDto> trainer = trainerService.getTrainerProfile(username);
        return trainer.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainer profile")
    public ResponseEntity<TrainerProfileDto> updateTrainerProfile(
            @PathVariable String username,
            @RequestBody TrainerUpdateDto trainerUpdateDto) {

        Optional<TrainerProfileDto> updatedTrainer = trainerService.updateTrainerProfile(username, trainerUpdateDto);

        return updatedTrainer.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());

    }

    @PatchMapping("/{username}")
    @Operation(summary = "Activate or Deactivate a trainer")
    public ResponseEntity<Void> activateDeactivateTrainer(
            @PathVariable String username,
            @RequestParam boolean isActive) {

        userService.updateActiveStatus(username, isActive);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get trainer's training list")
    public ResponseEntity<List<TrainerTrainingListItemDto>> getTrainerTrainings(
            @PathVariable String username,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) String traineeName) {

        return ResponseEntity.ok(trainingService.getTrainerTrainings(username, from, to, traineeName));
    }
}
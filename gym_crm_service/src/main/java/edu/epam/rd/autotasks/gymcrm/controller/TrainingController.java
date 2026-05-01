package edu.epam.rd.autotasks.gymcrm.controller;

import edu.epam.rd.autotasks.gymcrm.dto.training.TrainingCreateDto;
import edu.epam.rd.autotasks.gymcrm.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/trainings")
@RequiredArgsConstructor
@Tag(name = "Training Management", description = "Endpoints for managing trainings")
public class TrainingController {

    private final TrainingService trainingService;

    @PostMapping
    @Operation(summary = "Create a new training")
    public ResponseEntity<Void> createTraining(@RequestBody @Valid TrainingCreateDto trainingCreateDto) {

        trainingService.createTraining(trainingCreateDto);
        return ResponseEntity.status(201).build();
    }

    // In TrainingController.java
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTraining(@PathVariable Long id) {
        trainingService.deleteTraining(id);
        return ResponseEntity.ok().build();
    }

}

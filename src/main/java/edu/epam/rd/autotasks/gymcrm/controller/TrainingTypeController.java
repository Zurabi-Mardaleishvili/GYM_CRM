package edu.epam.rd.autotasks.gymcrm.controller;

import edu.epam.rd.autotasks.gymcrm.entity.TrainingType;
import edu.epam.rd.autotasks.gymcrm.service.TrainingTypeService;
import edu.epam.rd.autotasks.gymcrm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/training-types")
@RequiredArgsConstructor
@Tag(name = "Training Type Management", description = "Endpoints for retrieving training types")
public class TrainingTypeController {

    private final TrainingTypeService trainingTypeService;

    @GetMapping
    @Operation(summary = "Get all training types")
    public ResponseEntity<List<TrainingType>> getAllTrainingTypes() {
        return ResponseEntity.ok(trainingTypeService.getAllTrainingTypes());
    }
}

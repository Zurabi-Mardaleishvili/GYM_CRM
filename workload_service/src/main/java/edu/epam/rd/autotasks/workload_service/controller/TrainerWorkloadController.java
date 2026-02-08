package edu.epam.rd.autotasks.workload_service.controller;

import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadRequest;
import edu.epam.rd.autotasks.workload_service.dto.TrainerWorkloadResponse;
import edu.epam.rd.autotasks.workload_service.service.TrainerWorkloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/workloads")
public class TrainerWorkloadController {
    private final TrainerWorkloadService service;

    @PostMapping
    public ResponseEntity<String> recordWorkload(@RequestBody TrainerWorkloadRequest request) {
        service.recordWorkload(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{username}")
    public ResponseEntity<TrainerWorkloadResponse> getFullWorkload(@PathVariable String username) {
        TrainerWorkloadResponse response = service.getWorkload(username);
        return ResponseEntity.ok(response);
    }

}

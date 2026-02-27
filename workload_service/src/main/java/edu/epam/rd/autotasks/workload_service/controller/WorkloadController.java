package edu.epam.rd.autotasks.workload_service.controller;

import edu.epam.rd.autotasks.workload_service.dto.WorkloadResponse;
import edu.epam.rd.autotasks.workload_service.service.WorkloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/workloads")
public class WorkloadController {
    private final WorkloadService service;

    @GetMapping("/{username}")
    public ResponseEntity<WorkloadResponse> getFullWorkload(@PathVariable String username) {
        Optional<WorkloadResponse> response = service.getWorkload(username);
        return response.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

}

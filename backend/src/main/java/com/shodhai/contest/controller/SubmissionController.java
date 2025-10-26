package com.shodhai.contest.controller;

import com.shodhai.contest.dto.SubmissionRequest;
import com.shodhai.contest.dto.SubmissionResponse;
import com.shodhai.contest.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
    
    private SubmissionService submissionService;
    
    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }
    
    @PostMapping
    public ResponseEntity<SubmissionResponse> submitCode(@Valid @RequestBody SubmissionRequest request) {
        System.out.println("POST /api/submissions - User: " + request.getUsername() + ", Problem: " + request.getProblemId());
        SubmissionResponse response = submissionService.createSubmission(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{submissionId}")
    public ResponseEntity<SubmissionResponse> getSubmissionStatus(@PathVariable String submissionId) {
        System.out.println("GET /api/submissions/" + submissionId);
        SubmissionResponse response = submissionService.getSubmissionStatus(submissionId);
        return ResponseEntity.ok(response);
    }
}
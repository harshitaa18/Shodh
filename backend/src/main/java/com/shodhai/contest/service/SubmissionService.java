package com.shodhai.contest.service;

import com.shodhai.contest.dto.SubmissionRequest;
import com.shodhai.contest.dto.SubmissionResponse;
import com.shodhai.contest.model.*;
import com.shodhai.contest.repository.*;
import com.shodhai.contest.service.CodeExecutionService.ExecutionResult;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SubmissionService {
    
    private SubmissionRepository submissionRepository;
    private UserRepository userRepository;
    private ProblemRepository problemRepository;
    private ContestRepository contestRepository;
    private CodeExecutionService codeExecutionService;
    
    public SubmissionService(SubmissionRepository submissionRepository, 
                           UserRepository userRepository, 
                           ProblemRepository problemRepository, 
                           ContestRepository contestRepository, 
                           CodeExecutionService codeExecutionService) {
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.problemRepository = problemRepository;
        this.contestRepository = contestRepository;
        this.codeExecutionService = codeExecutionService;
    }
    
    @Transactional
    public SubmissionResponse createSubmission(SubmissionRequest request) {
        System.out.println("Creating submission for user: " + request.getUsername() + ", problem: " + request.getProblemId());
        
        // Find or create user
        User user = userRepository.findByUsername(request.getUsername())
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setUsername(request.getUsername());
                    newUser.setCreatedAt(LocalDateTime.now());
                    return userRepository.save(newUser);
                });
        
        // Find problem
        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new RuntimeException("Problem not found"));
        
        // Find contest
        Contest contest = contestRepository.findByContestId(request.getContestId())
                .orElseThrow(() -> new RuntimeException("Contest not found"));
        
        // Create submission
        Submission submission = new Submission();
        submission.setSubmissionId(UUID.randomUUID().toString());
        submission.setUser(user);
        submission.setProblem(problem);
        submission.setContest(contest);
        submission.setCode(request.getCode());
        submission.setLanguage(request.getLanguage());
        submission.setStatus(SubmissionStatus.PENDING);
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setTotalTestCases(problem.getTestCases().size());
        
        submission = submissionRepository.save(submission);
        
        // Process asynchronously
        processSubmissionAsync(submission.getId());
        
        return SubmissionResponse.builder()
                .submissionId(submission.getSubmissionId())
                .status(submission.getStatus())
                .build();
    }
    
    @Async
    public void processSubmissionAsync(Long submissionId) {
        try {
            System.out.println("Processing submission: " + submissionId);
            
            Submission submission = submissionRepository.findById(submissionId)
                    .orElseThrow(() -> new RuntimeException("Submission not found"));
            
            // Update status to RUNNING
            submission.setStatus(SubmissionStatus.RUNNING);
            submissionRepository.save(submission);
            
            // Eagerly load problem and test cases
            Problem problem = submission.getProblem();
            if (problem.getTestCases() != null) {
                problem.getTestCases().size(); // Trigger lazy loading
            }
            
            // Execute code
            ExecutionResult result = codeExecutionService.executeCode(
                    submission.getCode(),
                    problem
            );
            
            // Update submission with results
            submission.setTestCasesPassed(result.getTestCasesPassed());
            submission.setExecutionTime(result.getExecutionTime());
            submission.setMemoryUsed(64L); // Placeholder
            
            if (result.isPassed()) {
                submission.setStatus(SubmissionStatus.ACCEPTED);
            } else if (result.isTimeLimitExceeded()) {
                submission.setStatus(SubmissionStatus.TIME_LIMIT_EXCEEDED);
                submission.setErrorMessage(result.getErrorMessage());
            } else if (result.isRuntimeError()) {
                submission.setStatus(SubmissionStatus.RUNTIME_ERROR);
                submission.setErrorMessage(result.getErrorMessage());
            } else if (result.isWrongAnswer()) {
                submission.setStatus(SubmissionStatus.WRONG_ANSWER);
                submission.setErrorMessage(result.getErrorMessage());
            }
            
            submission.setCompletedAt(LocalDateTime.now());
            submissionRepository.save(submission);
            
            System.out.println("Submission processed: " + submissionId + " - Status: " + submission.getStatus());
            
        } catch (Exception e) {
            System.out.println("Error processing submission: " + submissionId + " - " + e.getMessage());
            
            Submission submission = submissionRepository.findById(submissionId).orElse(null);
            if (submission != null) {
                submission.setStatus(SubmissionStatus.RUNTIME_ERROR);
                submission.setErrorMessage("System error: " + e.getMessage());
                submission.setCompletedAt(LocalDateTime.now());
                submissionRepository.save(submission);
            }
        }
    }
    
    @Transactional(readOnly = true)
    public SubmissionResponse getSubmissionStatus(String submissionId) {
        System.out.println("Fetching submission status: " + submissionId);
        
        Submission submission = submissionRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
        
        return SubmissionResponse.builder()
                .submissionId(submission.getSubmissionId())
                .status(submission.getStatus())
                .executionTime(submission.getExecutionTime())
                .memoryUsed(submission.getMemoryUsed())
                .testCasesPassed(submission.getTestCasesPassed())
                .totalTestCases(submission.getTotalTestCases())
                .errorMessage(submission.getErrorMessage())
                .build();
    }
}
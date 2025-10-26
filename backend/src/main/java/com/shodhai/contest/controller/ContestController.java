package com.shodhai.contest.controller;

import com.shodhai.contest.dto.ContestResponse;
import com.shodhai.contest.dto.LeaderboardEntry;
import com.shodhai.contest.model.Contest;
import com.shodhai.contest.model.Problem;
import com.shodhai.contest.model.TestCase;
import com.shodhai.contest.service.ContestService;
import com.shodhai.contest.service.LeaderboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/contests")
public class ContestController {
    
    private ContestService contestService;
    private LeaderboardService leaderboardService;
    
    public ContestController(ContestService contestService, LeaderboardService leaderboardService) {
        this.contestService = contestService;
        this.leaderboardService = leaderboardService;
    }
    
    @GetMapping("/{contestId}")
    public ResponseEntity<ContestResponse> getContest(@PathVariable String contestId) {
        System.out.println("GET /api/contests/" + contestId);
        Contest contest = contestService.getContestByContestId(contestId);
        
        // Map problems to DTOs
        List<ContestResponse.ProblemDto> problemDtos = null;
        if (contest.getProblems() != null) {
            problemDtos = contest.getProblems().stream()
                    .map(problem -> {
                        ContestResponse.ProblemDto dto = new ContestResponse.ProblemDto();
                        dto.setId(problem.getId());
                        dto.setTitle(problem.getTitle());
                        dto.setDescription(problem.getDescription());
                        dto.setInputFormat(problem.getInputFormat());
                        dto.setOutputFormat(problem.getOutputFormat());
                        dto.setConstraints(problem.getConstraints());
                        dto.setTimeLimit(problem.getTimeLimit());
                        dto.setMemoryLimit(problem.getMemoryLimit());
                        dto.setPoints(problem.getPoints());
                        dto.setDifficulty("MEDIUM"); // Default difficulty
                        
                        // Map test cases
                        if (problem.getTestCases() != null) {
                            List<ContestResponse.TestCaseDto> testCaseDtos = problem.getTestCases().stream()
                                    .map(testCase -> {
                                        ContestResponse.TestCaseDto testCaseDto = new ContestResponse.TestCaseDto();
                                        testCaseDto.setId(testCase.getId());
                                        String inputData = testCase.getInputData();
                                        testCaseDto.setInputData(inputData);
                                        testCaseDto.setInput(inputData); // Also set input for frontend compatibility
                                        testCaseDto.setExpectedOutput(testCase.getExpectedOutput());
                                        testCaseDto.setIsHidden(testCase.getIsHidden());
                                        return testCaseDto;
                                    })
                                    .collect(Collectors.toList());
                            dto.setTestCases(testCaseDtos);
                        } else {
                            dto.setTestCases(new ArrayList<>());
                        }
                        
                        return dto;
                    })
                    .collect(Collectors.toList());
        }
        
        ContestResponse response = ContestResponse.builder()
                .contestId(contest.getContestId())
                .title(contest.getTitle())
                .name(contest.getTitle())
                .description(contest.getDescription())
                .startTime(contest.getStartTime() != null ? contest.getStartTime().toString() : null)
                .endTime(contest.getEndTime() != null ? contest.getEndTime().toString() : null)
                .problems(problemDtos)
                .build();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{contestId}/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> getLeaderboard(@PathVariable String contestId) {
        System.out.println("GET /api/contests/" + contestId + "/leaderboard");
        List<LeaderboardEntry> leaderboard = leaderboardService.getLeaderboard(contestId);
        return ResponseEntity.ok(leaderboard);
    }
}
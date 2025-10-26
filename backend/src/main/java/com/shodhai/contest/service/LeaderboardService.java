package com.shodhai.contest.service;

import com.shodhai.contest.dto.LeaderboardEntry;
import com.shodhai.contest.model.Contest;
import com.shodhai.contest.model.Problem;
import com.shodhai.contest.model.Submission;
import com.shodhai.contest.model.SubmissionStatus;
import com.shodhai.contest.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {
    
    private SubmissionRepository submissionRepository;
    private ContestService contestService;
    
    public LeaderboardService(SubmissionRepository submissionRepository, ContestService contestService) {
        this.submissionRepository = submissionRepository;
        this.contestService = contestService;
    }
    
    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getLeaderboard(String contestId) {
        System.out.println("Calculating leaderboard for contest: " + contestId);
        
        Contest contest = contestService.getContestByContestId(contestId);
        List<Submission> acceptedSubmissions = submissionRepository.findAcceptedSubmissionsByContest(contest.getId());
        
        // Group by username
        Map<String, List<Submission>> userSubmissions = acceptedSubmissions.stream()
                .collect(Collectors.groupingBy(s -> s.getUser().getUsername()));
        
        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        
        for (Map.Entry<String, List<Submission>> entry : userSubmissions.entrySet()) {
            String username = entry.getKey();
            List<Submission> submissions = entry.getValue();
            
            // Get unique problems solved
            Set<Long> solvedProblems = submissions.stream()
                    .map(s -> s.getProblem().getId())
                    .collect(Collectors.toSet());
            
            // Calculate total score
            int totalScore = 0;
            for (Long problemId : solvedProblems) {
                Problem problem = submissions.stream()
                        .filter(s -> s.getProblem().getId().equals(problemId))
                        .findFirst()
                        .orElseThrow()
                        .getProblem();
                totalScore += problem.getPoints();
            }
            
            // Get last submission time
            LocalDateTime lastSubmission = submissions.stream()
                    .map(Submission::getSubmittedAt)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);
            
            leaderboard.add(LeaderboardEntry.builder()
                    .username(username)
                    .problemsSolved(solvedProblems.size())
                    .totalScore(totalScore)
                    .lastSubmissionTime(lastSubmission)
                    .build());
        }
        
        // Sort by score (desc), then by time (asc), then by username
        leaderboard.sort((a, b) -> {
            int scoreCompare = b.getTotalScore().compareTo(a.getTotalScore());
            if (scoreCompare != 0) return scoreCompare;
            
            if (a.getLastSubmissionTime() != null && b.getLastSubmissionTime() != null) {
                int timeCompare = a.getLastSubmissionTime().compareTo(b.getLastSubmissionTime());
                if (timeCompare != 0) return timeCompare;
            }
            
            return a.getUsername().compareTo(b.getUsername());
        });
        
        // Assign ranks
        for (int i = 0; i < leaderboard.size(); i++) {
            leaderboard.get(i).setRank(i + 1);
        }
        
        System.out.println("Leaderboard calculated with " + leaderboard.size() + " entries");
        return leaderboard;
    }
}
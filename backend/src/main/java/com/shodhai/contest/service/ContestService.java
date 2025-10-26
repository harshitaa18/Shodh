package com.shodhai.contest.service;

import com.shodhai.contest.model.Contest;
import com.shodhai.contest.repository.ContestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContestService {
    
    private ContestRepository contestRepository;
    
    public ContestService(ContestRepository contestRepository) {
        this.contestRepository = contestRepository;
    }
    
    @Transactional(readOnly = true)
    public Contest getContestByContestId(String contestId) {
        System.out.println("Fetching contest: " + contestId);
        
        Contest contest = contestRepository.findByContestId(contestId)
                .orElseThrow(() -> {
                    System.err.println("Contest not found: " + contestId);
                    return new RuntimeException("Contest not found: " + contestId);
                });
        
        // Eagerly load problems to avoid LazyInitializationException
        if (contest.getProblems() != null) {
            contest.getProblems().size(); // Trigger lazy loading
            // Also eagerly load test cases for each problem
            contest.getProblems().forEach(problem -> {
                if (problem.getTestCases() != null) {
                    problem.getTestCases().size();
                }
            });
        }
        
        return contest;
    }
}
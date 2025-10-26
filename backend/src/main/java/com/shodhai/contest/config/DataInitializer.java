package com.shodhai.contest.config;

import com.shodhai.contest.model.*;
import com.shodhai.contest.repository.ContestRepository;
import com.shodhai.contest.repository.ProblemRepository;
import com.shodhai.contest.repository.TestCaseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final ContestRepository contestRepository;
    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;
    
    public DataInitializer(ContestRepository contestRepository, 
                          ProblemRepository problemRepository, 
                          TestCaseRepository testCaseRepository) {
        this.contestRepository = contestRepository;
        this.problemRepository = problemRepository;
        this.testCaseRepository = testCaseRepository;
    }
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("Initializing sample data...");
        
        // Check if contest already exists
        Contest existingContest = contestRepository.findByContestId("sample-contest-1").orElse(null);
        if (existingContest != null) {
            System.out.println("Sample contest already exists: " + existingContest.getContestId());
            return;
        }
        
        // Create sample contest
        Contest contest = Contest.builder()
                .contestId("sample-contest-1")
                .title("Sample Coding Contest")
                .description("A sample contest to test the platform")
                .startTime(LocalDateTime.now().minusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .createdAt(LocalDateTime.now())
                .build();
        
        contest = contestRepository.save(contest);
        System.out.println("Created contest: " + contest.getContestId());
        
        // Create sample problems
        Problem problem1 = Problem.builder()
                .title("Two Sum")
                .description("Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.")
                .inputFormat("First line contains n (number of elements). Second line contains n space-separated integers. Third line contains target.")
                .outputFormat("Print two space-separated indices.")
                .constraints("2 <= n <= 10^4, -10^9 <= nums[i] <= 10^9, -10^9 <= target <= 10^9")
                .timeLimit(2)
                .memoryLimit(256)
                .points(100)
                .contest(contest)
                .build();
        
        problem1 = problemRepository.save(problem1);
        
        // Create test cases for problem 1
        TestCase testCase1 = TestCase.builder()
                .problem(problem1)
                .inputData("3\n2 7 11 15\n9")
                .expectedOutput("0 1")
                .isHidden(false)
                .build();
        
        TestCase testCase2 = TestCase.builder()
                .problem(problem1)
                .inputData("4\n3 2 4\n6")
                .expectedOutput("1 2")
                .isHidden(false)
                .build();
        
        TestCase testCase3 = TestCase.builder()
                .problem(problem1)
                .inputData("2\n3 3\n6")
                .expectedOutput("0 1")
                .isHidden(true)
                .build();
        
        testCaseRepository.saveAll(Arrays.asList(testCase1, testCase2, testCase3));
        
        System.out.println("Created problem: " + problem1.getTitle() + " with 3 test cases");
        
        // Create second problem
        Problem problem2 = Problem.builder()
                .title("Reverse String")
                .description("Write a function that reverses a string.")
                .inputFormat("Single line containing a string.")
                .outputFormat("Print the reversed string.")
                .constraints("1 <= s.length <= 10^5")
                .timeLimit(1)
                .memoryLimit(128)
                .points(50)
                .contest(contest)
                .build();
        
        problem2 = problemRepository.save(problem2);
        
        // Create test cases for problem 2
        TestCase testCase4 = TestCase.builder()
                .problem(problem2)
                .inputData("hello")
                .expectedOutput("olleh")
                .isHidden(false)
                .build();
        
        TestCase testCase5 = TestCase.builder()
                .problem(problem2)
                .inputData("world")
                .expectedOutput("dlrow")
                .isHidden(false)
                .build();
        
        testCaseRepository.saveAll(Arrays.asList(testCase4, testCase5));
        
        System.out.println("Created problem: " + problem2.getTitle() + " with 2 test cases");
        System.out.println("Sample data initialization completed!");
    }
}


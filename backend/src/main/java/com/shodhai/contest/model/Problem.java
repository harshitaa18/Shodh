package com.shodhai.contest.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "problems")
public class Problem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String inputFormat;
    
    @Column(columnDefinition = "TEXT")
    private String outputFormat;
    
    @Column(columnDefinition = "TEXT")
    private String constraints;
    
    @Column(name = "time_limit")
    private Integer timeLimit;
    
    @Column(name = "memory_limit")
    private Integer memoryLimit;
    
    @Column(nullable = false)
    private Integer points;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id")
    private Contest contest;
    
    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TestCase> testCases;
    
    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Submission> submissions;
    
    // Constructors
    public Problem() {}
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getInputFormat() { return inputFormat; }
    public void setInputFormat(String inputFormat) { this.inputFormat = inputFormat; }
    public String getOutputFormat() { return outputFormat; }
    public void setOutputFormat(String outputFormat) { this.outputFormat = outputFormat; }
    public String getConstraints() { return constraints; }
    public void setConstraints(String constraints) { this.constraints = constraints; }
    public Integer getTimeLimit() { return timeLimit; }
    public void setTimeLimit(Integer timeLimit) { this.timeLimit = timeLimit; }
    public Integer getMemoryLimit() { return memoryLimit; }
    public void setMemoryLimit(Integer memoryLimit) { this.memoryLimit = memoryLimit; }
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public Contest getContest() { return contest; }
    public void setContest(Contest contest) { this.contest = contest; }
    public List<TestCase> getTestCases() { return testCases; }
    public void setTestCases(List<TestCase> testCases) { this.testCases = testCases; }
    public List<Submission> getSubmissions() { return submissions; }
    public void setSubmissions(List<Submission> submissions) { this.submissions = submissions; }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private Long id;
        private String title;
        private String description;
        private String inputFormat;
        private String outputFormat;
        private String constraints;
        private Integer timeLimit;
        private Integer memoryLimit;
        private Integer points;
        private Contest contest;
        private List<TestCase> testCases;
        private List<Submission> submissions;
        
        public Builder id(Long id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder inputFormat(String inputFormat) { this.inputFormat = inputFormat; return this; }
        public Builder outputFormat(String outputFormat) { this.outputFormat = outputFormat; return this; }
        public Builder constraints(String constraints) { this.constraints = constraints; return this; }
        public Builder timeLimit(Integer timeLimit) { this.timeLimit = timeLimit; return this; }
        public Builder memoryLimit(Integer memoryLimit) { this.memoryLimit = memoryLimit; return this; }
        public Builder points(Integer points) { this.points = points; return this; }
        public Builder contest(Contest contest) { this.contest = contest; return this; }
        public Builder testCases(List<TestCase> testCases) { this.testCases = testCases; return this; }
        public Builder submissions(List<Submission> submissions) { this.submissions = submissions; return this; }
        
        public Problem build() {
            Problem problem = new Problem();
            problem.setId(id);
            problem.setTitle(title);
            problem.setDescription(description);
            problem.setInputFormat(inputFormat);
            problem.setOutputFormat(outputFormat);
            problem.setConstraints(constraints);
            problem.setTimeLimit(timeLimit);
            problem.setMemoryLimit(memoryLimit);
            problem.setPoints(points);
            problem.setContest(contest);
            problem.setTestCases(testCases);
            problem.setSubmissions(submissions);
            return problem;
        }
    }
}

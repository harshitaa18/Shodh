package com.shodhai.contest.model;

import jakarta.persistence.*;

@Entity
@Table(name = "test_cases")
public class TestCase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id")
    private Problem problem;
    
    @Column(name = "input_data", columnDefinition = "TEXT")
    private String inputData;
    
    @Column(name = "expected_output", columnDefinition = "TEXT")
    private String expectedOutput;
    
    @Column(name = "is_hidden")
    private Boolean isHidden = false;
    
    // Constructors
    public TestCase() {}
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Problem getProblem() { return problem; }
    public void setProblem(Problem problem) { this.problem = problem; }
    public String getInputData() { return inputData; }
    public void setInputData(String inputData) { this.inputData = inputData; }
    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }
    public Boolean getIsHidden() { return isHidden; }
    public void setIsHidden(Boolean isHidden) { this.isHidden = isHidden; }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private Long id;
        private Problem problem;
        private String inputData;
        private String expectedOutput;
        private Boolean isHidden = false;
        
        public Builder id(Long id) { this.id = id; return this; }
        public Builder problem(Problem problem) { this.problem = problem; return this; }
        public Builder inputData(String inputData) { this.inputData = inputData; return this; }
        public Builder expectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; return this; }
        public Builder isHidden(Boolean isHidden) { this.isHidden = isHidden; return this; }
        
        public TestCase build() {
            TestCase testCase = new TestCase();
            testCase.setId(id);
            testCase.setProblem(problem);
            testCase.setInputData(inputData);
            testCase.setExpectedOutput(expectedOutput);
            testCase.setIsHidden(isHidden);
            return testCase;
        }
    }
}

package com.shodhai.contest.dto;

import java.util.List;

public class ContestResponse {
    private String contestId;
    private String title;
    private String name; // Alias for title for frontend compatibility
    private String description;
    private String startTime;
    private String endTime;
    private List<ProblemDto> problems;
    
    // Constructors
    public ContestResponse() {}
    
    public ContestResponse(String contestId, String title, String description, String startTime, String endTime) {
        this.contestId = contestId;
        this.title = title;
        this.description = description;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    
    // Getters and Setters
    public String getContestId() { return contestId; }
    public void setContestId(String contestId) { this.contestId = contestId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getName() { return name != null ? name : title; }
    public void setName(String name) { this.name = name; }
    public List<ProblemDto> getProblems() { return problems; }
    public void setProblems(List<ProblemDto> problems) { this.problems = problems; }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String contestId;
        private String title;
        private String name;
        private String description;
        private String startTime;
        private String endTime;
        private List<ProblemDto> problems;
        
        public Builder contestId(String contestId) { this.contestId = contestId; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder startTime(String startTime) { this.startTime = startTime; return this; }
        public Builder endTime(String endTime) { this.endTime = endTime; return this; }
        public Builder problems(List<ProblemDto> problems) { this.problems = problems; return this; }
        
        public ContestResponse build() {
            ContestResponse response = new ContestResponse(contestId, title, description, startTime, endTime);
            response.setName(name != null ? name : title);
            response.setProblems(problems);
            return response;
        }
    }
    
    // Problem DTO
    public static class ProblemDto {
        private Long id;
        private String title;
        private String description;
        private String inputFormat;
        private String outputFormat;
        private String constraints;
        private Integer timeLimit;
        private Integer memoryLimit;
        private Integer points;
        private String difficulty;
        private List<TestCaseDto> testCases;
        
        public ProblemDto() {}
        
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
        public String getDifficulty() { return difficulty; }
        public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
        public List<TestCaseDto> getTestCases() { return testCases; }
        public void setTestCases(List<TestCaseDto> testCases) { this.testCases = testCases; }
    }
    
    // Test Case DTO
    public static class TestCaseDto {
        private Long id;
        private String inputData;
        private String input; // Alias for inputData for frontend compatibility
        private String expectedOutput;
        private Boolean isHidden;
        
        public TestCaseDto() {}
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getInputData() { return inputData; }
        public void setInputData(String inputData) { 
            this.inputData = inputData;
            if (this.input == null) {
                this.input = inputData; // Set alias if not already set
            }
        }
        public String getInput() { 
            return input != null ? input : inputData; 
        }
        public void setInput(String input) { 
            this.input = input;
            if (this.inputData == null) {
                this.inputData = input; // Set main field if not already set
            }
        }
        public String getExpectedOutput() { return expectedOutput; }
        public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }
        public Boolean getIsHidden() { return isHidden; }
        public void setIsHidden(Boolean isHidden) { this.isHidden = isHidden; }
    }
}

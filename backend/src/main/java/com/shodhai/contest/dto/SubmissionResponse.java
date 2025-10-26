package com.shodhai.contest.dto;

import com.shodhai.contest.model.SubmissionStatus;

public class SubmissionResponse {
    private String submissionId;
    private SubmissionStatus status;
    private Long executionTime;
    private Long memoryUsed;
    private Integer testCasesPassed;
    private Integer totalTestCases;
    private String errorMessage;
    
    // Constructors
    public SubmissionResponse() {}
    
    // Getters and Setters
    public String getSubmissionId() { return submissionId; }
    public void setSubmissionId(String submissionId) { this.submissionId = submissionId; }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
    public Long getExecutionTime() { return executionTime; }
    public void setExecutionTime(Long executionTime) { this.executionTime = executionTime; }
    public Long getMemoryUsed() { return memoryUsed; }
    public void setMemoryUsed(Long memoryUsed) { this.memoryUsed = memoryUsed; }
    public Integer getTestCasesPassed() { return testCasesPassed; }
    public void setTestCasesPassed(Integer testCasesPassed) { this.testCasesPassed = testCasesPassed; }
    public Integer getTotalTestCases() { return totalTestCases; }
    public void setTotalTestCases(Integer totalTestCases) { this.totalTestCases = totalTestCases; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private String submissionId;
        private SubmissionStatus status;
        private Long executionTime;
        private Long memoryUsed;
        private Integer testCasesPassed;
        private Integer totalTestCases;
        private String errorMessage;
        
        public Builder submissionId(String submissionId) { this.submissionId = submissionId; return this; }
        public Builder status(SubmissionStatus status) { this.status = status; return this; }
        public Builder executionTime(Long executionTime) { this.executionTime = executionTime; return this; }
        public Builder memoryUsed(Long memoryUsed) { this.memoryUsed = memoryUsed; return this; }
        public Builder testCasesPassed(Integer testCasesPassed) { this.testCasesPassed = testCasesPassed; return this; }
        public Builder totalTestCases(Integer totalTestCases) { this.totalTestCases = totalTestCases; return this; }
        public Builder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
        
        public SubmissionResponse build() {
            SubmissionResponse response = new SubmissionResponse();
            response.submissionId = this.submissionId;
            response.status = this.status;
            response.executionTime = this.executionTime;
            response.memoryUsed = this.memoryUsed;
            response.testCasesPassed = this.testCasesPassed;
            response.totalTestCases = this.totalTestCases;
            response.errorMessage = this.errorMessage;
            return response;
        }
    }
}

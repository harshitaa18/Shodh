package com.shodhai.contest.dto;

import java.time.LocalDateTime;

public class LeaderboardEntry {
    private Integer rank;
    private String username;
    private Integer problemsSolved;
    private Integer totalScore;
    private LocalDateTime lastSubmissionTime;
    
    // Constructors
    public LeaderboardEntry() {}
    
    public LeaderboardEntry(Integer rank, String username, Integer problemsSolved, Integer totalScore, LocalDateTime lastSubmissionTime) {
        this.rank = rank;
        this.username = username;
        this.problemsSolved = problemsSolved;
        this.totalScore = totalScore;
        this.lastSubmissionTime = lastSubmissionTime;
    }
    
    // Getters and Setters
    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Integer getProblemsSolved() { return problemsSolved; }
    public void setProblemsSolved(Integer problemsSolved) { this.problemsSolved = problemsSolved; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public LocalDateTime getLastSubmissionTime() { return lastSubmissionTime; }
    public void setLastSubmissionTime(LocalDateTime lastSubmissionTime) { this.lastSubmissionTime = lastSubmissionTime; }
    
    // Builder pattern
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private Integer rank;
        private String username;
        private Integer problemsSolved;
        private Integer totalScore;
        private LocalDateTime lastSubmissionTime;
        
        public Builder rank(Integer rank) { this.rank = rank; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder problemsSolved(Integer problemsSolved) { this.problemsSolved = problemsSolved; return this; }
        public Builder totalScore(Integer totalScore) { this.totalScore = totalScore; return this; }
        public Builder lastSubmissionTime(LocalDateTime lastSubmissionTime) { this.lastSubmissionTime = lastSubmissionTime; return this; }
        
        public LeaderboardEntry build() {
            return new LeaderboardEntry(rank, username, problemsSolved, totalScore, lastSubmissionTime);
        }
    }
}

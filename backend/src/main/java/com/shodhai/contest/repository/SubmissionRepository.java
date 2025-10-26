package com.shodhai.contest.repository;

import com.shodhai.contest.model.Submission;
import com.shodhai.contest.model.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    Optional<Submission> findBySubmissionId(String submissionId);
    
    List<Submission> findByContestIdAndStatus(Long contestId, SubmissionStatus status);
    
    @Query("SELECT DISTINCT s FROM Submission s JOIN FETCH s.problem JOIN FETCH s.user WHERE s.contest.id = :contestId AND s.status = 'ACCEPTED'")
    List<Submission> findAcceptedSubmissionsByContest(@Param("contestId") Long contestId);
    
    @Query("SELECT s FROM Submission s WHERE s.contest.contestId = :contestId AND s.user.username = :username ORDER BY s.submittedAt DESC")
    List<Submission> findByContestAndUser(@Param("contestId") String contestId, @Param("username") String username);
}
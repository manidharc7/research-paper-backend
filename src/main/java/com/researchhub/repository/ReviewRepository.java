package com.researchhub.repository;

import com.researchhub.entity.Review;
import com.researchhub.entity.User;
import com.researchhub.entity.Paper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    List<Review> findByReviewer(User reviewer);
    
    List<Review> findByReviewerId(Long reviewerId);
    
    List<Review> findByPaper(Paper paper);
    
    List<Review> findByPaperId(Long paperId);
    
    List<Review> findByStatus(Review.Status status);
    
    @Query("SELECT r FROM Review r WHERE r.reviewer.id = :reviewerId AND r.status = :status")
    List<Review> findByReviewerIdAndStatus(@Param("reviewerId") Long reviewerId, @Param("status") Review.Status status);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.status = :status")
    long countByStatus(@Param("status") Review.Status status);
    
    @Query("SELECT r FROM Review r WHERE r.paper.id = :paperId AND r.reviewer.id = :reviewerId")
    Optional<Review> findByPaperIdAndReviewerId(@Param("paperId") Long paperId, @Param("reviewerId") Long reviewerId);
}
